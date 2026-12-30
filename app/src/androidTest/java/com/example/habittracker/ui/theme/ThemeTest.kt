package com.example.habittracker.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ThemeTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    // C-25: with the phone in light, the colors of the app are the light ones
    @Test
    fun lightThemeUsesTheLightPalette() {
        var palette: HabitTrackerPalette? = null
        var surface: Color? = null
        var scheme: ColorScheme? = null
        composeTestRule.setContent {
            HabitTrackerTheme(darkTheme = false) {
                palette = LocalHabitTrackerPalette.current
                surface = HabitTrackerTokens.surface
                scheme = MaterialTheme.colorScheme
            }
        }
        composeTestRule.waitForIdle()
        assertEquals(lightHabitTrackerPalette, palette)
        assertEquals(lightHabitTrackerPalette.surface, surface)
        assertEquals(lightHabitTrackerPalette.surface, scheme?.surface)
    }

    // C-25: with the phone in dark, the colors of the app are the dark ones
    @Test
    fun darkThemeUsesTheDarkPalette() {
        var palette: HabitTrackerPalette? = null
        var surface: Color? = null
        var scheme: ColorScheme? = null
        composeTestRule.setContent {
            HabitTrackerTheme(darkTheme = true) {
                palette = LocalHabitTrackerPalette.current
                surface = HabitTrackerTokens.surface
                scheme = MaterialTheme.colorScheme
            }
        }
        composeTestRule.waitForIdle()
        assertEquals(darkHabitTrackerPalette, palette)
        assertEquals(darkHabitTrackerPalette.surface, surface)
        assertEquals(darkHabitTrackerPalette.surface, scheme?.surface)
    }
}
