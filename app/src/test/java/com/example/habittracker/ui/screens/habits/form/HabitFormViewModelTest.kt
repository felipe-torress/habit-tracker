package com.example.habittracker.ui.screens.habits.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.data.model.Habit
import com.example.data.model.HabitColor
import com.example.data.repositories.HabitsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Clock
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset
import java.util.Collections
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

// The view model of the habit form. The main thread is a real single thread, as on the phone, and the repository
// runs on the IO thread. The tests check what the form keeps and saves, not what it draws.
class HabitFormViewModelTest {
    private lateinit var mainThread: ExecutorService
    private val viewModels = mutableListOf<HabitFormViewModel>()
    private val collectors = mutableListOf<Job>()
    private val events = mutableMapOf<HabitFormViewModel, MutableList<HabitFormViewModel.HabitFormEvent>>()

    @Before
    fun setUp() {
        mainThread = Executors.newSingleThreadExecutor()
        Dispatchers.setMain(mainThread.asCoroutineDispatcher())
    }

    // The view models keep running on the main thread, so they are cancelled and waited for before it is reset
    @After
    fun tearDown() {
        collectors.forEach { it.cancel() }
        viewModels.forEach { it.viewModelScope.cancel() }
        runBlocking {
            collectors.forEach { it.join() }
            viewModels.forEach { it.viewModelScope.coroutineContext.job.join() }
        }
        Dispatchers.resetMain()
        mainThread.shutdown()
    }

    //region --- A habit with a name and a time ---
    // C-1: with only a name and a time, the habit is saved for every day, and the form leaves
    @Test
    fun aHabitNeedsOnlyANameAndATimeAndIsSavedForEveryDay() {
        val repository = FakeHabitsRepository()
        val viewModel = viewModel(repository)
        viewModel.updateName("Walk")
        viewModel.onTimePickerConfirm(LocalTime.of(7, 0))

        viewModel.onContinueClick()
        viewModel.onSaveClick()

        val habit = awaitSaved(repository)
        assertEquals("Walk", habit.name)
        assertEquals(DayOfWeek.entries, habit.daysOfWeek)
        assertEquals(LocalTime.of(7, 0), habit.time)
        assertNull(habit.preparationStep)
        assertEquals(listOf(HabitFormViewModel.HabitFormEvent.NavigateBack), recordedEvents(viewModel))
    }

    // C-2: "Continue" waits for a name and a time
    @Test
    fun continueWaitsForANameAndATime() {
        val viewModel = viewModel()

        assertFalse(viewModel.isContinueEnabled.value)
        viewModel.updateName("   ")
        viewModel.onTimePickerConfirm(LocalTime.of(7, 0))
        assertFalse(viewModel.isContinueEnabled.value)
        viewModel.updateName("Walk")
        assertTrue(awaitValue(viewModel.isContinueEnabled) { it })
    }

    @Test
    fun canceledTimePickerLeavesTheTimeEmpty() {
        val viewModel = viewModel()
        viewModel.onTimeClick()
        viewModel.onTimePickerDismiss()

        assertNull(viewModel.draft.value.time)
        assertFalse(viewModel.isTimePickerVisible.value)
    }

    @Test
    fun theNameAndTheGoalAreTrimmedWhenSaved() {
        val repository = FakeHabitsRepository()
        val viewModel = viewModel(repository)
        viewModel.updateName("  Walk  ")
        viewModel.updateGoal("  20 min  ")
        viewModel.onTimePickerConfirm(LocalTime.of(7, 0))
        viewModel.onContinueClick()

        viewModel.onSaveClick()

        val habit = awaitSaved(repository)
        assertEquals("Walk", habit.name)
        assertEquals("20 min", habit.dailyGoal)
    }

    @Test
    fun theNameStopsAtTheLimit() {
        val viewModel = viewModel()
        viewModel.updateName("a".repeat(50))
        assertEquals(HabitFormDraft.MAX_NAME_LENGTH, viewModel.draft.value.name.length)
    }
    //endregion

    //region --- Days ---
    // C-4: at least one day stays selected
    @Test
    fun theOnlySelectedDayStaysSelected() {
        val viewModel = viewModel()
        // Leaves only Monday selected: the six other days are tapped off
        listOf(
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY,
            DayOfWeek.SATURDAY,
            DayOfWeek.SUNDAY,
        )
            .forEach { viewModel.onDayClick(it) }
        assertEquals(listOf(DayOfWeek.MONDAY), viewModel.draft.value.days)

        viewModel.onDayClick(DayOfWeek.MONDAY)
        assertEquals(listOf(DayOfWeek.MONDAY), viewModel.draft.value.days)

        viewModel.onDayClick(DayOfWeek.TUESDAY)
        assertEquals(listOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY), viewModel.draft.value.days)
    }
    //endregion

    //region --- Answers ---
    // C-6: a written answer is the selected one
    @Test
    fun aWrittenAnswerIsTheSelectedOne() {
        val viewModel = viewModel()
        viewModel.onWriteOwnClick(HabitQuestion.TRIGGER)
        viewModel.onOwnTextChange("Feed the cat")
        viewModel.onOwnConfirm()

        assertEquals("Feed the cat", viewModel.draft.value.trigger.selected)
        assertEquals("Feed the cat", viewModel.draft.value.trigger.written)
        assertNull(viewModel.draft.value.ownField)
    }

    // C-7: tapping the selected answer clears it, and the written answer stays as an option
    @Test
    fun aSelectedAnswerCanBeClearedAndTheOwnOneStaysAsAnOption() {
        val viewModel = viewModel()
        viewModel.onAnswerClick(HabitQuestion.TRIGGER, "Brush my teeth")
        viewModel.onAnswerClick(HabitQuestion.TRIGGER, "Brush my teeth")
        assertNull(viewModel.draft.value.trigger.selected)

        viewModel.onWriteOwnClick(HabitQuestion.TRIGGER)
        viewModel.onOwnTextChange("Feed the cat")
        viewModel.onOwnConfirm()
        viewModel.onAnswerClick(HabitQuestion.TRIGGER, "Feed the cat")

        assertNull(viewModel.draft.value.trigger.selected)
        assertEquals("Feed the cat", viewModel.draft.value.trigger.written)
    }

    @Test
    fun anEmptyOwnAnswerChangesNothing() {
        val viewModel = viewModel()
        viewModel.onWriteOwnClick(HabitQuestion.PREPARATION)
        viewModel.onOwnTextChange("   ")
        viewModel.onOwnConfirm()

        assertNull(viewModel.draft.value.preparation.selected)
        assertNull(viewModel.draft.value.preparation.written)
        assertNull(viewModel.draft.value.ownField)
    }

    @Test
    fun aTextNotConfirmedBecomesTheAnswerWhenSaving() {
        val repository = FakeHabitsRepository()
        val viewModel = viewModel(repository)
        viewModel.updateName("Walk")
        viewModel.onTimePickerConfirm(LocalTime.of(7, 0))
        viewModel.onContinueClick()
        viewModel.onWriteOwnClick(HabitQuestion.TRIGGER)
        viewModel.onOwnTextChange("Stretch")

        viewModel.onSaveClick()

        assertEquals("Stretch", awaitSaved(repository).trigger)
    }

    @Test
    fun aTextNotConfirmedBecomesTheAnswerWhenGoingBack() {
        val viewModel = viewModel()
        viewModel.updateName("Walk")
        viewModel.onTimePickerConfirm(LocalTime.of(7, 0))
        viewModel.onContinueClick()
        viewModel.onWriteOwnClick(HabitQuestion.TWO_MINUTE_VERSION)
        viewModel.onOwnTextChange("Read one page")

        viewModel.onBackClick()

        assertEquals("Read one page", viewModel.draft.value.twoMinuteVersion.selected)
        assertEquals(HabitFormStep.NEW_HABIT, viewModel.draft.value.step)
    }

    @Test
    fun theOptionsAreTheSuggestionsPlusTheOwnAnswerWhenItIsNotAmongThem() {
        assertEquals(listOf("A", "B", "Mine"), listOf("A", "B").withOwnAnswer(HabitAnswer(written = "Mine")))
        assertEquals(listOf("A", "B"), listOf("A", "B").withOwnAnswer(HabitAnswer(written = "A")))
        assertEquals(listOf("A", "B"), listOf("A", "B").withOwnAnswer(HabitAnswer()))
    }
    //endregion

    //region --- Going back and leaving ---
    // C-8: going back a step keeps the answers and the tasks
    @Test
    fun goingBackAndOnAgainKeepsTheAnswersAndTheTasks() {
        val viewModel = viewModel()
        viewModel.updateName("Walk")
        viewModel.onTimePickerConfirm(LocalTime.of(7, 0))
        viewModel.onContinueClick()
        viewModel.onAnswerClick(HabitQuestion.TRIGGER, "Wake up")
        viewModel.addTask("Stretch", LocalTime.of(6, 50))

        viewModel.onBackClick()
        viewModel.onContinueClick()

        assertEquals("Wake up", viewModel.draft.value.trigger.selected)
        assertEquals(listOf("Stretch"), viewModel.draft.value.tasks.map { it.name })
    }

    // C-9: leaving with a change asks first. "Keep editing" stays, and "Discard" leaves
    @Test
    fun leavingWithAChangeAsksBeforeLeaving() {
        val viewModel = viewModel()
        viewModel.updateName("Walk")

        viewModel.onBackClick()
        assertTrue(viewModel.isDiscardVisible.value)
        assertEquals(emptyList<HabitFormViewModel.HabitFormEvent>(), recordedEvents(viewModel))

        viewModel.onKeepEditingClick()
        assertFalse(viewModel.isDiscardVisible.value)
        assertEquals(emptyList<HabitFormViewModel.HabitFormEvent>(), recordedEvents(viewModel))

        viewModel.onBackClick()
        viewModel.onDiscardConfirm()
        assertEquals(listOf(HabitFormViewModel.HabitFormEvent.NavigateBack), recordedEvents(viewModel))
    }

    @Test
    fun leavingWithoutAChangeLeavesAtOnce() {
        val viewModel = viewModel()
        viewModel.onBackClick()

        assertFalse(viewModel.isDiscardVisible.value)
        assertEquals(listOf(HabitFormViewModel.HabitFormEvent.NavigateBack), recordedEvents(viewModel))
    }

    @Test
    fun twoTapsOnTheArrowLeaveOnce() {
        val viewModel = viewModel()
        viewModel.onBackClick()
        viewModel.onBackClick()

        assertEquals(listOf(HabitFormViewModel.HabitFormEvent.NavigateBack), recordedEvents(viewModel))
    }
    //endregion

    //region --- What is typed survives the screen being recreated ---
    // C-10: a new view model with the saved state has the same form, and leaving still asks
    @Test
    fun aRecreatedFormHasTheSameDraftAndStillAsks() {
        val savedState = SavedStateHandle()
        val first = viewModel(savedState = savedState)
        first.updateName("Walk")
        first.onTimePickerConfirm(LocalTime.of(18, 0))
        first.onContinueClick()
        first.onAnswerClick(HabitQuestion.PREPARATION, "Choose the place")
        first.addTask("Walk", LocalTime.of(18, 0))

        val recreated = viewModel(savedState = savedState)

        assertEquals(first.draft.value, recreated.draft.value)
        assertEquals(first.draft.value.habitId, recreated.draft.value.habitId)
        // The draft is on the second step: the first back goes to the first step, and the next one asks
        recreated.onBackClick()
        assertEquals(HabitFormStep.NEW_HABIT, recreated.draft.value.step)
        assertFalse(recreated.isDiscardVisible.value)
        recreated.onBackClick()
        assertTrue(recreated.isDiscardVisible.value)
    }
    //endregion

    //region --- Saving ---
    // C-11: two quick taps save one habit, and it leaves once
    @Test
    fun twoQuickTapsSaveOneHabitOnce() {
        val repository = FakeHabitsRepository()
        val viewModel = viewModel(repository)
        viewModel.updateName("Walk")
        viewModel.onTimePickerConfirm(LocalTime.of(7, 0))
        viewModel.onContinueClick()

        viewModel.onSaveClick()
        viewModel.onSaveClick()

        awaitSaved(repository)
        viewModel.onSaveClick()
        assertEquals(1, repository.saved.size)
        assertEquals(listOf(HabitFormViewModel.HabitFormEvent.NavigateBack), recordedEvents(viewModel))
    }

    // C-19: a failed save keeps everything typed, and "Try again" saves
    @Test
    fun aFailedSaveKeepsTheDraftAndTryAgainSaves() {
        val repository = FakeHabitsRepository().apply { failWrites = true }
        val viewModel = viewModel(repository)
        viewModel.updateName("Walk")
        viewModel.onTimePickerConfirm(LocalTime.of(7, 0))
        viewModel.onContinueClick()
        val draftBefore = viewModel.draft.value

        viewModel.onSaveClick()

        assertTrue(awaitValue(viewModel.isSaveFailed) { it })
        assertEquals(draftBefore, viewModel.draft.value)
        assertTrue(recordedEvents(viewModel).isEmpty())

        repository.failWrites = false
        viewModel.onSaveClick()

        awaitSaved(repository)
        assertEquals(listOf(HabitFormViewModel.HabitFormEvent.NavigateBack), recordedEvents(viewModel))
    }

    @Test
    fun theMessageOfAFailedSaveStaysUntilAChange() {
        val repository = FakeHabitsRepository().apply { failWrites = true }
        val viewModel = viewModel(repository)
        viewModel.updateName("Walk")
        viewModel.onTimePickerConfirm(LocalTime.of(7, 0))
        viewModel.onContinueClick()
        viewModel.onSaveClick()
        assertTrue(awaitValue(viewModel.isSaveFailed) { it })

        viewModel.updateGoal("x")

        assertFalse(viewModel.isSaveFailed.value)
    }

    // The tasks of the form are saved with the habit, in the order they were added
    @Test
    fun theTasksOfTheFormAreSavedWithTheHabitInTheOrderTheyWereAdded() {
        val repository = FakeHabitsRepository()
        val viewModel = viewModel(repository)
        viewModel.updateName("Health")
        viewModel.onTimePickerConfirm(LocalTime.of(7, 0))
        viewModel.onContinueClick()
        viewModel.addTask("Walk", LocalTime.of(7, 0))
        viewModel.addTask("Read", LocalTime.of(8, 0))
        viewModel.addTask("Stretch", LocalTime.of(9, 0))
        val second = viewModel.draft.value.tasks[1].id
        viewModel.editTask(second, "Read more", LocalTime.of(8, 30))
        viewModel.deleteTask(viewModel.draft.value.tasks[2].id)

        viewModel.onSaveClick()

        val habit = awaitSaved(repository)
        assertEquals(listOf("Walk", "Read more"), habit.tasks.map { it.name })
        assertEquals(LocalTime.of(8, 30), habit.tasks[1].time)
        assertTrue(habit.tasks.all { it.habitId == habit.id })
    }

    @Test
    fun theTaskOfTheFormIsFoundByItsId() {
        val viewModel = viewModel()
        viewModel.addTask("Walk", LocalTime.of(7, 0))
        val id = viewModel.draft.value.tasks.single().id

        assertEquals("Walk", viewModel.findTask(id)?.name)
        assertNull(viewModel.findTask("missing"))
    }
    //endregion

    // C-9: each thing changed alone asks before leaving the first step. Nothing is left out: the name, the goal,
    // the color, the days, the time, the three answers, a task and a text typed but not confirmed
    @Test
    fun eachChangeAloneAsksBeforeLeavingTheFirstStep() {
        val changes: List<Pair<String, (HabitFormViewModel) -> Unit>> = listOf(
            "name" to { vm -> vm.updateName("Walk") },
            "goal" to { vm -> vm.updateGoal("20 min") },
            "color" to { vm -> vm.onColorClick(HabitColor.GREEN) },
            "days" to { vm -> vm.onDayClick(DayOfWeek.MONDAY) },
            "time" to { vm -> vm.onTimePickerConfirm(LocalTime.of(7, 0)) },
            "preparation" to { vm -> vm.onAnswerClick(HabitQuestion.PREPARATION, "Shoes by the door") },
            "trigger" to { vm -> vm.onAnswerClick(HabitQuestion.TRIGGER, "Wake up") },
            "two-minute version" to { vm -> vm.onAnswerClick(HabitQuestion.TWO_MINUTE_VERSION, "Walk to the corner") },
            "task" to { vm -> vm.addTask("Stretch", LocalTime.of(6, 50)) },
            "typed, not confirmed" to { vm ->
                vm.onWriteOwnClick(HabitQuestion.TRIGGER)
                vm.onOwnTextChange("Feed the cat")
            },
        )
        changes.forEach { (label, change) ->
            val viewModel = viewModel()
            change(viewModel)
            viewModel.onBackClick()
            assertTrue("Asks for: $label", viewModel.isDiscardVisible.value)
            assertEquals("Leaves for: $label", emptyList<HabitFormViewModel.HabitFormEvent>(), recordedEvents(viewModel))
        }
    }

    // C-2: the four rows of the table. "Continue" is enabled only with a name that is not only spaces and a time
    @Test
    fun theContinueRowsOfTheTable() {
        val rows = listOf(
            Triple("", LocalTime.of(7, 0), false),
            Triple("   ", LocalTime.of(7, 0), false),
            Triple("Walk", null, false),
            Triple("Walk", LocalTime.of(7, 0), true),
        )
        rows.forEach { (name, time, enabled) ->
            val viewModel = viewModel()
            viewModel.updateName(name)
            time?.let { viewModel.onTimePickerConfirm(it) }
            assertEquals("name=[$name] time=$time", enabled, awaitValue(viewModel.isContinueEnabled) { it == enabled })
        }
    }

    // C-6 and C-7: a text typed for one question, when another question opens, becomes the answer of the first one
    @Test
    fun aTextTypedForOneQuestionBecomesItsAnswerWhenAnotherOpens() {
        val viewModel = viewModel()
        viewModel.onWriteOwnClick(HabitQuestion.TRIGGER)
        viewModel.onOwnTextChange("Feed the cat")

        viewModel.onWriteOwnClick(HabitQuestion.TWO_MINUTE_VERSION)

        assertEquals("Feed the cat", viewModel.draft.value.trigger.selected)
        assertEquals(HabitQuestion.TWO_MINUTE_VERSION, viewModel.draft.value.ownField?.question)
        assertEquals("", viewModel.draft.value.ownField?.text)
    }

    //region --- Helpers ---
    private fun viewModel(
        repository: FakeHabitsRepository = FakeHabitsRepository(),
        savedState: SavedStateHandle = SavedStateHandle(),
    ): HabitFormViewModel {
        val viewModel = HabitFormViewModel(
            savedStateHandle = savedState,
            habitsRepository = repository,
            clock = fixedClock,
        )
        viewModels += viewModel
        val list = mutableListOf<HabitFormViewModel.HabitFormEvent>()
        events[viewModel] = list
        collectors += CoroutineScope(Dispatchers.Unconfined).launch {
            viewModel.uiEvent.collect { list += it }
        }
        return viewModel
    }

    private fun recordedEvents(viewModel: HabitFormViewModel): List<HabitFormViewModel.HabitFormEvent> =
        events.getValue(
            viewModel,
        ).toList()

    private fun awaitSaved(repository: FakeHabitsRepository): Habit {
        val deadline = System.currentTimeMillis() + 5_000
        while (repository.saved.isEmpty() && System.currentTimeMillis() < deadline) Thread.sleep(5)
        check(repository.saved.isNotEmpty()) { "The habit was not saved in time" }
        return repository.saved.last()
    }

    private fun <T> awaitValue(
        flow: StateFlow<T>,
        predicate: (T) -> Boolean,
    ): T = runBlocking { withTimeout(5_000) { flow.first(predicate) } }

    private class FakeHabitsRepository : HabitsRepository {
        val saved: MutableList<Habit> = Collections.synchronizedList(mutableListOf())

        @Volatile
        var failWrites = false

        override suspend fun saveHabit(habit: Habit) {
            if (failWrites) throw IllegalStateException("write failed")
            saved += habit
        }

        override suspend fun deleteHabit(habitId: String) = Unit

        override fun getAllHabits(): Flow<List<Habit>> = flowOf(saved.toList())

        override fun getHabitById(habitId: String): Flow<Habit?> = flowOf(saved.lastOrNull { it.id == habitId })
    }

    private companion object {
        val fixedClock: Clock = Clock.fixed(Instant.parse("2026-12-29T10:00:00Z"), ZoneOffset.UTC)
    }
    //endregion
}
