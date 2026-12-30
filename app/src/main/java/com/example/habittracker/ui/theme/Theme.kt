package com.example.habittracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * Follows the theme of the phone. [darkTheme] is only changed by tests.
 */
@Composable
fun HabitTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) darkHabitTrackerPalette else lightHabitTrackerPalette
    CompositionLocalProvider(LocalHabitTrackerPalette provides palette) {
        MaterialTheme(
            colorScheme = palette.toColorScheme(isDark = darkTheme),
            typography = habitTrackerMaterialTypography,
            content = content,
        )
    }
}
