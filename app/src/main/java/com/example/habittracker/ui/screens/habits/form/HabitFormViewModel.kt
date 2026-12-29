package com.example.habittracker.ui.screens.habits.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.HabitColor
import com.example.data.repositories.HabitsRepository
import com.example.habittracker.ui.composables.input.limitText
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

// The two steps of the form. The draft is kept in the SavedStateHandle at each change, so it survives the theme
// changing and the system closing the app. Leaving, saving and the arrow each run once.
@HiltViewModel
class HabitFormViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val habitsRepository: HabitsRepository,
    private val clock: Clock,
) : ViewModel(), HabitFormTasks {
    //region --- Draft ---
    // The draft the form opened with. Leaving asks only when the draft differs from it
    private val initialDraft: HabitFormDraft = savedStateHandle.get<HabitFormDraft>(KEY_INITIAL)
        ?: HabitFormDraft(habitId = UUID.randomUUID().toString()).also { savedStateHandle[KEY_INITIAL] = it }

    // The draft that was saved before, when the screen is recreated; otherwise the initial one
    val draft: StateFlow<HabitFormDraft> = savedStateHandle.getStateFlow(KEY_DRAFT, initialDraft)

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

    private fun updateDraft(transform: (HabitFormDraft) -> HabitFormDraft) {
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

    // The form leaves once, whatever asks for it: the arrow, the back of the phone, "Discard" or a save that ends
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
    // Tapping the selected answer clears it. The person's own answer stays as an option until the form is left
    fun onAnswerClick(
        question: HabitQuestion,
        option: String,
    ) {
        val answer = draft.value.answerOf(question)
        val newAnswer = answer.copy(selected = if (answer.selected == option) null else option)
        updateDraft { it.withAnswer(question, newAnswer) }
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
    fun onAddTaskClick() {
        _uiEvent.send(HabitFormEvent.NavigateToTaskEntryAdd)
    }

    fun onTaskClick(taskId: String) {
        _uiEvent.send(HabitFormEvent.NavigateToTaskEntryEdit(taskId))
    }

    override fun findTask(taskId: String): TaskEntryUIData? =
        draft.value.tasks.find { it.id == taskId }?.let { TaskEntryUIData(name = it.name, time = it.time) }

    // The tasks keep the order in which they were added, and editing one does not move it
    override fun addTask(
        name: String,
        time: LocalTime,
    ) {
        val task = TaskDraft(id = UUID.randomUUID().toString(), name = name, time = time)
        updateDraft { it.copy(tasks = it.tasks + task) }
    }

    override fun editTask(
        taskId: String,
        name: String,
        time: LocalTime,
    ) {
        updateDraft { draft ->
            draft.copy(
                tasks = draft.tasks.map {
                        task ->
                    if (task.id == taskId) task.copy(name = name, time = time) else task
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
    // leave, asking first when something would be lost
    fun onBackClick() {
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

    // Two taps save one habit: the first one sets the flag, and the next ones do nothing while it runs. The habit has
    // the ID of the draft, so a save repeated after the app was closed replaces the same row
    fun onSaveClick() {
        if (_isSaving.value || hasLeft.get()) return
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

    private companion object {
        const val KEY_DRAFT = "draft"
        const val KEY_INITIAL = "initialDraft"
    }
}
