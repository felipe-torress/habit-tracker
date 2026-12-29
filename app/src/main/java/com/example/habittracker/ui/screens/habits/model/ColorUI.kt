package com.example.habittracker.ui.screens.habits.model

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.example.data.model.HabitColor
import com.example.habittracker.ui.theme.HabitColorTokens
import com.example.habittracker.ui.theme.HabitTrackerTokens

enum class ColorUI {
    GREEN,
    BLUE,
    PURPLE,
}

val ColorUI.tokens: HabitColorTokens
    @Composable @ReadOnlyComposable get() =
        when (this) {
            ColorUI.GREEN -> HabitTrackerTokens.habitGreen
            ColorUI.BLUE -> HabitTrackerTokens.habitBlue
            ColorUI.PURPLE -> HabitTrackerTokens.habitPurple
        }

fun ColorUI.toHabitColor() =
    when (this) {
        ColorUI.GREEN -> HabitColor.GREEN
        ColorUI.BLUE -> HabitColor.BLUE
        ColorUI.PURPLE -> HabitColor.PURPLE
    }

fun HabitColor.toColorUI() =
    when (this) {
        HabitColor.GREEN -> ColorUI.GREEN
        HabitColor.BLUE -> ColorUI.BLUE
        HabitColor.PURPLE -> ColorUI.PURPLE
    }
