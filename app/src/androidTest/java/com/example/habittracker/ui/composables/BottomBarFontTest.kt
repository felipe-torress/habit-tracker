package com.example.habittracker.ui.composables

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.test.platform.app.InstrumentationRegistry
import com.example.habittracker.navigation.TopLevelDestination
import com.example.habittracker.ui.composables.bottombar.HabitTrackerBottomBar
import com.example.habittracker.ui.theme.HabitTrackerTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

// "Header and tabs at 200%", the part of the tabs: their labels stop at 16
class BottomBarFontTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun theLabelsOfTheTabsStopAt16AtTwiceTheFontSize() = assertLabelSize(fontScale = 2f, expectedDp = 16f)

    @Test
    fun theLabelsOfTheTabsKeepTheirSizeAtTheNormalFontSize() = assertLabelSize(fontScale = 1f, expectedDp = 14f)

    private fun assertLabelSize(
        fontScale: Float,
        expectedDp: Float,
    ) {
        val screenDensity = context.resources.displayMetrics.density
        composeTestRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(screenDensity, fontScale)) {
                HabitTrackerTheme {
                    HabitTrackerBottomBar(TopLevelDestination.entries, {}, currentDestination = null)
                }
            }
        }

        TopLevelDestination.entries.forEach { destination ->
            val title = context.getString(destination.titleResId)
            val results = mutableListOf<TextLayoutResult>()
            composeTestRule.onNodeWithText(title, useUnmergedTree = true)
                .fetchSemanticsNode()
                .config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)

            val input = results.first().layoutInput
            val sizeInPixels = with(input.density) { input.style.fontSize.toPx() }
            assertEquals(title, expectedDp * screenDensity, sizeInPixels, 0.5f)
        }
    }
}
