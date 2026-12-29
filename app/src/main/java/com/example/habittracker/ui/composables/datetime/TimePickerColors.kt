package com.example.habittracker.ui.composables.datetime

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimePickerColors
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.runtime.Composable
import com.example.habittracker.ui.theme.HabitTrackerTokens

/** The colors of the clock and of the typed time: almost black in light, and almost white in dark. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun timePickerColors(): TimePickerColors =
    TimePickerDefaults.colors(
        containerColor = HabitTrackerTokens.surfaceContainerLow,
        clockDialColor = HabitTrackerTokens.surfaceContainerHigh,
        selectorColor = HabitTrackerTokens.action,
        clockDialSelectedContentColor = HabitTrackerTokens.onAction,
        clockDialUnselectedContentColor = HabitTrackerTokens.onSurface,
        timeSelectorSelectedContainerColor = HabitTrackerTokens.action,
        timeSelectorSelectedContentColor = HabitTrackerTokens.onAction,
        timeSelectorUnselectedContainerColor = HabitTrackerTokens.surfaceContainerHigh,
        timeSelectorUnselectedContentColor = HabitTrackerTokens.onSurface,
    )
