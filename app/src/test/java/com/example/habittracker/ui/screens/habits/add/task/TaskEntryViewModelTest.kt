package com.example.habittracker.ui.screens.habits.add.task

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.data.model.HabitColor
import com.example.data.model.HabitTask
import com.example.data.repositories.HabitTasksRepository
import com.example.data.repositories.temporary.TemporaryHabitRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import timber.log.Timber
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.Collections
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

// The main thread is a real single thread, as on the phone. Values that are derived from the state are read
// only after they are awaited, because they are updated on that thread.
class TaskEntryViewModelTest {
    private lateinit var mainThread: ExecutorService
    private val viewModels = mutableListOf<TaskEntryViewModel>()

    @Before
    fun setUp() {
        mainThread = Executors.newSingleThreadExecutor()
        Dispatchers.setMain(mainThread.asCoroutineDispatcher())
    }

    // The view models of a test keep running on the main thread (the entry state is collected at once), so they
    // are cancelled and waited for before the main thread is reset and shut down
    @After
    fun tearDown() {
        viewModels.forEach { it.viewModelScope.cancel() }
        runBlocking { viewModels.forEach { it.viewModelScope.coroutineContext.job.join() } }
        Dispatchers.resetMain()
        mainThread.shutdown()
    }

    //region --- Could not save or delete, outside the form ---
    // A failed add, change or delete shows the generic dialog. "OK" only closes it, and what was typed stays
    @Test
    fun aFailedAddShowsTheDialogAndKeepsWhatWasTyped() {
        val repository = FakeHabitTasksRepository().apply { failWrites = true }
        val viewModel = viewModel(repository = repository)
        viewModel.loadTask(TaskEntryFlow.SavedTask.Add(habitId = "h1"))
        viewModel.updateName("Walk")
        viewModel.onTimePickerConfirm(LocalTime.of(7, 0))
        awaitValue(viewModel.isConfirmEnabled) { it }

        viewModel.onConfirmTaskEntryClick()

        awaitValue(viewModel.isDialogVisible) { it }
        assertEquals(TaskEntryDialogType.Failed, viewModel.dialogType.value)
        viewModel.dialogCallbacks.value.onPositiveAction()
        assertFalse(viewModel.isDialogVisible.value)
        assertEquals("Walk", awaitValue(viewModel.taskEntryData) { it.name == "Walk" }.name)
    }

    @Test
    fun aFailedChangeShowsTheDialogAndKeepsWhatWasTyped() {
        val repository = FakeHabitTasksRepository(task(id = "t1", name = "Stretch", hour = 7)).apply { failWrites = true }
        val viewModel = viewModel(repository = repository)
        viewModel.loadTask(TaskEntryFlow.SavedTask.Edit(taskId = "t1"))
        awaitValue(viewModel.taskEntryData) { it.name == "Stretch" }
        viewModel.updateName("Stretch more")
        awaitValue(viewModel.taskEntryData) { it.name == "Stretch more" }

        viewModel.onConfirmTaskEntryClick()

        awaitValue(viewModel.isDialogVisible) { it }
        assertEquals(TaskEntryDialogType.Failed, viewModel.dialogType.value)
        assertEquals("Stretch more", viewModel.taskEntryData.value.name)
    }

    @Test
    fun aFailedDeleteShowsTheDialogAndKeepsWhatWasTyped() {
        val repository = FakeHabitTasksRepository(task(id = "t1", name = "Stretch", hour = 7)).apply { failWrites = true }
        val viewModel = viewModel(repository = repository)
        viewModel.loadTask(TaskEntryFlow.SavedTask.Edit(taskId = "t1"))
        awaitValue(viewModel.taskEntryData) { it.name == "Stretch" }
        viewModel.updateName("Stretch more")
        awaitValue(viewModel.taskEntryData) { it.name == "Stretch more" }
        viewModel.onDeleteTaskClick()

        viewModel.dialogCallbacks.value.onPositiveAction()

        awaitValue(viewModel.isDialogVisible) { it }
        assertEquals(TaskEntryDialogType.Failed, viewModel.dialogType.value)
        assertEquals("Stretch more", viewModel.taskEntryData.value.name)
        assertTrue(repository.deleted.isEmpty())
    }
    //endregion

    //region --- Tasks ---
    // "Delete task" asks first, and canceling keeps the task
    @Test
    fun deleteAsksFirstAndCancelingKeepsTheTask() {
        val repository = FakeHabitTasksRepository(task(id = "t1", name = "Stretch", hour = 7))
        val viewModel = viewModel(repository = repository)
        viewModel.loadTask(TaskEntryFlow.SavedTask.Edit(taskId = "t1"))
        awaitValue(viewModel.taskEntryData) { it.name == "Stretch" }

        viewModel.onDeleteTaskClick()
        assertTrue(viewModel.isDialogVisible.value)
        assertEquals(TaskEntryDialogType.Confirmation.Delete, viewModel.dialogType.value)

        viewModel.dialogCallbacks.value.onNegativeAction()
        assertFalse(viewModel.isDialogVisible.value)
        assertTrue(repository.deleted.isEmpty())
    }

    // Leaving with a change asks, and nothing leaves until the person decides
    @Test
    fun leavingWithAChangeAsksBeforeLeaving() {
        val viewModel = viewModel()
        viewModel.loadTask(TaskEntryFlow.SavedTask.Add(habitId = "h1"))
        viewModel.updateName("Walk")
        awaitValue(viewModel.isLeaveAsked) { it }

        viewModel.onCloseClick()

        assertTrue(viewModel.isDialogVisible.value)
        assertEquals(TaskEntryDialogType.Discard, viewModel.dialogType.value)
        assertNull(runBlocking { withTimeoutOrNull(300) { viewModel.uiEvent.first() } })
    }

    // With no change, the screen leaves at once
    @Test
    fun leavingWithoutAChangeLeavesAtOnce() {
        val viewModel = viewModel()
        viewModel.loadTask(TaskEntryFlow.SavedTask.Add(habitId = "h1"))

        viewModel.onCloseClick()

        assertEquals(TaskEntryViewModel.TaskEntryEvent.NavigateBack, awaitValue(viewModel.uiEvent) { true })
    }

    // Two quick taps save one task
    @Test
    fun twoQuickTapsSaveOneTask() {
        val repository = FakeHabitTasksRepository()
        val viewModel = viewModel(repository = repository)
        viewModel.loadTask(TaskEntryFlow.SavedTask.Add(habitId = "h1"))
        viewModel.updateName("Walk")
        viewModel.onTimePickerConfirm(LocalTime.of(7, 0))
        awaitValue(viewModel.isConfirmEnabled) { it }

        viewModel.onConfirmTaskEntryClick()
        viewModel.onConfirmTaskEntryClick()

        assertEquals(TaskEntryViewModel.TaskEntryEvent.NavigateBack, awaitValue(viewModel.uiEvent) { true })
        assertEquals(1, repository.created.size)
    }

    // Spaces at the start and the end are removed when saving
    @Test
    fun spacesAtTheStartAndEndAreRemovedWhenSaving() {
        val repository = FakeHabitTasksRepository()
        val viewModel = viewModel(repository = repository)
        viewModel.loadTask(TaskEntryFlow.SavedTask.Add(habitId = "h1"))
        viewModel.updateName("  Walk  ")
        viewModel.onTimePickerConfirm(LocalTime.of(7, 0))
        awaitValue(viewModel.isConfirmEnabled) { it }

        viewModel.onConfirmTaskEntryClick()

        awaitValue(viewModel.uiEvent) { true }
        assertEquals("Walk", repository.created.single().name)
    }

    @Test
    fun spacesAtTheStartAndEndAreRemovedWhenEditing() {
        val repository = FakeHabitTasksRepository(task(id = "t1", name = "Stretch", hour = 7))
        val viewModel = viewModel(repository = repository)
        viewModel.loadTask(TaskEntryFlow.SavedTask.Edit(taskId = "t1"))
        awaitValue(viewModel.taskEntryData) { it.name == "Stretch" }
        viewModel.updateName(" Stretch ")
        awaitValue(viewModel.taskEntryData) { it.name == " Stretch " }

        viewModel.onConfirmTaskEntryClick()

        awaitValue(viewModel.uiEvent) { true }
        assertEquals("Stretch", repository.updated.single().name)
    }

    // A longer name saved before can be saved with only its time changed. Editing the name again applies the limit
    @Test
    fun aLongerNameSavedBeforeCanBeSavedWithOnlyTheTimeChanged() {
        val longName = "a".repeat(41)
        val repository = FakeHabitTasksRepository(task(id = "t1", name = longName, hour = 7))
        val viewModel = viewModel(repository = repository)
        viewModel.loadTask(TaskEntryFlow.SavedTask.Edit(taskId = "t1"))
        awaitValue(viewModel.taskEntryData) { it.name == longName }

        viewModel.onTimePickerConfirm(LocalTime.of(8, 0))
        awaitValue(viewModel.isConfirmEnabled) { it }
        viewModel.onConfirmTaskEntryClick()

        awaitValue(viewModel.uiEvent) { true }
        assertEquals(longName, repository.updated.single().name)
        assertEquals(LocalTime.of(8, 0), repository.updated.single().time)
    }

    @Test
    fun editingALongerNameAgainAppliesTheLimit() {
        val longName = "a".repeat(41)
        val repository = FakeHabitTasksRepository(task(id = "t1", name = longName, hour = 7))
        val viewModel = viewModel(repository = repository)
        viewModel.loadTask(TaskEntryFlow.SavedTask.Edit(taskId = "t1"))
        awaitValue(viewModel.taskEntryData) { it.name == longName }

        viewModel.updateName(longName + "b")

        assertTrue(awaitValue(viewModel.isNameTooLong) { it })
        assertFalse(awaitValue(viewModel.isConfirmEnabled) { !it })
    }

    // The arrow tapped twice gives one event
    @Test
    fun twoTapsOnTheArrowLeaveOnce() {
        val viewModel = viewModel()
        viewModel.loadTask(TaskEntryFlow.SavedTask.Add(habitId = "h1"))

        viewModel.onCloseClick()
        viewModel.onCloseClick()

        assertEquals(TaskEntryViewModel.TaskEntryEvent.NavigateBack, awaitValue(viewModel.uiEvent) { true })
        assertNull(runBlocking { withTimeoutOrNull(300) { viewModel.uiEvent.first() } })
    }

    // The arrow during a save gives one event, and the save that ends after it does not send another
    @Test
    fun theArrowDuringASaveLeavesOnce() {
        val repository = FakeHabitTasksRepository()
        val gate = CompletableDeferred<Unit>()
        repository.gate = gate
        val viewModel = viewModel(repository = repository)
        viewModel.loadTask(TaskEntryFlow.SavedTask.Add(habitId = "h1"))
        viewModel.updateName("Walk")
        viewModel.onTimePickerConfirm(LocalTime.of(7, 0))
        awaitValue(viewModel.isConfirmEnabled) { it }
        viewModel.onConfirmTaskEntryClick()
        awaitValue(viewModel.isLeaveAsked) { !it }

        viewModel.onCloseClick()
        assertEquals(TaskEntryViewModel.TaskEntryEvent.NavigateBack, awaitValue(viewModel.uiEvent) { true })

        gate.complete(Unit)
        assertNull(runBlocking { withTimeoutOrNull(300) { viewModel.uiEvent.first() } })
    }
    //endregion

    //region --- Typed text survives the screen being recreated ---
    @Test
    fun aRecreatedScreenKeepsWhatWasTypedAndLoadsTheTaskOnce() {
        val repository = FakeHabitTasksRepository(task(id = "t1", name = "Stretch", hour = 7))
        val savedState = SavedStateHandle()
        val first = viewModel(repository = repository, savedState = savedState)
        first.loadTask(TaskEntryFlow.SavedTask.Edit(taskId = "t1"))
        awaitValue(first.taskEntryData) { it.name == "Stretch" }
        awaitLoaded(savedState)
        first.updateName("Typed")
        awaitValue(first.taskEntryData) { it.name == "Typed" }

        val recreated = viewModel(repository = repository, savedState = savedState)
        recreated.loadTask(TaskEntryFlow.SavedTask.Edit(taskId = "t1"))

        assertEquals("Typed", awaitValue(recreated.taskEntryData) { it.name == "Typed" }.name)
        assertEquals(1, repository.loads)
    }
    //endregion

    //region --- Nothing typed reaches a log ---
    @Test
    fun nothingTypedReachesTheLogWhenLoadingAddingEditingOrDeleting() {
        val tree = CollectingTree()
        Timber.plant(tree)
        try {
            // Loading, then each write with success
            val repository = FakeHabitTasksRepository(task(id = "t1", name = "Zebra walk", hour = 7))
            val loaded = viewModel(repository = repository)
            loaded.loadTask(TaskEntryFlow.SavedTask.Edit(taskId = "t1"))
            awaitValue(loaded.taskEntryData) { it.name == "Zebra walk" }

            val added = viewModel(repository = repository)
            added.loadTask(TaskEntryFlow.SavedTask.Add(habitId = "h1"))
            added.updateName("Zebra read")
            added.onTimePickerConfirm(LocalTime.of(7, 0))
            awaitValue(added.isConfirmEnabled) { it }
            added.onConfirmTaskEntryClick()
            awaitValue(added.uiEvent) { true }

            val edited = viewModel(repository = repository)
            edited.loadTask(TaskEntryFlow.SavedTask.Edit(taskId = "t1"))
            awaitValue(edited.taskEntryData) { it.name == "Zebra walk" }
            edited.updateName("Zebra edit")
            awaitValue(edited.taskEntryData) { it.name == "Zebra edit" }
            edited.onConfirmTaskEntryClick()
            awaitValue(edited.uiEvent) { true }

            val deleted = viewModel(repository = repository)
            deleted.loadTask(TaskEntryFlow.SavedTask.Edit(taskId = "t1"))
            awaitValue(deleted.taskEntryData) { it.name == "Zebra walk" }
            deleted.onDeleteTaskClick()
            deleted.dialogCallbacks.value.onPositiveAction()
            awaitValue(deleted.uiEvent) { true }

            // The same writes with a failure
            repository.failWrites = true
            val failedAdd = viewModel(repository = repository)
            failedAdd.loadTask(TaskEntryFlow.SavedTask.Add(habitId = "h1"))
            failedAdd.updateName("Zebra add")
            failedAdd.onTimePickerConfirm(LocalTime.of(7, 0))
            awaitValue(failedAdd.isConfirmEnabled) { it }
            failedAdd.onConfirmTaskEntryClick()
            awaitValue(failedAdd.isDialogVisible) { it }

            val failedEdit = viewModel(repository = repository)
            failedEdit.loadTask(TaskEntryFlow.SavedTask.Edit(taskId = "t1"))
            awaitValue(failedEdit.taskEntryData) { it.name == "Zebra walk" }
            failedEdit.updateName("Zebra failed edit")
            awaitValue(failedEdit.taskEntryData) { it.name == "Zebra failed edit" }
            failedEdit.onConfirmTaskEntryClick()
            awaitValue(failedEdit.isDialogVisible) { it }

            val failedDelete = viewModel(repository = repository)
            failedDelete.loadTask(TaskEntryFlow.SavedTask.Edit(taskId = "t1"))
            awaitValue(failedDelete.taskEntryData) { it.name == "Zebra walk" }
            failedDelete.onDeleteTaskClick()
            failedDelete.dialogCallbacks.value.onPositiveAction()
            awaitValue(failedDelete.isDialogVisible) { it }

            assertTrue(tree.lines.isNotEmpty())
            assertTrue(tree.lines.none { it.contains("Zebra") })
        } finally {
            Timber.uproot(tree)
        }
    }
    //endregion

    //region --- Helpers ---
    private fun viewModel(
        repository: FakeHabitTasksRepository = FakeHabitTasksRepository(),
        savedState: SavedStateHandle = SavedStateHandle(),
    ): TaskEntryViewModel {
        val viewModel = TaskEntryViewModel(
            savedStateHandle = savedState,
            temporaryHabitRepository = FakeTemporaryHabitRepository(),
            habitTasksRepository = repository,
        )
        viewModels += viewModel
        return viewModel
    }

    private fun task(
        id: String,
        name: String,
        hour: Int,
    ) = HabitTask(
        id = id,
        habitId = "h1",
        name = name,
        time = LocalTime.of(hour, 0),
        createdAt = ZonedDateTime.now(),
        updatedAt = ZonedDateTime.now(),
    )

    private fun <T> awaitValue(
        flow: Flow<T>,
        predicate: (T) -> Boolean,
    ): T = runBlocking { withTimeout(2000) { flow.first(predicate) } }

    // The task is saved in the SavedStateHandle once it is loaded. Waits for that, so the test does not race it
    private fun awaitLoaded(savedState: SavedStateHandle) {
        runBlocking {
            withTimeout(2000) {
                while (savedState.get<Boolean>("loaded") != true) delay(10)
            }
        }
    }

    private class CollectingTree : Timber.Tree() {
        val lines: MutableList<String> = Collections.synchronizedList(mutableListOf())

        override fun log(
            priority: Int,
            tag: String?,
            message: String,
            t: Throwable?,
        ) {
            lines.add(message)
            t?.let { lines.add(it.toString()) }
        }
    }

    private class FakeHabitTasksRepository(vararg initial: HabitTask) : HabitTasksRepository {
        val tasks: MutableMap<String, HabitTask> = initial.associateBy { it.id }.toMutableMap()
        var failWrites = false
        var gate: CompletableDeferred<Unit>? = null
        var loads = 0
        val created = mutableListOf<HabitTask>()
        val updated = mutableListOf<HabitTask>()
        val deleted = mutableListOf<String>()

        override suspend fun createHabitTask(habitTask: HabitTask) {
            failIfNeeded()
            created.add(habitTask)
        }

        override suspend fun createHabitTask(
            habitId: String,
            name: String,
            time: LocalTime,
        ) {
            gate?.await()
            failIfNeeded()
            created.add(
                HabitTask(
                    id = "new",
                    habitId = habitId,
                    name = name,
                    time = time,
                    createdAt = ZonedDateTime.now(),
                    updatedAt = ZonedDateTime.now(),
                ),
            )
        }

        override suspend fun deleteHabitTask(habitTaskId: String) {
            failIfNeeded()
            deleted.add(habitTaskId)
        }

        override fun getAllHabitTasks(): Flow<List<HabitTask>> = flowOf(tasks.values.toList())

        override fun getHabitTaskById(habitTaskId: String): Flow<HabitTask?> {
            loads++
            return flowOf(tasks[habitTaskId])
        }

        override suspend fun updateHabitTask(
            habitTaskId: String,
            name: String,
            time: LocalTime,
        ) {
            failIfNeeded()
            val old = tasks.getValue(habitTaskId)
            updated.add(old.copy(name = name, time = time))
        }

        override fun getHabitTasksFromHabit(habitId: String): Flow<List<HabitTask>?> =
            flowOf(
                tasks.values.filter {
                    it.habitId == habitId
                },
            )

        private fun failIfNeeded() {
            if (failWrites) throw IllegalStateException("write failed")
        }
    }

    private class FakeTemporaryHabitRepository : TemporaryHabitRepository {
        private val _temporaryTasks = MutableStateFlow<List<HabitTask>>(emptyList())
        override val temporaryTasks: StateFlow<List<HabitTask>> get() = _temporaryTasks.asStateFlow()

        override suspend fun createTask(
            name: String,
            time: LocalTime,
        ) = Unit

        override suspend fun editTask(
            taskId: String,
            name: String,
            time: LocalTime,
        ) = Unit

        override suspend fun deleteTask(taskId: String) = Unit

        override suspend fun saveTemporaryHabit(
            name: String,
            color: HabitColor,
        ) = Unit

        override fun discardTemporaryHabit() = Unit
    }
    //endregion
}
