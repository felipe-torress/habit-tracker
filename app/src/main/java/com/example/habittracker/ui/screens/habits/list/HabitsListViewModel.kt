package com.example.habittracker.ui.screens.habits.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Habit
import com.example.data.repositories.HabitsRepository
import com.example.habittracker.ui.screens.habits.add.task.TaskEntryFlow
import com.example.habittracker.ui.screens.habits.model.toHabitUIData
import com.example.habittracker.ui.utils.compose.UiEvents
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HabitsListViewModel @Inject constructor(private val habitsRepository: HabitsRepository) : ViewModel() {
    //region --- Event ---
    // A queue: every event is received once, even when it is equal to the one before
    val uiEvent: UiEvents<HabitsListEvent> = UiEvents()

    sealed class HabitsListEvent {
        data object NavigateToAddHabit : HabitsListEvent()

        data class NavigateToHabitDetails(val habitId: String) : HabitsListEvent()

        data class NavigateToTaskEntry(val taskEntryFlow: TaskEntryFlow.SavedTask) : HabitsListEvent()
    }
    //endregion

    private val refreshTrigger = MutableSharedFlow<Unit>(replay = 1)

    init {
        refresh()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HabitsListUIState> = refreshTrigger.flatMapLatest {
        habitsRepository.getAllHabits().map { habits ->
            return@map if (habits.isEmpty()) {
                HabitsListUIState.NoHabits
            } else {
                HabitsListUIState.Success(habits = habits.map(Habit::toHabitUIData))
            }
        }.onStart { emit(HabitsListUIState.Loading) }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = HabitsListUIState.Loading,
        )

    fun refresh() {
        viewModelScope.launch {
            refreshTrigger.emit(Unit)
        }
    }

    fun onAddHabitClick() {
        uiEvent.send(HabitsListEvent.NavigateToAddHabit)
    }

    fun onHabitClick(habitId: String) {
        uiEvent.send(HabitsListEvent.NavigateToHabitDetails(habitId))
    }

    fun onAddTaskClick(habitId: String) {
        uiEvent.send(HabitsListEvent.NavigateToTaskEntry(TaskEntryFlow.SavedTask.Add(habitId)))
    }
}
