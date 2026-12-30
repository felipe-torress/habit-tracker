package com.example.habittracker.ui.screens.habits.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.HabitColor
import com.example.data.repositories.HabitsRepository
import com.example.habittracker.ui.composables.input.limitText
import com.example.habittracker.ui.screens.habits.form.suggestions.HabitSuggestions
import com.example.habittracker.ui.screens.habits.model.TaskEntryUIData
import com.example.habittracker.ui.utils.compose.UiEvents
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

// The two steps of the form, for a new habit or for a saved one. The draft is kept in the SavedStateHandle at each
// change, so it survives the theme changing and the system closing the app. A saved habit is loaded once, when the
// form has no draft yet. Leaving, saving and the arrow each run once.
@HiltViewModel
class HabitFormViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val habitsRepository: HabitsRepository,
    private val suggestions: HabitSuggestions,
    private val clock: Clock,
) : ViewModel(), HabitFormTasks {
    //region --- Draft ---
    // The habit being edited, from the route. Null for a new habit
    private val habitId: String? = savedStateHandle.get<String>(ROUTE_HABIT_ID)

    // The draft the form opens with. For an edit it is a placeholder until the saved habit is loaded
    private val startDraft: HabitFormDraft = savedStateHandle.get<HabitFormDraft>(KEY_INITIAL)
        ?: if (habitId != null) {
            HabitFormDraft(habitId = habitId)
        } else {
            HabitFormDraft(habitId = UUID.randomUUID().toString()).also { savedStateHandle[KEY_INITIAL] = it }
        }

    // The draft the form opened with. Leaving asks only when the draft differs from it
    private val initialDraft: HabitFormDraft
        get() = savedStateHandle.get<HabitFormDraft>(KEY_INITIAL) ?: startDraft

    // The draft that was saved before, when the screen is recreated; otherwise the initial one
    val draft: StateFlow<HabitFormDraft> = savedStateHandle.getStateFlow(KEY_DRAFT, startDraft)

    private val _uiState = MutableStateFlow(
        if (habitId == null || savedStateHandle.contains(KEY_INITIAL)) HabitFormUIState.Ready else HabitFormUIState.Loading,
    )
    val uiState: StateFlow<HabitFormUIState> get() = _uiState.asStateFlow()

    private val _isSaveFailed = MutableStateFlow(false)
    private val _isSaving = MutableStateFlow(false)
    private val _isTimePickerVisible = MutableStateFlow(false)
    private val _isDiscardVisible = MutableStateFlow(false)

    val isSaveFailed: StateFlow<Boolean> get() = _isSaveFailed.asStateFlow()
    val isSaving: StateFlow<Boolean> get() = _isSaving.asStateFlow()
    val isTimePickerVisible: StateFlow<Boolean> get() = _isTimePickerVisible.asStateFlow()
    val isDiscardVisible: StateFlow<Boolean> get() = _isDiscardVisible.asStateFlow()

    // "Continue" waits for a name and a time
    val isContinueEnabled: StateFlow<Boolean> = draft.map { it.canContinue() }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = draft.value.canContinue(),
    )

    // A change to the draft. While a save runs there is none: what is on the screen is what is being saved
    private fun updateDraft(transform: (HabitFormDraft) -> HabitFormDraft) {
        if (_isSaving.value) return
        savedStateHandle[KEY_DRAFT] = transform(draft.value)
        // A change ends the message of a failed save: it stays until a new try or a change
        _isSaveFailed.update { false }
    }
    //endregion

    //region --- Events ---
    private val _uiEvent = UiEvents<HabitFormEvent>()
    val uiEvent: Flow<HabitFormEvent> = _uiEvent.flow

    sealed interface HabitFormEvent {
        data object NavigateBack : HabitFormEvent

        data object NavigateToTaskEntryAdd : HabitFormEvent

        data class NavigateToTaskEntryEdit(val taskId: String) : HabitFormEvent
    }

    // The form leaves once, whatever asks for it: the arrow, the back of the phone, "Discard", a save that ends or
    // a habit that could not be loaded
    private val hasLeft = AtomicBoolean(false)

    private fun navigateBack() {
        if (!hasLeft.compareAndSet(false, true)) return
        _uiEvent.send(HabitFormEvent.NavigateBack)
    }
    //endregion

    //region --- Step one ---
    fun updateName(newName: String) =
        updateDraft { it.copy(name = limitText(it.name, newName, HabitFormDraft.MAX_NAME_LENGTH)) }

    fun updateGoal(newGoal: String) =
        updateDraft {
            it.copy(
                goal = limitText(it.goal, newGoal, HabitFormDraft.MAX_GOAL_LENGTH),
            )
        }

    fun onColorClick(color: HabitColor) = updateDraft { it.copy(color = color) }

    // At least one day stays selected: tapping the only one changes nothing
    fun onDayClick(day: DayOfWeek) {
        val days = draft.value.days
        val newDays = when {
            day in days && days.size == 1 -> return
            day in days -> days - day
            else -> days + day
        }
        updateDraft { it.copy(days = newDays.sorted()) }
    }

    fun onTimeClick() = _isTimePickerVisible.update { true }

    fun onTimePickerDismiss() = _isTimePickerVisible.update { false }

    fun onTimePickerConfirm(time: LocalTime) {
        updateDraft { it.copy(time = time) }
        _isTimePickerVisible.update { false }
    }

    fun onContinueClick() {
        if (!draft.value.canContinue()) return
        updateDraft { it.copy(step = HabitFormStep.MAKE_IT_EASIER) }
    }
    //endregion

    //region --- Step two ---
    // Tapping the selected answer clears it. The person's own answer stays as an option until the form is left.
    // With the field of this question open, the tap wins: the field closes, and what was typed stays as the person's
    // own option, not selected. A tap that only clears the answer chooses nothing, so a different text in the field
    // stays there, to become the answer
    fun onAnswerClick(
        question: HabitQuestion,
        option: String,
    ) {
        val answer = draft.value.answerOf(question)
        val field = draft.value.ownField?.takeIf { it.question == question }
        val typed = field?.text?.trim()?.ifEmpty { null }
        val isClearing = answer.selected == option
        if (isClearing && typed != null && typed != option) {
            updateDraft { it.withAnswer(question, answer.copy(selected = null)) }
            return
        }
        val newAnswer = HabitAnswer(
            selected = if (isClearing) null else option,
            written = typed ?: answer.written,
        )
        updateDraft {
            val answered = it.withAnswer(question, newAnswer)
            if (field == null) answered else answered.copy(ownField = null)
        }
    }

    // Opens the field with the text already written, to change it. A text still open for another question is
    // confirmed as that question's answer first, so it is not lost
    fun onWriteOwnClick(question: HabitQuestion) {
        if (draft.value.ownField?.question == question) return
        val confirmed = confirmOpenOwnField(draft.value)
        val written = confirmed.answerOf(question).written.orEmpty()
        updateDraft { confirmed.copy(ownField = OwnAnswerEdit(question = question, text = written)) }
    }

    fun onOwnTextChange(newText: String) {
        val field = draft.value.ownField ?: return
        val text = limitText(field.text, newText, HabitFormDraft.MAX_ANSWER_LENGTH)
        updateDraft { it.copy(ownField = field.copy(text = text)) }
    }

    // An empty field changes nothing. Otherwise the text is the answer, and is selected
    fun onOwnConfirm() {
        val field = draft.value.ownField ?: return
        updateDraft { confirmOwn(it, field) }
    }

    private fun confirmOwn(
        draft: HabitFormDraft,
        field: OwnAnswerEdit,
    ): HabitFormDraft {
        val text = field.text.trim()
        if (text.isEmpty()) return draft.copy(ownField = null)
        val answer = HabitAnswer(selected = text, written = text)
        return draft.withAnswer(field.question, answer).copy(ownField = null)
    }

    // A text typed and not confirmed becomes the answer when the person saves or goes back a step
    private fun confirmOpenOwnField(draft: HabitFormDraft): HabitFormDraft {
        val field = draft.ownField ?: return draft
        return confirmOwn(draft, field)
    }
    //endregion

    //region --- Tasks of the form: they are saved with the habit ---
    // True from the moment a task screen is asked for until the form is shown again. Meanwhile the form neither saves
    // nor leaves: the task would be lost, and the way back would wait under the task screen. It is not saved with the
    // draft, and every return to the form ends it, also when the task screen did not open
    private var isTaskOpening = false

    fun onFormShown() {
        isTaskOpening = false
    }

    // No task screen opens while a save runs
    fun onAddTaskClick() = openTaskEntry(HabitFormEvent.NavigateToTaskEntryAdd)

    fun onTaskClick(taskId: String) = openTaskEntry(HabitFormEvent.NavigateToTaskEntryEdit(taskId))

    private fun openTaskEntry(event: HabitFormEvent) {
        if (_isSaving.value) return
        isTaskOpening = true
        _uiEvent.send(event)
    }

    override fun findTask(taskId: String): TaskEntryUIData? =
        draft.value.tasks.find { it.id == taskId }?.let { TaskEntryUIData(name = it.name, time = it.time) }

    // The tasks keep the order in which they were added, and editing one does not move it
    override fun addTask(
        name: String,
        time: LocalTime,
    ) {
        val now = ZonedDateTime.now(clock)
        val task = TaskDraft(id = UUID.randomUUID().toString(), name = name, time = time, createdAt = now, updatedAt = now)
        updateDraft { it.copy(tasks = it.tasks + task) }
    }

    // A task keeps its dates unless its name or its time changes
    override fun editTask(
        taskId: String,
        name: String,
        time: LocalTime,
    ) {
        val now = ZonedDateTime.now(clock)
        updateDraft { draft ->
            draft.copy(
                tasks = draft.tasks.map { task ->
                    if (task.id != taskId) return@map task
                    val isChanged = task.name.trim() != name.trim() || task.time != time
                    task.copy(
                        name = name,
                        time = time,
                        updatedAt = if (isChanged) now else task.updatedAt,
                    )
                },
            )
        }
    }

    override fun deleteTask(taskId: String) {
        updateDraft { draft -> draft.copy(tasks = draft.tasks.filterNot { it.id == taskId }) }
    }
    //endregion

    //region --- Leaving and saving ---
    // The arrow and the back of the phone: on the second step they go back to the first one. On the first one they
    // leave, asking first when something would be lost. While a save runs they do nothing: the save leaves by itself.
    // While a task screen opens they do nothing either
    fun onBackClick() {
        if (_isSaving.value || isTaskOpening) return
        val current = draft.value
        when {
            current.step == HabitFormStep.MAKE_IT_EASIER -> updateDraft {
                confirmOpenOwnField(
                    it,
                ).copy(step = HabitFormStep.NEW_HABIT)
            }
            current.hasChangesFrom(initialDraft) -> _isDiscardVisible.update { true }
            else -> navigateBack()
        }
    }

    fun onDiscardConfirm() {
        _isDiscardVisible.update { false }
        navigateBack()
    }

    fun onKeepEditingClick() = _isDiscardVisible.update { false }

    // The saved habit could not be loaded, or no longer exists: its dialog only leaves the form
    fun onLoadFailedConfirm() = navigateBack()

    // Two taps save one habit: the first one sets the flag, and the next ones do nothing while it runs. The habit has
    // the ID of the draft, so a save repeated after the app was closed replaces the same row. Nothing is saved before
    // the saved habit is loaded, or while a task screen opens
    fun onSaveClick() {
        if (_uiState.value != HabitFormUIState.Ready || _isSaving.value || isTaskOpening || hasLeft.get()) return
        val saved = confirmOpenOwnField(draft.value)
        if (saved != draft.value) savedStateHandle[KEY_DRAFT] = saved
        if (!saved.canContinue()) return

        _isSaving.update { true }
        _isSaveFailed.update { false }
        val habit = saved.toHabit(now = ZonedDateTime.now(clock))
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { habitsRepository.saveHabit(habit) }
                navigateBack()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Nothing typed goes to the log
                Timber.e(e, "Habit could not be saved")
                _isSaving.update { false }
                _isSaveFailed.update { true }
            }
        }
    }
    //endregion

    //region --- Loading a saved habit, once ---
    // The saved habit fills the draft and the initial draft, which are both kept in the SavedStateHandle. After that
    // the form never loads again over what was typed: a new view model finds the draft and does not ask the repository
    private fun loadHabit(habitId: String) {
        viewModelScope.launch {
            val habit = try {
                withContext(Dispatchers.IO) { habitsRepository.getHabitById(habitId).first() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Habit could not be loaded")
                null
            }
            if (habit == null) {
                _uiState.update { HabitFormUIState.LoadFailed }
                return@launch
            }
            val loaded = HabitFormDraft.fromHabit(habit) { question -> suggestions.optionsOf(question, habit.name) }
            savedStateHandle[KEY_INITIAL] = loaded
            savedStateHandle[KEY_DRAFT] = loaded
            _uiState.update { HabitFormUIState.Ready }
        }
    }
    //endregion

    init {
        if (_uiState.value == HabitFormUIState.Loading) habitId?.let(::loadHabit)
    }

    private companion object {
        // The name of the route's argument, which the navigation puts in the SavedStateHandle
        const val ROUTE_HABIT_ID = "habitId"
        const val KEY_DRAFT = "draft"
        const val KEY_INITIAL = "initialDraft"
    }
}
