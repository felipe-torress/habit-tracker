package com.example.habittracker.ui.screens.habits.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.data.model.Habit
import com.example.data.model.HabitColor
import com.example.data.model.HabitTask
import com.example.data.repositories.HabitsRepository
import com.example.habittracker.ui.screens.habits.form.suggestions.HabitSuggestions
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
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
import java.time.ZonedDateTime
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

    // C-6 and C-7: a suggestion tapped after a text that was not confirmed wins, on the save, the back and the next field.
    // The typed text stays as the person's own option (S-35)
    @Test
    fun anOptionTappedWithTheFieldOpenIsWhatIsSaved() {
        val repository = FakeHabitsRepository()
        val viewModel = onTheSecondStep(repository)
        typeOwn(viewModel, HabitQuestion.TRIGGER, "Stretch")

        viewModel.onAnswerClick(HabitQuestion.TRIGGER, "Wake up")

        assertNull(viewModel.draft.value.ownField)
        assertEquals(HabitAnswer(selected = "Wake up", written = "Stretch"), viewModel.draft.value.trigger)
        viewModel.onSaveClick()
        assertEquals("Wake up", awaitSaved(repository).trigger)
    }

    @Test
    fun anOptionTappedWithTheFieldOpenStaysWhenGoingBackOrOpeningAnotherField() {
        val back = onTheSecondStep()
        typeOwn(back, HabitQuestion.TRIGGER, "Stretch")
        back.onAnswerClick(HabitQuestion.TRIGGER, "Wake up")
        back.onBackClick()
        assertEquals("Wake up", back.draft.value.trigger.selected)

        val another = onTheSecondStep()
        typeOwn(another, HabitQuestion.TRIGGER, "Stretch")
        another.onAnswerClick(HabitQuestion.TRIGGER, "Wake up")
        another.onWriteOwnClick(HabitQuestion.PREPARATION)
        assertEquals("Wake up", another.draft.value.trigger.selected)
    }

    // C-7: clearing the selected answer while its field is open leaves it cleared
    @Test
    fun anAnswerClearedWithItsFieldOpenStaysCleared() {
        val repository = FakeHabitsRepository()
        val viewModel = onTheSecondStep(repository)
        typeOwn(viewModel, HabitQuestion.TRIGGER, "Feed the cat")
        viewModel.onOwnConfirm()
        viewModel.onWriteOwnClick(HabitQuestion.TRIGGER)

        viewModel.onAnswerClick(HabitQuestion.TRIGGER, "Feed the cat")
        viewModel.onSaveClick()

        assertNull(awaitSaved(repository).trigger)
        assertEquals("Feed the cat", viewModel.draft.value.trigger.written)
    }

    // C-6: a tap that only clears the answer is no choice against the new text, which stays the answer
    @Test
    fun aTextTypedStaysTheAnswerWhenTheOldOneIsOnlyCleared() {
        val repository = FakeHabitsRepository()
        val viewModel = onTheSecondStep(repository)
        viewModel.onAnswerClick(HabitQuestion.TRIGGER, "Wake up")
        typeOwn(viewModel, HabitQuestion.TRIGGER, "Stretch")

        viewModel.onAnswerClick(HabitQuestion.TRIGGER, "Wake up")

        assertNull(viewModel.draft.value.trigger.selected)
        assertEquals(OwnAnswerEdit(HabitQuestion.TRIGGER, "Stretch"), viewModel.draft.value.ownField)
        viewModel.onSaveClick()
        assertEquals("Stretch", awaitSaved(repository).trigger)
    }

    // C-6 and C-7: the own answer cleared stays as an option while another text is typed. The person has one own
    // answer for each question, so the new text takes its place only when it is confirmed
    @Test
    fun clearingTheOwnAnswerWhileAnotherIsTypedKeepsBothUntilTheTextIsConfirmed() {
        val repository = FakeHabitsRepository()
        val viewModel = onTheSecondStep(repository)
        typeOwn(viewModel, HabitQuestion.TRIGGER, "Feed the cat")
        viewModel.onOwnConfirm()
        viewModel.onWriteOwnClick(HabitQuestion.TRIGGER)
        viewModel.onOwnTextChange("Feed the dog")

        viewModel.onAnswerClick(HabitQuestion.TRIGGER, "Feed the cat")

        assertEquals(HabitAnswer(selected = null, written = "Feed the cat"), viewModel.draft.value.trigger)
        assertEquals(OwnAnswerEdit(HabitQuestion.TRIGGER, "Feed the dog"), viewModel.draft.value.ownField)
        viewModel.onSaveClick()
        assertEquals("Feed the dog", awaitSaved(repository).trigger)
    }

    // C-6: the field of another question is not lost by the tap
    @Test
    fun anOptionTappedKeepsTheFieldOpenForAnotherQuestion() {
        val repository = FakeHabitsRepository()
        val viewModel = onTheSecondStep(repository)
        typeOwn(viewModel, HabitQuestion.TWO_MINUTE_VERSION, "Read one page")

        viewModel.onAnswerClick(HabitQuestion.TRIGGER, "Wake up")

        assertEquals(OwnAnswerEdit(HabitQuestion.TWO_MINUTE_VERSION, "Read one page"), viewModel.draft.value.ownField)
        viewModel.onSaveClick()
        val habit = awaitSaved(repository)
        assertEquals("Wake up", habit.trigger)
        assertEquals("Read one page", habit.twoMinuteVersion)
    }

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

    // C-20: while a save runs, no task screen opens
    @Test
    fun noTaskOpensWhileASaveRuns() {
        val repository = FakeHabitsRepository()
        val viewModel = onTheSecondStep(repository)
        viewModel.addTask("Walk", LocalTime.of(7, 0))
        val gate = repository.holdWrites()
        viewModel.onSaveClick()

        viewModel.onAddTaskClick()
        viewModel.onTaskClick(viewModel.draft.value.tasks.single().id)

        gate.complete(Unit)
        awaitEvent(viewModel)
        assertEquals(listOf(HabitFormViewModel.HabitFormEvent.NavigateBack), recordedEvents(viewModel))
    }

    // What is on the screen is what is being saved: nothing in the form changes it until the save ends
    @Test
    fun nothingInTheFormChangesTheDraftWhileASaveRuns() {
        val repository = FakeHabitsRepository()
        val viewModel = onTheSecondStep(repository)
        val gate = repository.holdWrites()
        viewModel.onSaveClick()
        val saving = viewModel.draft.value

        viewModel.onAnswerClick(HabitQuestion.TRIGGER, "Wake up")
        viewModel.onWriteOwnClick(HabitQuestion.PREPARATION)
        viewModel.updateName("Run")
        viewModel.onBackClick()

        assertEquals(saving, viewModel.draft.value)
        assertFalse(viewModel.isDiscardVisible.value)
        gate.complete(Unit)
        awaitEvent(viewModel)
        assertEquals(listOf(HabitFormViewModel.HabitFormEvent.NavigateBack), recordedEvents(viewModel))
    }

    // C-20: nothing is saved from the moment a task screen is asked for until the form is shown again, so the task
    // confirmed there is saved with the habit
    @Test
    fun aSaveAskedAfterATaskStartsToOpenWaitsForTheReturn() {
        val repository = FakeHabitsRepository()
        val viewModel = onTheSecondStep(repository)
        viewModel.onAddTaskClick()

        viewModel.onSaveClick()

        assertFalse(viewModel.isSaving.value)
        viewModel.addTask("Walk", LocalTime.of(7, 0))
        viewModel.onFormShown()
        viewModel.onSaveClick()
        assertEquals(listOf("Walk"), awaitSaved(repository).tasks.map { it.name })
        assertEquals(1, repository.saved.size)
    }

    @Test
    fun aSaveAskedAfterATaskIsTappedWaitsForTheReturn() {
        val repository = FakeHabitsRepository()
        val viewModel = onTheSecondStep(repository)
        viewModel.addTask("Walk", LocalTime.of(7, 0))
        val taskId = viewModel.draft.value.tasks.single().id
        viewModel.onTaskClick(taskId)

        viewModel.onSaveClick()

        assertFalse(viewModel.isSaving.value)
        viewModel.editTask(taskId, "Walk fast", LocalTime.of(7, 0))
        viewModel.onFormShown()
        viewModel.onSaveClick()
        assertEquals(listOf("Walk fast"), awaitSaved(repository).tasks.map { it.name })
    }

    // C-19 and C-20: the same holds for "Try again", and a save that fails again keeps the task
    @Test
    fun tryAgainAskedAfterATaskStartsToOpenWaitsForTheReturn() {
        val repository = FakeHabitsRepository().apply { failWrites = true }
        val viewModel = onTheSecondStep(repository)
        viewModel.onSaveClick()
        assertTrue(awaitValue(viewModel.isSaveFailed) { it })
        viewModel.onAddTaskClick()

        viewModel.onSaveClick()

        assertFalse(viewModel.isSaving.value)
        viewModel.addTask("Walk", LocalTime.of(7, 0))
        viewModel.onFormShown()
        val gate = repository.holdWrites()
        viewModel.onSaveClick()
        assertTrue(viewModel.isSaving.value)
        gate.complete(Unit)
        assertTrue(awaitValue(viewModel.isSaveFailed) { it })
        assertEquals(listOf("Walk"), viewModel.draft.value.tasks.map { it.name })
    }

    // A form that left while the task screen covered it would wait for a return that a recreation forgets
    @Test
    fun theFormDoesNotLeaveWhileATaskOpens() {
        val viewModel = viewModel()
        viewModel.onAddTaskClick()

        viewModel.onBackClick()

        assertEquals(listOf(HabitFormViewModel.HabitFormEvent.NavigateToTaskEntryAdd), recordedEvents(viewModel))
        viewModel.onFormShown()
        viewModel.onBackClick()
        assertEquals(HabitFormViewModel.HabitFormEvent.NavigateBack, recordedEvents(viewModel).last())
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

    //region --- Editing a saved habit ---
    // C-12: an edit with only the days changed saves the whole habit as it was, except the days and the date of the change
    @Test
    fun editChangesOnlyTheDaysAndKeepsTheRestOfTheHabit() {
        val repository = FakeHabitsRepository(listOf(savedHabit))
        val viewModel = editViewModel(repository)

        viewModel.onDayClick(DayOfWeek.SATURDAY)
        viewModel.onDayClick(DayOfWeek.SUNDAY)
        viewModel.onSaveClick()

        val habit = awaitSaved(repository)
        assertEquals(savedHabit.copy(daysOfWeek = WEEKDAYS, updatedAt = fixedNow), habit)
        assertEquals(1, repository.rows.size)
    }

    // C-22: a name change keeps both tasks, with the same IDs and the same dates
    @Test
    fun editKeepsItsTasksWhenTheNameChanges() {
        val repository = FakeHabitsRepository(listOf(savedHabit))
        val viewModel = editViewModel(repository)

        viewModel.updateName("Wellness")
        viewModel.onSaveClick()

        val habit = awaitSaved(repository)
        assertEquals("Wellness", habit.name)
        assertEquals(listOf(walkTask, readTask), habit.tasks)
        assertEquals(createdAt, habit.createdAt)
    }

    // Each task keeps its own creation date. Its update date changes only when its name or its time does
    @Test
    fun aTaskKeepsItsOwnDatesUnlessItChanges() {
        val repository = FakeHabitsRepository(listOf(savedHabit))
        val viewModel = editViewModel(repository)

        viewModel.editTask("task-walk", "Walk", LocalTime.of(7, 0))
        viewModel.editTask("task-read", "Read", LocalTime.of(8, 30))
        viewModel.onSaveClick()

        val tasks = awaitSaved(repository).tasks.associateBy { it.id }
        assertEquals(walkTask, tasks.getValue("task-walk"))
        assertEquals(readTask.copy(time = LocalTime.of(8, 30), updatedAt = fixedNow), tasks.getValue("task-read"))
    }

    // C-9 in an edit: each field changed alone asks before leaving. Nothing is left out
    @Test
    fun inAnEditEachChangeAloneAsksBeforeLeaving() {
        val changes: List<Pair<String, (HabitFormViewModel) -> Unit>> = listOf(
            "name" to { vm -> vm.updateName("Wellness") },
            "goal" to { vm -> vm.updateGoal("20 min") },
            "color" to { vm -> vm.onColorClick(HabitColor.PURPLE) },
            "days" to { vm -> vm.onDayClick(DayOfWeek.SATURDAY) },
            "time" to { vm -> vm.onTimePickerConfirm(LocalTime.of(7, 30)) },
            "trigger" to { vm -> vm.onAnswerClick(HabitQuestion.TRIGGER, "Have coffee") },
            "preparation" to { vm -> vm.onAnswerClick(HabitQuestion.PREPARATION, "Shoes by the door") },
            "task added" to { vm -> vm.addTask("Stretch", LocalTime.of(6, 50)) },
            "task changed" to { vm -> vm.editTask("task-walk", "Walk fast", LocalTime.of(7, 0)) },
            "task deleted" to { vm -> vm.deleteTask("task-read") },
            "typed, not confirmed" to { vm ->
                vm.onWriteOwnClick(HabitQuestion.TRIGGER)
                vm.onOwnTextChange("Feed the cat")
            },
        )
        changes.forEach { (label, change) ->
            val viewModel = editViewModel(FakeHabitsRepository(listOf(savedHabit)))
            change(viewModel)
            viewModel.onBackClick()
            assertTrue("Asks for: $label", viewModel.isDiscardVisible.value)
            assertEquals("Leaves for: $label", emptyList<HabitFormViewModel.HabitFormEvent>(), recordedEvents(viewModel))
        }
    }

    // C-9 in an edit: with no change, leaving is at once. "Keep editing" keeps everything, and "Discard" changes nothing
    @Test
    fun inAnEditWithNoChangeLeavesAtOnceAndDiscardChangesNothing() {
        val repository = FakeHabitsRepository(listOf(savedHabit))
        val unchanged = editViewModel(repository)
        unchanged.onBackClick()
        assertEquals(listOf(HabitFormViewModel.HabitFormEvent.NavigateBack), recordedEvents(unchanged))

        val discarded = editViewModel(repository)
        discarded.updateName("Wellness")
        discarded.onBackClick()
        discarded.onKeepEditingClick()
        assertFalse(discarded.isDiscardVisible.value)
        assertEquals(emptyList<HabitFormViewModel.HabitFormEvent>(), recordedEvents(discarded))

        discarded.onBackClick()
        discarded.onDiscardConfirm()
        assertEquals(listOf(HabitFormViewModel.HabitFormEvent.NavigateBack), recordedEvents(discarded))
        assertTrue(repository.saved.isEmpty())
        assertEquals(savedHabit, repository.rows.single())
    }

    // C-10 in an edit: a new view model with the same saved state keeps what was typed, although the repository
    // still returns the old habit, and leaving still asks
    @Test
    fun aNewViewModelOfAnEditKeepsWhatWasTyped() {
        val repository = FakeHabitsRepository(listOf(savedHabit))
        val savedState = SavedStateHandle(mapOf(ROUTE_HABIT_ID to "habit-1"))
        val first = viewModel(repository, savedState, FakeHabitSuggestions())
        awaitReady(first)
        first.updateName("Wellness")
        first.addTask("Stretch", LocalTime.of(6, 50))
        first.onWriteOwnClick(HabitQuestion.TRIGGER)
        first.onOwnTextChange("Feed the cat")

        val second = viewModel(repository, savedState, FakeHabitSuggestions())
        awaitReady(second)

        assertEquals("Wellness", second.draft.value.name)
        assertEquals(3, second.draft.value.tasks.size)
        assertEquals("Feed the cat", second.draft.value.ownField?.text)
        second.onBackClick()
        assertTrue(second.isDiscardVisible.value)
    }

    // C-10 in a new habit: the same, with the draft of the first view model
    @Test
    fun aNewViewModelOfANewHabitKeepsTheDraft() {
        val savedState = SavedStateHandle()
        val first = viewModel(savedState = savedState)
        first.updateName("Walk")
        val second = viewModel(savedState = savedState)

        assertEquals("Walk", second.draft.value.name)
        assertEquals(first.draft.value.habitId, second.draft.value.habitId)
        assertFalse(second.draft.value.isEdit)
    }

    // A saved name longer than the limit is kept whole. "Continue" works until it is edited, then waits until it fits
    @Test
    fun aSavedLongNameContinuesUntilItIsEdited() {
        val longName = "Walk the dog around the lake before going to work"
        val repository = FakeHabitsRepository(listOf(savedHabit.copy(name = longName)))
        val viewModel = editViewModel(repository)

        assertEquals(longName, viewModel.draft.value.name)
        assertFalse(viewModel.draft.value.isNameTooLong())
        assertTrue(awaitValue(viewModel.isContinueEnabled) { it })

        viewModel.updateName("X" + longName.drop(1))
        assertTrue(viewModel.draft.value.isNameTooLong())
        assertFalse(awaitValue(viewModel.isContinueEnabled) { !it })

        viewModel.updateName("Walk")
        assertTrue(awaitValue(viewModel.isContinueEnabled) { it })
    }

    // The same idea for a saved goal and a saved answer, longer than 60: kept whole, and saved whole
    @Test
    fun aSavedLongGoalAndAnswerAreKeptWhole() {
        val longGoal = "G".repeat(61)
        val longTrigger = "T".repeat(61)
        val repository = FakeHabitsRepository(listOf(savedHabit.copy(dailyGoal = longGoal, trigger = longTrigger)))
        val viewModel = editViewModel(repository)

        assertEquals(longGoal, viewModel.draft.value.goal)
        assertEquals(longTrigger, viewModel.draft.value.trigger.written)
        viewModel.onSaveClick()

        val habit = awaitSaved(repository)
        assertEquals(longGoal, habit.dailyGoal)
        assertEquals(longTrigger, habit.trigger)
    }

    // A saved answer that is not among the suggestions is the person's own: it is selected, and stays after a clear.
    // A suggestion is only selected, and is not written
    @Test
    fun aSavedAnswerNotAmongTheSuggestionsStaysAnOptionAfterBeingCleared() {
        val repository = FakeHabitsRepository(listOf(savedHabit.copy(trigger = "Feed the cat")))
        val viewModel = editViewModel(repository)

        assertEquals(HabitAnswer(selected = "Feed the cat", written = "Feed the cat"), viewModel.draft.value.trigger)
        viewModel.onAnswerClick(HabitQuestion.TRIGGER, "Feed the cat")

        assertEquals(HabitAnswer(selected = null, written = "Feed the cat"), viewModel.draft.value.trigger)
    }

    @Test
    fun aSavedSuggestionIsSelectedOnly() {
        val viewModel = editViewModel(FakeHabitsRepository(listOf(savedHabit)))

        assertEquals(HabitAnswer(selected = "Wake up"), viewModel.draft.value.trigger)
    }

    // The save is in one row: a failed save keeps the form and its draft, and "Try again" saves it
    @Test
    fun aFailedSaveOfAnEditKeepsTheDraftAndTryAgainSaves() {
        val repository = FakeHabitsRepository(listOf(savedHabit))
        val viewModel = editViewModel(repository)
        viewModel.updateName("Wellness")
        val before = viewModel.draft.value
        repository.failWrites = true

        viewModel.onSaveClick()

        assertTrue(awaitValue(viewModel.isSaveFailed) { it })
        assertEquals(before, viewModel.draft.value)
        assertTrue(recordedEvents(viewModel).isEmpty())

        repository.failWrites = false
        viewModel.onSaveClick()

        assertEquals("Wellness", awaitSaved(repository).name)
        assertEquals(listOf(HabitFormViewModel.HabitFormEvent.NavigateBack), recordedEvents(viewModel))
    }

    // C-11 in an edit: two quick taps save once, and the form leaves once
    @Test
    fun twoQuickTapsOnSaveOfAnEditSaveOnce() {
        val repository = FakeHabitsRepository(listOf(savedHabit))
        val viewModel = editViewModel(repository)
        viewModel.updateName("Wellness")

        viewModel.onSaveClick()
        viewModel.onSaveClick()

        awaitSaved(repository)
        awaitEvent(viewModel)
        assertEquals(1, repository.saved.size)
        assertEquals(listOf(HabitFormViewModel.HabitFormEvent.NavigateBack), recordedEvents(viewModel))
    }

    // A habit that cannot be read, or no longer exists: its dialog only leaves the form, and nothing can be saved
    @Test
    fun aHabitThatCannotBeLoadedOnlyLeavesTheForm() {
        val repository = FakeHabitsRepository()
        val viewModel = editViewModel(repository, expectReady = false)

        awaitValue(viewModel.uiState) { it == HabitFormUIState.LoadFailed }
        viewModel.onSaveClick()
        assertTrue(repository.saved.isEmpty())
        assertTrue(recordedEvents(viewModel).isEmpty())

        viewModel.onLoadFailedConfirm()
        assertEquals(listOf(HabitFormViewModel.HabitFormEvent.NavigateBack), recordedEvents(viewModel))
    }

    @Test
    fun aHabitThatCannotBeReadIsNotLoaded() {
        val repository = FakeHabitsRepository(listOf(savedHabit)).apply { failReads = true }
        val viewModel = editViewModel(repository, expectReady = false)

        awaitValue(viewModel.uiState) { it == HabitFormUIState.LoadFailed }
        assertTrue(repository.saved.isEmpty())
    }

    // While the saved habit loads, the form is loading and nothing can be saved, so no empty form is saved
    @Test
    fun whileTheHabitLoadsNothingCanBeSaved() {
        val repository = FakeHabitsRepository(listOf(savedHabit)).apply { hangReads = true }
        val viewModel = editViewModel(repository, expectReady = false)

        assertEquals(HabitFormUIState.Loading, viewModel.uiState.value)
        viewModel.onSaveClick()
        assertTrue(repository.saved.isEmpty())
    }
    //endregion

    //region --- Helpers ---
    // A new habit with a name and a time, on the second step
    private fun onTheSecondStep(repository: FakeHabitsRepository = FakeHabitsRepository()): HabitFormViewModel {
        val viewModel = viewModel(repository)
        viewModel.updateName("Walk")
        viewModel.onTimePickerConfirm(LocalTime.of(7, 0))
        viewModel.onContinueClick()
        return viewModel
    }

    private fun typeOwn(
        viewModel: HabitFormViewModel,
        question: HabitQuestion,
        text: String,
    ) {
        viewModel.onWriteOwnClick(question)
        viewModel.onOwnTextChange(text)
    }

    private fun editViewModel(
        repository: FakeHabitsRepository,
        expectReady: Boolean = true,
    ): HabitFormViewModel {
        val viewModel = viewModel(repository, SavedStateHandle(mapOf(ROUTE_HABIT_ID to "habit-1")), FakeHabitSuggestions())
        if (expectReady) awaitReady(viewModel)
        return viewModel
    }

    private fun awaitEvent(viewModel: HabitFormViewModel) {
        val deadline = System.currentTimeMillis() + 5_000
        while (recordedEvents(viewModel).isEmpty() && System.currentTimeMillis() < deadline) Thread.sleep(5)
    }

    private fun awaitReady(viewModel: HabitFormViewModel) {
        awaitValue(viewModel.uiState) { it == HabitFormUIState.Ready }
    }

    private fun viewModel(
        repository: FakeHabitsRepository = FakeHabitsRepository(),
        savedState: SavedStateHandle = SavedStateHandle(),
        suggestions: HabitSuggestions = FakeHabitSuggestions(),
    ): HabitFormViewModel {
        val viewModel = HabitFormViewModel(
            savedStateHandle = savedState,
            habitsRepository = repository,
            suggestions = suggestions,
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

    // The rows of the repository: the seeded habits, and every save. A save replaces the row with the same ID
    private class FakeHabitsRepository(seed: List<Habit> = emptyList()) : HabitsRepository {
        val saved: MutableList<Habit> = Collections.synchronizedList(mutableListOf())
        val rows: MutableList<Habit> = Collections.synchronizedList(seed.toMutableList())

        @Volatile
        var failWrites = false

        @Volatile
        var failReads = false

        @Volatile
        var hangReads = false

        @Volatile
        private var writeGate: CompletableDeferred<Unit>? = null

        // The next saves wait until the gate is completed
        fun holdWrites(): CompletableDeferred<Unit> = CompletableDeferred<Unit>().also { writeGate = it }

        override suspend fun saveHabit(habit: Habit) {
            writeGate?.await()
            if (failWrites) throw IllegalStateException("write failed")
            saved += habit
            rows.removeAll { it.id == habit.id }
            rows += habit
        }

        override suspend fun deleteHabit(habitId: String) = Unit

        override fun getAllHabits(): Flow<List<Habit>> = flowOf(rows.toList())

        override fun getHabitById(habitId: String): Flow<Habit?> =
            flow {
                if (failReads) throw IllegalStateException("read failed")
                if (hangReads) awaitCancellation()
                emit(rows.lastOrNull { it.id == habitId })
            }
    }

    // The options of the suggestions: the triggers are the same for every name, the others are left empty
    private class FakeHabitSuggestions(
        private val options: Map<HabitQuestion, List<String>> = mapOf(
            HabitQuestion.TRIGGER to listOf("Brush my teeth", "Have coffee", "Wake up"),
        ),
    ) : HabitSuggestions {
        override fun optionsOf(
            question: HabitQuestion,
            name: String,
        ): List<String> = options[question].orEmpty()
    }

    private companion object {
        val fixedClock: Clock = Clock.fixed(Instant.parse("2026-12-29T10:00:00Z"), ZoneOffset.UTC)
        val fixedNow: ZonedDateTime = ZonedDateTime.now(fixedClock)
        const val ROUTE_HABIT_ID = "habitId"
        val WEEKDAYS: List<DayOfWeek> = listOf(
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY,
        )
        val createdAt: ZonedDateTime = ZonedDateTime.of(2026, 12, 1, 8, 0, 0, 0, ZoneOffset.UTC)
        val editedAt: ZonedDateTime = ZonedDateTime.of(2026, 12, 2, 9, 0, 0, 0, ZoneOffset.UTC)

        // A saved habit that is not on the starting values: green, every day, with a trigger and two tasks
        val walkTask = HabitTask(
            id = "task-walk",
            habitId = "habit-1",
            name = "Walk",
            time = LocalTime.of(7, 0),
            createdAt = createdAt,
            updatedAt = createdAt,
        )
        val readTask = HabitTask(
            id = "task-read",
            habitId = "habit-1",
            name = "Read",
            time = LocalTime.of(8, 0),
            createdAt = createdAt.plusHours(1),
            updatedAt = editedAt,
        )
        val savedHabit = Habit(
            id = "habit-1",
            name = "Health",
            createdAt = createdAt,
            updatedAt = editedAt,
            color = HabitColor.GREEN,
            daysOfWeek = DayOfWeek.entries.toList(),
            time = LocalTime.of(7, 0),
            dailyGoal = "20 min in the park",
            preparationStep = null,
            trigger = "Wake up",
            twoMinuteVersion = null,
            goals = emptyList(),
            tasks = listOf(walkTask, readTask),
        )
    }
    //endregion
}
