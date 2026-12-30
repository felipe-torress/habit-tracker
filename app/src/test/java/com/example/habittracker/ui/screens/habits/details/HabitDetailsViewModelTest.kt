package com.example.habittracker.ui.screens.habits.details

import androidx.lifecycle.viewModelScope
import com.example.data.model.Habit
import com.example.data.model.HabitColor
import com.example.data.repositories.HabitsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import timber.log.Timber
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.ZonedDateTime

// C-15: canceling deletes nothing, and confirming deletes only the habit that is open.
// The rule "Could not save or delete": a failed deletion shows the dialog, and its OK only closes it.
// A second tap does not delete or go back again. Nothing typed goes to a log.
@OptIn(ExperimentalCoroutinesApi::class)
class HabitDetailsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val logs = mutableListOf<String>()
    private val viewModels = mutableListOf<HabitDetailsViewModel>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        Timber.plant(RecordingTree(logs))
    }

    @After
    fun tearDown() {
        Timber.uprootAll()
        Dispatchers.resetMain()
    }

    @Test
    fun cancelingTheDeletionDeletesNothing() =
        viewModelTest {
            val repository = FakeHabitsRepository(walk(), read())
            val viewModel = openHabit(repository, "walk")

            viewModel.onDeleteClick()
            viewModel.dialogCallbacks.value.onNegativeAction()
            advanceUntilIdle()

            assertEquals(emptyList<String>(), repository.deletedIds)
            assertEquals(listOf("walk", "read"), repository.remainingIds())
            assertFalse(viewModel.isDialogVisible.value)
        }

    @Test
    fun confirmingDeletesOnlyTheHabitOpenAndGoesBack() =
        viewModelTest {
            val repository = FakeHabitsRepository(walk(), read())
            val viewModel = openHabit(repository, "walk")

            viewModel.onDeleteClick()
            viewModel.dialogCallbacks.value.onPositiveAction()
            advanceUntilIdle()

            assertEquals(listOf("walk"), repository.deletedIds)
            assertEquals(listOf("read"), repository.remainingIds())
            assertEquals(HabitDetailsViewModel.HabitDetailsEvent.NavigateBack, viewModel.uiEvents.flow.first())
        }

    @Test
    fun aDoubleTapOnDeleteDeletesOnceAndGoesBackOnce() =
        viewModelTest {
            val repository = FakeHabitsRepository(walk(), read())
            val viewModel = openHabit(repository, "walk")

            viewModel.onDeleteClick()
            viewModel.dialogCallbacks.value.onPositiveAction()
            viewModel.dialogCallbacks.value.onPositiveAction()
            advanceUntilIdle()

            assertEquals(listOf("walk"), repository.deletedIds)
            assertEquals(HabitDetailsViewModel.HabitDetailsEvent.NavigateBack, viewModel.uiEvents.flow.first())
            assertNull(withTimeoutOrNull(1_000) { viewModel.uiEvents.flow.first() })
        }

    @Test
    fun aDoubleTapOnTheCloseIconGoesBackOnce() =
        viewModelTest {
            val viewModel = openHabit(FakeHabitsRepository(walk()), "walk")

            viewModel.onCloseClick()
            viewModel.onCloseClick()
            advanceUntilIdle()

            assertEquals(HabitDetailsViewModel.HabitDetailsEvent.NavigateBack, viewModel.uiEvents.flow.first())
            assertNull(withTimeoutOrNull(1_000) { viewModel.uiEvents.flow.first() })
        }

    @Test
    fun aFailedDeletionShowsTheDialogAndItsOkOnlyCloses() =
        viewModelTest {
            val repository = FakeHabitsRepository(walk(), read(), failDelete = true)
            val viewModel = openHabit(repository, "walk")

            viewModel.onDeleteClick()
            viewModel.dialogCallbacks.value.onPositiveAction()
            advanceUntilIdle()

            assertEquals(HabitDetailsDialogType.BasicDialog.DeleteHabitFailed, viewModel.dialogType.value)
            assertTrue(viewModel.isDialogVisible.value)
            assertEquals(listOf("walk", "read"), repository.remainingIds())

            viewModel.dialogCallbacks.value.onPositiveAction()
            advanceUntilIdle()

            assertFalse(viewModel.isDialogVisible.value)
            assertEquals(listOf("walk", "read"), repository.remainingIds())
            assertNull(withTimeoutOrNull(1_000) { viewModel.uiEvents.flow.first() })
        }

    @Test
    fun loadingAndDeletingWriteNoNameGoalOrAnswer() =
        viewModelTest {
            val repository = FakeHabitsRepository(walk(), read())
            val viewModel = openHabit(repository, "walk")

            viewModel.onDeleteClick()
            viewModel.dialogCallbacks.value.onPositiveAction()
            advanceUntilIdle()

            assertNoTypedText()
        }

    @Test
    fun aFailedDeletionWritesNoNameGoalOrAnswer() =
        viewModelTest {
            val repository = FakeHabitsRepository(walk(), read(), failDelete = true)
            val viewModel = openHabit(repository, "walk")

            viewModel.onDeleteClick()
            viewModel.dialogCallbacks.value.onPositiveAction()
            advanceUntilIdle()

            assertNoTypedText()
        }

    private fun assertNoTypedText() {
        val typed = listOf("Walk", "Read", "20 min in the park", "Shoes by the door", "Dinner")
        typed.forEach { text ->
            assertTrue("A log has \"$text\": $logs", logs.none { it.contains(text) })
        }
    }

    // Runs a test. At the end, the work of every view model it opened is cancelled and waited for, inside the
    // test, so no coroutine of the view model is still running when the main dispatcher is reset.
    private fun viewModelTest(block: suspend TestScope.() -> Unit) =
        runTest(dispatcher) {
            try {
                block()
            } finally {
                viewModels.forEach { it.viewModelScope.cancel() }
                viewModels.forEach { it.viewModelScope.coroutineContext.job.join() }
            }
        }

    // Opens the habit as the screen does, and waits until its data is there
    private suspend fun TestScope.openHabit(
        repository: FakeHabitsRepository,
        habitId: String,
    ): HabitDetailsViewModel {
        val viewModel = HabitDetailsViewModel(repository)
        viewModels += viewModel
        backgroundScope.launch { viewModel.habitUIState.collect {} }
        viewModel.refreshHabit(habitId)
        viewModel.habitUIState.first { it is HabitDetailsUIState.Success }
        return viewModel
    }

    private fun walk() = habit(id = "walk", name = "Walk")

    private fun read() = habit(id = "read", name = "Read")

    private fun habit(
        id: String,
        name: String,
    ) = Habit(
        id = id,
        name = name,
        createdAt = ZonedDateTime.of(2026, 12, 29, 7, 0, 0, 0, ZoneOffset.UTC),
        updatedAt = ZonedDateTime.of(2026, 12, 29, 7, 0, 0, 0, ZoneOffset.UTC),
        color = HabitColor.GREEN,
        daysOfWeek = listOf(DayOfWeek.MONDAY),
        time = LocalTime.of(7, 0),
        dailyGoal = if (id == "walk") "20 min in the park" else null,
        preparationStep = if (id == "walk") "Shoes by the door" else null,
        trigger = if (id == "walk") "Dinner" else null,
        twoMinuteVersion = null,
        goals = emptyList(),
        tasks = emptyList(),
    )
}

private class RecordingTree(private val messages: MutableList<String>) : Timber.Tree() {
    override fun log(
        priority: Int,
        tag: String?,
        message: String,
        t: Throwable?,
    ) {
        messages += message
    }
}

private class FakeHabitsRepository(
    vararg initial: Habit,
    private val failDelete: Boolean = false,
) : HabitsRepository {
    private val habits = MutableStateFlow(initial.toList())
    val deletedIds = mutableListOf<String>()

    fun remainingIds(): List<String> = habits.value.map { it.id }

    override suspend fun saveHabit(habit: Habit) {}

    override suspend fun deleteHabit(habitId: String) {
        if (failDelete) throw IllegalStateException("The database is closed")
        deletedIds += habitId
        habits.update { list -> list.filterNot { it.id == habitId } }
    }

    override fun getAllHabits(): Flow<List<Habit>> = habits

    override fun getHabitById(habitId: String): Flow<Habit?> = habits.map { list -> list.firstOrNull { it.id == habitId } }
}
