package com.example.habittracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

val colorScheme = lightColorScheme(
    primary = HabitTrackerTokens.primary,
    onPrimary = HabitTrackerTokens.onPrimary,
    primaryContainer = HabitTrackerTokens.primaryContainer,
    onPrimaryContainer = HabitTrackerTokens.onPrimaryContainer,
    secondary = HabitTrackerTokens.habitBlue.accent,
    onSecondary = HabitTrackerTokens.habitBlue.onAccent,
    secondaryContainer = HabitTrackerTokens.habitBlue.container,
    onSecondaryContainer = HabitTrackerTokens.habitBlue.onContainer,
    tertiary = HabitTrackerTokens.habitPurple.accent,
    onTertiary = HabitTrackerTokens.habitPurple.onAccent,
    tertiaryContainer = HabitTrackerTokens.habitPurple.container,
    onTertiaryContainer = HabitTrackerTokens.habitPurple.onContainer,
    background = HabitTrackerTokens.surface,
    onBackground = HabitTrackerTokens.onSurface,
    surface = HabitTrackerTokens.surface,
    onSurface = HabitTrackerTokens.onSurface,
    onSurfaceVariant = HabitTrackerTokens.onSurfaceVariant,
    surfaceContainerLowest = HabitTrackerTokens.surfaceContainerLowest,
    surfaceContainerLow = HabitTrackerTokens.surfaceContainerLow,
    surfaceContainer = HabitTrackerTokens.surfaceContainer,
    surfaceContainerHigh = HabitTrackerTokens.surfaceContainerHigh,
    surfaceContainerHighest = HabitTrackerTokens.surfaceContainerHighest,
    outline = HabitTrackerTokens.outline,
    outlineVariant = HabitTrackerTokens.outlineVariant,
    error = HabitTrackerTokens.error,
    errorContainer = HabitTrackerTokens.errorContainer,
)

@Composable
fun HabitTrackerTheme(content: @Composable () -> Unit) =
    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
