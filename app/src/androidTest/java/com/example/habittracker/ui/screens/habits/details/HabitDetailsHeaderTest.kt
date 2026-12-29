package com.example.habittracker.ui.screens.habits.details

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.test.platform.app.InstrumentationRegistry
import com.example.habittracker.R
import com.example.habittracker.ui.composables.dialogs.DialogCallbacks
import com.example.habittracker.ui.screens.habits.model.ColorUI
import com.example.habittracker.ui.screens.habits.model.HabitUIData
import com.example.habittracker.ui.theme.HabitTrackerTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalTime

// "Header and tabs at 200%", the part of the header: the time stops at 57, the days at 24, and a long name
// stays inside the header, above the first section title (frame 8d)
class HabitDetailsHeaderTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private val fortyCharacters = "Walk the dog around the lake before work"

    @Test
    fun theTimeStopsAt57AndTheDaysAt24AtTwiceTheFontSize() {
        val screenDensity = context.resources.displayMetrics.density
        showDetails(habit(name = "Walk"), fontScale = 2f, screenDensity = screenDensity)

        assertEquals("time", 57f * screenDensity, fontSizeOf("07:00", screenDensity), 0.5f)
        assertEquals(
            "days",
            24f * screenDensity,
            fontSizeOf(context.getString(R.string.days_every_day), screenDensity),
            0.5f,
        )
    }

    @Test
    fun aLongNameStaysInsideTheHeaderAboveTheFirstSection() {
        val screenDensity = context.resources.displayMetrics.density
        showDetails(habit(name = fortyCharacters), fontScale = 2f, screenDensity = screenDensity)

        val nameBottom = composeTestRule.onNodeWithText(fortyCharacters, useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot.bottom
        val titleTop = composeTestRule.onNodeWithText(context.getString(R.string.habit_easier_title), useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot.top

        assertTrue("The name ends at $nameBottom and the section title starts at $titleTop", nameBottom < titleTop)
    }

    private fun fontSizeOf(
        text: String,
        screenDensity: Float,
    ): Float {
        val results = mutableListOf<TextLayoutResult>()
        composeTestRule.onNodeWithText(text, useUnmergedTree = true)
            .fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
        val input = results.first().layoutInput
        return with(input.density) { input.style.fontSize.toPx() }
    }

    private fun habit(name: String) =
        HabitUIData(
            id = "walk",
            name = name,
            daysOfWeek = DayOfWeek.entries,
            tasks = emptyList(),
            color = ColorUI.GREEN,
            time = LocalTime.of(7, 0),
            dailyGoal = null,
            preparationStep = "Shoes and clothes by the door",
            trigger = "Feed the cat",
            twoMinuteVersion = null,
        )

    private fun showDetails(
        habit: HabitUIData,
        fontScale: Float,
        screenDensity: Float,
    ) {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(screenDensity, fontScale)) {
                HabitTrackerTheme {
                    HabitDetailsScreen(
                        habitUIState = HabitDetailsUIState.Success(habit),
                        isDialogVisible = false,
                        dialogType = HabitDetailsDialogType.BasicDialog.DeleteHabit,
                        dialogCallbacks = DialogCallbacks.BasicDialog(),
                        temporaryHabitName = habit.name,
                        onCloseClick = {},
                        onDeleteClick = {},
                        onAddTask = {},
                        onEditTaskClick = {},
                        onEditNameClick = {},
                    )
                }
            }
        }
    }
}
