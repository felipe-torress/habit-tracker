package com.example.habittracker.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class ContrastTest {
    // C-27: the contrast of text and icons in dark, as the spec and the design rules say

    @Test
    fun textInDarkReachesFourPointFive() {
        val p = darkHabitTrackerPalette
        val pairs = listOf(
            "onSurface on surface" to (p.onSurface to p.surface),
            "onSurfaceVariant on surface" to (p.onSurfaceVariant to p.surface),
            "error on surface" to (p.error to p.surface),
            "onAction on action" to (p.onAction to p.action),
            "onPrimaryContainer on primaryContainer" to (p.onPrimaryContainer to p.primaryContainer),
            "onErrorContainer on errorContainer" to (p.onErrorContainer to p.errorContainer),
            "onDisabledContainer on disabledContainer" to (p.onDisabledContainer to p.disabledContainer),
            "onSurface on primarySurface" to (p.onSurface to p.primarySurface),
            // Fields, rows, dialogs, the time picker and the message of a failed save
            "onSurface on surfaceContainer" to (p.onSurface to p.surfaceContainer),
            "onSurface on surfaceContainerLow" to (p.onSurface to p.surfaceContainerLow),
            "onSurface on surfaceContainerHigh" to (p.onSurface to p.surfaceContainerHigh),
            "onSurfaceVariant on surfaceContainer" to (p.onSurfaceVariant to p.surfaceContainer),
            "onSurfaceVariant on surfaceContainerLow" to (p.onSurfaceVariant to p.surfaceContainerLow),
            "error on surfaceContainer" to (p.error to p.surfaceContainer),
            "error on surfaceContainerLow" to (p.error to p.surfaceContainerLow),
            "onPrimary on fixedError" to (p.onPrimary to p.fixedError),
        ) + habitPairs(p, "onContainer on surfaceContainerLow") { it.onContainer to p.surfaceContainerLow } +
            habitPairs(p, "onContainer on surface") { it.onContainer to it.surface } +
            habitPairs(p, "onContainer on container") { it.onContainer to it.container }
        assertAll(pairs, 4.5)
    }

    @Test
    fun iconsInDarkReachThree() {
        val p = darkHabitTrackerPalette
        val pairs = listOf(
            "onPrimary on primary" to (p.onPrimary to p.primary),
            "onAccent on accent (green)" to (p.habitGreen.onAccent to p.habitGreen.accent),
            "onAccent on accent (purple)" to (p.habitPurple.onAccent to p.habitPurple.accent),
        )
        // The white check over the blue is the accepted exception, tested below
        assertAll(pairs, 3.0)
    }

    // C-27: the one accepted exception, 2.8:1 (rounded to one decimal) for the white check over the selected blue
    @Test
    fun whiteCheckOnSelectedBlueInDarkRoundsToTwoPointEight() {
        val blue = darkHabitTrackerPalette.habitBlue.accent
        val ratio = contrast(darkHabitTrackerPalette.habitBlue.onAccent, blue)
        val rounded = Math.round(ratio * 10) / 10.0
        assertEquals("Ratio was $ratio", 2.8, rounded, 0.0)
    }

    private fun habitPairs(
        p: HabitTrackerPalette,
        name: String,
        pair: (HabitColorTokens) -> Pair<Color, Color>,
    ): List<Pair<String, Pair<Color, Color>>> =
        listOf(
            "$name (green)" to pair(p.habitGreen),
            "$name (blue)" to pair(p.habitBlue),
            "$name (purple)" to pair(p.habitPurple),
        )

    private fun assertAll(
        pairs: List<Pair<String, Pair<Color, Color>>>,
        minimum: Double,
    ) {
        pairs.forEach { (name, colors) ->
            val ratio = contrast(colors.first, colors.second)
            assertTrue("$name is $ratio, below $minimum", ratio >= minimum)
        }
    }

    // WCAG 2.x contrast ratio
    private fun contrast(
        a: Color,
        b: Color,
    ): Double {
        val la = relativeLuminance(a)
        val lb = relativeLuminance(b)
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    private fun relativeLuminance(c: Color): Double {
        fun channel(v: Float): Double {
            val d = v.toDouble()
            return if (d <= 0.03928) d / 12.92 else Math.pow((d + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)
    }
}
