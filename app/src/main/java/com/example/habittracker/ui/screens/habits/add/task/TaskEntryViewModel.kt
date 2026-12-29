package com.example.habittracker.ui.screens.habits.add.task

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repositories.HabitTasksRepository
import com.example.habittracker.ui.composables.dialogs.DialogCallbacks
import com.example.habittracker.ui.screens.habits.form.HabitFormTasks
import com.example.habittracker.ui.screens.habits.model.TaskEntryUIData
import com.example.habittracker.ui.screens.habits.model.toTaskEntryUIData
import com.example.habittracker.ui.utils.compose.UiEvents
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.time.LocalTime
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

// What is typed is kept in the SavedStateHandle, so it survives the screen being recreated. The time is kept as
// minutes of the day, because a LocalTime cannot be saved there.
@HiltViewModel
class TaskEntryViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val habitTasksRepository: HabitTasksRepository,
) : ViewModel() {
    //region --- UI ---
    private val flow = MutableStateFlow<TaskEntryFlow>(TaskEntryFlow.FormTask.Add)
    private var habitId: String? = null
    private var taskId: String? = null

    // The form the task belongs to, when it is opened from the form. Its tasks are kept there until it is saved
    private var formTasks: HabitFormTasks? = null

    private val name = savedStateHandle.getStateFlow(KEY_NAME, "")
    private val time = savedStateHandle.getStateFlow<Int?>(KEY_TIME, null)
    private val initialName = savedStateHandle.getStateFlow(KEY_INITIAL_NAME, "")
    private val initialTime = savedStateHandle.getStateFlow<Int?>(KEY_INITIAL_TIME, null)

    private val _isTimePickerVisible = MutableStateFlow(false)
    private val isBusy = MutableStateFlow(false)

    val taskEntryData: StateFlow<TaskEntryUIData> = combine(name, time) { name, time ->
        TaskEntryUIData(name = name, time = time?.toLocalTime())
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = TaskEntryUIData(),
    )

    private val initialTaskEntryData: StateFlow<TaskEntryUIData> = combine(initialName, initialTime) { name, time ->
        TaskEntryUIData(name = name, time = time?.toLocalTime())
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = TaskEntryUIData(),
    )

    val isTimePickerVisible: StateFlow<Boolean> get() = _isTimePickerVisible.asStateFlow()

    val isEditFlow: StateFlow<Boolean> = flow.map { flow ->
        flow is TaskEntryFlow.SavedTask.Edit || flow is TaskEntryFlow.FormTask.Edit
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = false,
    )

    // "Save task" needs a valid name and a time, with or without a change. A save in progress disables it,
    // so a second tap does nothing
    val isConfirmEnabled: StateFlow<Boolean> = combine(
        taskEntryData,
        initialTaskEntryData,
        isBusy,
    ) { data, initial, isBusy ->
        data.isValidToSave(initial.name) && !isBusy
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = false,
    )

    // A name longer than the limit, when edited. A longer name saved before shows it only once it is changed
    val isNameTooLong: StateFlow<Boolean> = combine(taskEntryData, initialTaskEntryData) { data, initial ->
        data.isNameTooLong() && data.name != initial.name
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = false,
    )

    // "Fill in the name and the time to add it" is for a new task only
    val isMissingVisible: StateFlow<Boolean> = combine(
        taskEntryData,
        initialTaskEntryData,
        isEditFlow,
    ) { data, initial, isEdit ->
        !isEdit && !data.isValidToSave(initial.name)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = false,
    )

    // The back of the phone asks only when there is something to lose
    val isLeaveAsked: StateFlow<Boolean> = combine(taskEntryData, initialTaskEntryData, isBusy) { data, initial, isBusy ->
        data != initial && !isBusy
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = false,
    )
    //endregion

    //region --- Events ---
    private val _uiEvent = UiEvents<TaskEntryEvent>()
    val uiEvent: Flow<TaskEntryEvent> = _uiEvent.flow

    sealed interface TaskEntryEvent {
        data object NavigateBack : TaskEntryEvent
    }

    // The screen leaves once, whatever asks for it: the arrow, the back of the phone, "Discard" or a save that ends
    private val hasLeft = AtomicBoolean(false)

    private fun navigateBack() {
        if (!hasLeft.compareAndSet(false, true)) return
        _uiEvent.send(TaskEntryEvent.NavigateBack)
    }
    //endregion

    //region --- Callbacks ---
    fun updateName(newName: String) {
        savedStateHandle[KEY_NAME] = newName
    }

    fun onTimeClick() = _isTimePickerVisible.update { true }

    fun onTimePickerDismiss() = _isTimePickerVisible.update { false }

    fun onTimePickerConfirm(time: LocalTime?) {
        savedStateHandle[KEY_TIME] = time?.toMinutes()
        _isTimePickerVisible.update { false }
    }

    fun loadTask(
        taskEntryFlow: TaskEntryFlow,
        formTasks: HabitFormTasks? = null,
    ) {
        flow.update { taskEntryFlow }
        this.formTasks = formTasks
        when (taskEntryFlow) {
            is TaskEntryFlow.FormTask.Edit -> {
                taskId = taskEntryFlow.taskId
                loadOnce { loadFormTask(taskEntryFlow.taskId) }
            }

            is TaskEntryFlow.SavedTask.Edit -> {
                taskId = taskEntryFlow.taskId
                loadOnce { loadSavedTask(taskEntryFlow.taskId) }
            }

            is TaskEntryFlow.SavedTask.Add -> habitId = taskEntryFlow.habitId
            is TaskEntryFlow.FormTask.Add -> Unit
        }
    }

    fun onConfirmTaskEntryClick() {
        if (!isConfirmEnabled.value) return
        when (flow.value) {
            is TaskEntryFlow.SavedTask.Add -> addSavedTask()
            is TaskEntryFlow.SavedTask.Edit -> updateSavedTask()
            is TaskEntryFlow.FormTask.Add -> addFormTask()
            is TaskEntryFlow.FormTask.Edit -> editFormTask()
        }
    }

    fun onDeleteTaskClick() = showDialog(TaskEntryDialogType.Confirmation.Delete)

    // The arrow: asks when something changed, and leaves at once when nothing did
    fun onCloseClick() {
        if (isLeaveAsked.value) showDialog(TaskEntryDialogType.Discard) else navigateBack()
    }
    //endregion

    //region --- Load, once ---
    // Recreating the screen calls loadTask again. The task is read only the first time, so what was typed stays
    private fun loadOnce(load: () -> Unit) {
        if (savedStateHandle.get<Boolean>(KEY_LOADED) == true) return
        load()
    }

    private fun loadSavedTask(taskId: String) {
        // Only the repository call runs on the IO thread. The state is changed on the main thread
        viewModelScope.launch {
            try {
                val task = withContext(Dispatchers.IO) {
                    habitTasksRepository.getHabitTaskById(taskId).first()
                }
                if (task != null) {
                    setLoaded(task.toTaskEntryUIData())
                    Timber.i("Saved task loaded")
                } else {
                    Timber.w("Saved Task not found")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Saved task could not be loaded")
            }
        }
    }

    private fun loadFormTask(taskId: String) {
        formTasks?.findTask(taskId)?.let { task ->
            setLoaded(task)
            Timber.i("Form task loaded")
        } ?: Timber.w("Form task not found")
    }

    private fun setLoaded(data: TaskEntryUIData) {
        savedStateHandle[KEY_INITIAL_NAME] = data.name
        savedStateHandle[KEY_INITIAL_TIME] = data.time?.toMinutes()
        savedStateHandle[KEY_NAME] = data.name
        savedStateHandle[KEY_TIME] = data.time?.toMinutes()
        savedStateHandle[KEY_LOADED] = true
    }
    //endregion

    //region --- Writes: to the details (saved) or to the form (kept until the form is saved) ---
    private fun addSavedTask() {
        save {
            val habitId = requireNotNull(habitId) { "Habit ID is null" }
            val data = taskEntryData.value
            habitTasksRepository.createHabitTask(habitId = habitId, name = data.name.trim(), time = requireTime(data))
        }
    }

    private fun updateSavedTask() {
        save {
            val taskId = requireNotNull(taskId) { "Task ID is null" }
            val data = taskEntryData.value
            habitTasksRepository.updateHabitTask(habitTaskId = taskId, name = data.name.trim(), time = requireTime(data))
        }
    }

    private fun deleteSavedTask() {
        save {
            val taskId = requireNotNull(taskId) { "Task ID is null" }
            habitTasksRepository.deleteHabitTask(taskId)
        }
    }

    // The form is in memory, so these run on the main thread and leave at once. The guard of navigateBack
    // keeps a second tap from adding the task twice
    private fun addFormTask() {
        if (hasLeft.get()) return
        val data = taskEntryData.value
        requireFormTasks().addTask(name = data.name.trim(), time = requireTime(data))
        navigateBack()
    }

    private fun editFormTask() {
        if (hasLeft.get()) return
        val taskId = requireNotNull(taskId) { "Task ID is null" }
        val data = taskEntryData.value
        requireFormTasks().editTask(taskId = taskId, name = data.name.trim(), time = requireTime(data))
        navigateBack()
    }

    private fun deleteFormTask() {
        if (hasLeft.get()) return
        val taskId = requireNotNull(taskId) { "Task ID is null" }
        requireFormTasks().deleteTask(taskId)
        navigateBack()
    }

    private fun requireFormTasks(): HabitFormTasks = requireNotNull(formTasks) { "The form is not attached" }

    private fun requireTime(data: TaskEntryUIData): LocalTime = requireNotNull(data.time) { "Time is null" }

    // Runs one write, then leaves. A second call while one runs does nothing. A failure shows the dialog and keeps
    // what was typed. Errors are logged without what was typed
    private fun save(block: suspend () -> Unit) {
        if (isBusy.value) return
        isBusy.update { true }
        // Only the write runs on the IO thread. Leaving or showing the dialog happens on the main thread
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { block() }
                navigateBack()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Task could not be saved or deleted")
                isBusy.update { false }
                showDialog(TaskEntryDialogType.Failed)
            }
        }
    }
    //endregion

    //region --- Dialog ---
    private val _isDialogVisible = MutableStateFlow(false)
    private val _dialogType = MutableStateFlow<TaskEntryDialogType>(TaskEntryDialogType.Confirmation.Delete)
    private val _dialogCallbacks = MutableStateFlow<DialogCallbacks>(DialogCallbacks.BasicDialog())
    val isDialogVisible: StateFlow<Boolean> get() = _isDialogVisible.asStateFlow()
    val dialogType: StateFlow<TaskEntryDialogType> get() = _dialogType.asStateFlow()
    val dialogCallbacks: StateFlow<DialogCallbacks> get() = _dialogCallbacks.asStateFlow()

    fun dismissDialog() = _isDialogVisible.update { false }

    private fun showDialog(dialogType: TaskEntryDialogType) {
        _dialogType.update { dialogType }
        _dialogCallbacks.update { getDialogCallbacks(dialogType) }
        _isDialogVisible.update { true }
    }

    private fun getDialogCallbacks(dialogType: TaskEntryDialogType): DialogCallbacks =
        when (dialogType) {
            TaskEntryDialogType.Confirmation.Delete -> DialogCallbacks.BasicDialog(
                onPositiveAction = {
                    dismissDialog()
                    if (flow.value is TaskEntryFlow.SavedTask.Edit) deleteSavedTask() else deleteFormTask()
                },
                onNegativeAction = ::dismissDialog,
                onDismiss = ::dismissDialog,
            )

            TaskEntryDialogType.Discard -> DialogCallbacks.BasicDialog(
                onPositiveAction = {
                    dismissDialog()
                    navigateBack()
                },
                onNegativeAction = ::dismissDialog,
                onDismiss = ::dismissDialog,
            )

            TaskEntryDialogType.Failed -> DialogCallbacks.BasicDialog(
                onPositiveAction = ::dismissDialog,
                onDismiss = ::dismissDialog,
            )
        }
    //endregion

    private fun LocalTime.toMinutes(): Int = hour * 60 + minute

    private fun Int.toLocalTime(): LocalTime = LocalTime.of(this / 60, this % 60)

    private companion object {
        const val KEY_NAME = "name"
        const val KEY_TIME = "time"
        const val KEY_INITIAL_NAME = "initialName"
        const val KEY_INITIAL_TIME = "initialTime"
        const val KEY_LOADED = "loaded"
    }
}
