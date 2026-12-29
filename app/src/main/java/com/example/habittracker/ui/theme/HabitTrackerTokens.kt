package com.example.habittracker.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Colors of a habit, by role. Mirrors the `Habit/` variables in Figma.
 *
 * @property accent Progress bars, checked boxes and completed days.
 * @property onAccent Icons on top of [accent].
 * @property container Card header, progress track and chips.
 * @property containerStrong Start of the habit details header gradient.
 * @property surface Card background.
 * @property onContainer Text and icons on top of [container] and [surface].
 */
@Immutable
data class HabitColorTokens(
    val accent: Color,
    val onAccent: Color,
    val container: Color,
    val containerStrong: Color,
    val surface: Color,
    val onContainer: Color,
)

/**
 * Semantic colors of the app. Mirrors the `M3 scheme` variables in Figma, and is the source of the
 * Material color scheme in [HabitTrackerTheme].
 */
object HabitTrackerTokens {
    // Habit
    val habitGreen = HabitColorTokens(
        accent = HabitTrackerColors.vividGreen500,
        onAccent = HabitTrackerColors.white,
        container = HabitTrackerColors.vividGreen100,
        containerStrong = HabitTrackerColors.vividGreen200,
        surface = HabitTrackerColors.vividGreen50,
        onContainer = HabitTrackerColors.vividGreen800,
    )

    val habitBlue = HabitColorTokens(
        accent = HabitTrackerColors.vividBlue500,
        onAccent = HabitTrackerColors.white,
        container = HabitTrackerColors.vividBlue100,
        containerStrong = HabitTrackerColors.vividBlue200,
        surface = HabitTrackerColors.vividBlue50,
        onContainer = HabitTrackerColors.vividBlue800,
    )

    val habitPurple = HabitColorTokens(
        accent = HabitTrackerColors.vividPurple500,
        onAccent = HabitTrackerColors.white,
        container = HabitTrackerColors.vividPurple100,
        containerStrong = HabitTrackerColors.vividPurple200,
        surface = HabitTrackerColors.vividPurple50,
        onContainer = HabitTrackerColors.vividPurple800,
    )

    // Action: main buttons and the selected tab
    val action = HabitTrackerColors.darkGrey500
    val onAction = HabitTrackerColors.white

    // Primary
    val primary = HabitTrackerColors.vividGreen500
    val onPrimary = HabitTrackerColors.white
    val primaryContainer = HabitTrackerColors.vividGreen100
    val primarySurface = HabitTrackerColors.vividGreen50
    val onPrimaryContainer = HabitTrackerColors.vividGreen800

    // Surface
    val surface = HabitTrackerColors.backgroundColor
    val surfaceContainerLowest = HabitTrackerColors.white
    val surfaceContainerLow = HabitTrackerColors.neutral50
    val surfaceContainer = HabitTrackerColors.neutral100
    val surfaceContainerHigh = HabitTrackerColors.neutral200
    val surfaceContainerHighest = HabitTrackerColors.neutral300
    val onSurface = HabitTrackerColors.textColor
    val onSurfaceVariant = HabitTrackerColors.neutral800
    val outline = HabitTrackerColors.neutral600
    val outlineVariant = HabitTrackerColors.neutral400

    // Disabled
    val disabledContainer = HabitTrackerColors.darkGrey50
    val onDisabledContainer = HabitTrackerColors.darkGrey300

    // Error
    val error = HabitTrackerColors.red500
    val errorContainer = HabitTrackerColors.red50
}
