package com.example.habittracker.ui.screens.habits.details

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.example.habittracker.R
import com.example.habittracker.ui.composables.dialogs.DialogCallbacks
import com.example.habittracker.ui.screens.habits.model.ColorUI
import com.example.habittracker.ui.screens.habits.model.HabitUIData
import com.example.habittracker.ui.theme.HabitTrackerTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalTime

// C-31: the details show only the answers that are filled in, each under its own label.
// The texts are read from the app, so the test follows the language of the phone.
class HabitDetailsAnswersTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun onlyTheAnswersFilledInShowUnderTheirLabels() {
        showDetails(habit(preparation = "Shoes by the door", trigger = "Dinner"))

        textOf(R.string.habit_easier_title).performScrollTo().assertIsDisplayed()
        textOf(R.string.habit_card_prep_label).performScrollTo().assertIsDisplayed()
        textOf("Shoes by the door").performScrollTo().assertIsDisplayed()
        textOf(R.string.habit_card_trigger_label).performScrollTo().assertIsDisplayed()
        textOf("Dinner").performScrollTo().assertIsDisplayed()
        assertNotShown(R.string.habit_details_two_minute)
    }

    @Test
    fun aTwoMinuteVersionShowsUnderItsOwnLabelAlone() {
        showDetails(habit(twoMinute = "Walk to the corner"))

        textOf(R.string.habit_details_two_minute).performScrollTo().assertIsDisplayed()
        textOf("Walk to the corner").performScrollTo().assertIsDisplayed()
        assertNotShown(R.string.habit_card_prep_label)
        assertNotShown(R.string.habit_card_trigger_label)
    }

    @Test
    fun withNoAnswersTheSectionHidesAndTheTasksSayNoneYet() {
        showDetails(habit())

        assertNotShown(R.string.habit_easier_title)
        textOf(R.string.habit_easier_tasks_title).performScrollTo().assertIsDisplayed()
        textOf(R.string.habit_details_tasks_empty).performScrollTo().assertIsDisplayed()
    }

    private fun habit(
        preparation: String? = null,
        trigger: String? = null,
        twoMinute: String? = null,
    ) = HabitUIData(
        id = "walk",
        name = "Walk",
        daysOfWeek = DayOfWeek.entries,
        tasks = emptyList(),
        color = ColorUI.GREEN,
        time = LocalTime.of(18, 0),
        dailyGoal = null,
        preparationStep = preparation,
        trigger = trigger,
        twoMinuteVersion = twoMinute,
    )

    private fun showDetails(habit: HabitUIData) {
        composeTestRule.setContent {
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

    // The rows merge their texts, so the unmerged tree is searched to find each text
    private fun textOf(text: String) = composeTestRule.onNodeWithText(text, useUnmergedTree = true)

    private fun textOf(resId: Int) = textOf(context.getString(resId))

    private fun assertNotShown(resId: Int) {
        val matches = composeTestRule.onAllNodesWithText(
            context.getString(resId),
            useUnmergedTree = true,
        ).fetchSemanticsNodes()
        assertTrue("${context.getString(resId)} should not be shown", matches.isEmpty())
    }
}
