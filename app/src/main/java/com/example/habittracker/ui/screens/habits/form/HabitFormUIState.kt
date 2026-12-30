package com.example.habittracker.ui.screens.habits.form

/** Whether the form can show its draft. A saved habit is loaded first, and nothing is saved until it is. */
sealed interface HabitFormUIState {
    data object Loading : HabitFormUIState

    // The habit could not be read, or it no longer exists
    data object LoadFailed : HabitFormUIState

    data object Ready : HabitFormUIState
}
