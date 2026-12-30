package com.example.habittracker.ui.screens.habits.list

import com.example.data.model.Habit
import com.example.data.repositories.HabitsRepository
import com.example.habittracker.ui.screens.habits.list.HabitsListViewModel.HabitsListEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

// The events of the list: each tap is one event, even when it repeats the one before.
@OptIn(ExperimentalCoroutinesApi::class)
class HabitsListViewModelTest {
    private val mainDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(mainDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun twoTapsOnTheSameHabitGiveTwoEvents() =
        runTest(mainDispatcher) {
            val viewModel = HabitsListViewModel(FakeHabitsRepository())
            val received = mutableListOf<HabitsListEvent>()
            val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.uiEvent.flow.take(2).toList(received)
            }

            viewModel.onHabitClick("1")
            viewModel.onHabitClick("1")
            advanceUntilIdle()

            assertEquals(
                listOf(HabitsListEvent.NavigateToHabitDetails("1"), HabitsListEvent.NavigateToHabitDetails("1")),
                received,
            )
            collector.cancel()
        }

    @Test
    fun twoTapsOnTheAddButtonGiveTwoEvents() =
        runTest(mainDispatcher) {
            val viewModel = HabitsListViewModel(FakeHabitsRepository())
            val received = mutableListOf<HabitsListEvent>()
            val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.uiEvent.flow.take(2).toList(received)
            }

            viewModel.onAddHabitClick()
            viewModel.onAddHabitClick()
            advanceUntilIdle()

            assertEquals(listOf(HabitsListEvent.NavigateToAddHabit, HabitsListEvent.NavigateToAddHabit), received)
            collector.cancel()
        }
}

private class FakeHabitsRepository : HabitsRepository {
    override suspend fun saveHabit(habit: Habit) {}

    override suspend fun deleteHabit(habitId: String) {}

    override fun getAllHabits(): Flow<List<Habit>> = flowOf(emptyList())

    override fun getHabitById(habitId: String): Flow<Habit?> = flowOf(null)
}
