package com.example.habittracker.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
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
 * All the semantic colors of one theme. [lightHabitTrackerPalette] and [darkHabitTrackerPalette]
 * are the only places that read the raw palette, in [HabitTrackerColors] and in this file.
 */
@Immutable
data class HabitTrackerPalette(
    val habitGreen: HabitColorTokens,
    val habitBlue: HabitColorTokens,
    val habitPurple: HabitColorTokens,
    val action: Color,
    val onAction: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val primarySurface: Color,
    val surface: Color,
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    val disabledContainer: Color,
    val onDisabledContainer: Color,
    val error: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val fixedError: Color,
    val scrim: Color,
)

val lightHabitTrackerPalette = HabitTrackerPalette(
    habitGreen = HabitColorTokens(
        accent = HabitTrackerColors.vividGreen500,
        onAccent = HabitTrackerColors.white,
        container = HabitTrackerColors.vividGreen100,
        containerStrong = HabitTrackerColors.vividGreen200,
        surface = HabitTrackerColors.vividGreen50,
        onContainer = HabitTrackerColors.vividGreen800,
    ),
    habitBlue = HabitColorTokens(
        accent = HabitTrackerColors.vividBlue500,
        onAccent = HabitTrackerColors.white,
        container = HabitTrackerColors.vividBlue100,
        containerStrong = HabitTrackerColors.vividBlue200,
        surface = HabitTrackerColors.vividBlue50,
        onContainer = HabitTrackerColors.vividBlue800,
    ),
    habitPurple = HabitColorTokens(
        accent = HabitTrackerColors.vividPurple500,
        onAccent = HabitTrackerColors.white,
        container = HabitTrackerColors.vividPurple100,
        containerStrong = HabitTrackerColors.vividPurple200,
        surface = HabitTrackerColors.vividPurple50,
        onContainer = HabitTrackerColors.vividPurple800,
    ),
    action = HabitTrackerColors.darkGrey500,
    onAction = HabitTrackerColors.white,
    primary = HabitTrackerColors.vividGreen500,
    onPrimary = HabitTrackerColors.white,
    primaryContainer = HabitTrackerColors.vividGreen100,
    onPrimaryContainer = HabitTrackerColors.vividGreen800,
    primarySurface = HabitTrackerColors.vividGreen50,
    surface = HabitTrackerColors.backgroundColor,
    surfaceContainerLowest = HabitTrackerColors.white,
    surfaceContainerLow = HabitTrackerColors.neutral50,
    surfaceContainer = HabitTrackerColors.neutral100,
    surfaceContainerHigh = HabitTrackerColors.neutral200,
    surfaceContainerHighest = HabitTrackerColors.neutral300,
    onSurface = HabitTrackerColors.textColor,
    onSurfaceVariant = HabitTrackerColors.neutral800,
    outline = HabitTrackerColors.neutral600,
    outlineVariant = HabitTrackerColors.neutral400,
    disabledContainer = HabitTrackerColors.darkGrey50,
    onDisabledContainer = HabitTrackerColors.darkGrey300,
    error = HabitTrackerColors.red600,
    errorContainer = HabitTrackerColors.red50,
    onErrorContainer = HabitTrackerColors.red800,
    fixedError = HabitTrackerColors.red600,
    scrim = HabitTrackerColors.black,
)

val darkHabitTrackerPalette = HabitTrackerPalette(
    habitGreen = HabitColorTokens(
        accent = Color(0xFF00A58D),
        onAccent = Color(0xFFFFFFFF),
        container = Color(0xFF00574B),
        // Not in Figma for dark: same as container until the details screen is rebuilt (T-9)
        containerStrong = Color(0xFF00574B),
        surface = Color(0xFF0B2A25),
        onContainer = Color(0xFF8FE8D5),
    ),
    habitBlue = HabitColorTokens(
        accent = Color(0xFF3D9EFF),
        onAccent = Color(0xFFFFFFFF),
        container = Color(0xFF0B4F8A),
        containerStrong = Color(0xFF0B4F8A),
        surface = Color(0xFF0E2438),
        onContainer = Color(0xFFB3DDFF),
    ),
    habitPurple = HabitColorTokens(
        accent = Color(0xFFCF3AD9),
        onAccent = Color(0xFFFFFFFF),
        container = Color(0xFF6A0070),
        containerStrong = Color(0xFF6A0070),
        surface = Color(0xFF2E0F31),
        onContainer = Color(0xFFF4BDF8),
    ),
    action = Color(0xFFF1F3F5),
    onAction = Color(0xFF1E1E1E),
    primary = Color(0xFF00A58D),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF00574B),
    onPrimaryContainer = Color(0xFFA3EEDF),
    // No variable in Figma for dark: the green surface of a habit, as in light
    primarySurface = Color(0xFF0B2A25),
    surface = Color(0xFF111315),
    surfaceContainerLowest = Color(0xFF0C0E10),
    surfaceContainerLow = Color(0xFF1A1D20),
    surfaceContainer = Color(0xFF1E2225),
    surfaceContainerHigh = Color(0xFF282C30),
    surfaceContainerHighest = Color(0xFF33383D),
    onSurface = Color(0xFFE6E8EB),
    onSurfaceVariant = Color(0xFFB4BAC2),
    outline = Color(0xFF8C929A),
    outlineVariant = Color(0xFF42474E),
    disabledContainer = Color(0xFF25292D),
    onDisabledContainer = Color(0xFF8C929A),
    error = Color(0xFFF88A9A),
    errorContainer = Color(0xFF43121A),
    onErrorContainer = Color(0xFFFAB0BB),
    fixedError = HabitTrackerColors.red600,
    scrim = HabitTrackerColors.black,
)

/** The palette of the current theme. Set by [HabitTrackerTheme]. */
val LocalHabitTrackerPalette = staticCompositionLocalOf { lightHabitTrackerPalette }

/**
 * Semantic colors of the app. Each one reads the current theme, so a screen does not change
 * when the theme changes. Mirrors the `M3 scheme` variables in Figma.
 */
object HabitTrackerTokens {
    // Habit
    val habitGreen: HabitColorTokens
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.habitGreen

    val habitBlue: HabitColorTokens
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.habitBlue

    val habitPurple: HabitColorTokens
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.habitPurple

    // Action: main buttons and the selected tab
    val action: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.action
    val onAction: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.onAction

    // Primary
    val primary: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.primary
    val onPrimary: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.onPrimary
    val primaryContainer: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.primaryContainer
    val onPrimaryContainer: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.onPrimaryContainer
    val primarySurface: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.primarySurface

    // Surface
    val surface: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.surface
    val surfaceContainerLowest: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.surfaceContainerLowest
    val surfaceContainerLow: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.surfaceContainerLow
    val surfaceContainer: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.surfaceContainer
    val surfaceContainerHigh: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.surfaceContainerHigh
    val surfaceContainerHighest: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.surfaceContainerHighest
    val onSurface: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.onSurface
    val onSurfaceVariant: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.onSurfaceVariant
    val outline: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.outline
    val outlineVariant: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.outlineVariant

    // Disabled
    val disabledContainer: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.disabledContainer
    val onDisabledContainer: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.onDisabledContainer

    // Error
    val error: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.error
    val errorContainer: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.errorContainer
    val onErrorContainer: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.onErrorContainer
    val fixedError: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.fixedError

    // Scrim behind dialogs, at 40%
    val scrim: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerPalette.current.scrim
}

/** The Material color scheme of [this] palette, so Material components follow the same colors. */
fun HabitTrackerPalette.toColorScheme(isDark: Boolean): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = habitBlue.accent,
        onSecondary = habitBlue.onAccent,
        secondaryContainer = habitBlue.container,
        onSecondaryContainer = habitBlue.onContainer,
        tertiary = habitPurple.accent,
        onTertiary = habitPurple.onAccent,
        tertiaryContainer = habitPurple.container,
        onTertiaryContainer = habitPurple.onContainer,
        background = surface,
        onBackground = onSurface,
        surface = surface,
        onSurface = onSurface,
        onSurfaceVariant = onSurfaceVariant,
        surfaceContainerLowest = surfaceContainerLowest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        outline = outline,
        outlineVariant = outlineVariant,
        error = error,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
        onError = HabitTrackerColors.white,
        scrim = scrim,
    )
}
