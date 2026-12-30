package com.example.habittracker.ui.screens.habits.list

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.platform.app.InstrumentationRegistry
import com.example.habittracker.R
import com.example.habittracker.ui.composables.cards.HabitCard
import com.example.habittracker.ui.screens.habits.model.ColorUI
import com.example.habittracker.ui.screens.habits.model.HabitUIData
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.utils.datetime.localeOf
import com.example.habittracker.ui.utils.datetime.toDaysOfWeekText
import com.example.habittracker.ui.utils.testTags.TestTagState
import org.junit.Rule
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalTime

// C-1, C-14 and the rows "Habits" and "Times" of the tests of the plan: the cards and the screen of Habits.
class HabitsListCardTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    // The days are written in the language of the app, as the card writes them
    private val appLocale = localeOf(context.getString(R.string.app_language))

    private fun everyDay() = context.getString(R.string.days_every_day)

    private fun taskCountText(count: Int) = context.resources.getQuantityString(R.plurals.habit_card_tasks, count, count)

    private fun setCard(
        daysOfWeek: List<DayOfWeek> = DayOfWeek.entries,
        time: LocalTime = LocalTime.of(7, 0),
        taskCount: Int = 0,
        preparationStep: String? = null,
        trigger: String? = null,
    ) {
        composeTestRule.setContent {
            HabitTrackerTheme {
                HabitCard(
                    title = "Walk",
                    daysOfWeek = daysOfWeek,
                    time = time,
                    taskCount = taskCount,
                    preparationStep = preparationStep,
                    trigger = trigger,
                    color = ColorUI.BLUE,
                    onHeaderClick = {},
                    testTagState = TestTagState("Test"),
                )
            }
        }
    }

    // C-1: with only a name and a time, the card says "Every day · 07:00"
    @Test
    fun cardOfAHabitWithSevenDaysAndNoTasksSaysEveryDayAndTheTime() {
        setCard()

        composeTestRule.onNodeWithText("${everyDay()} · 07:00").assertIsDisplayed()
    }

    // The tasks are counted in the line, and the weekly count is gone
    @Test
    fun cardCountsTheTasksInTheLine() {
        val days = listOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)
        setCard(daysOfWeek = days, time = LocalTime.of(18, 0), taskCount = 2)

        val daysText = days.toDaysOfWeekText(appLocale)
        composeTestRule.onNodeWithText("$daysText · 18:00 · ${taskCountText(2)}").assertIsDisplayed()
    }

    @Test
    fun cardWithOneTaskSaysOneTask() {
        setCard(time = LocalTime.of(18, 0), taskCount = 1)

        composeTestRule.onNodeWithText("${everyDay()} · 18:00 · ${taskCountText(1)}").assertIsDisplayed()
    }

    // "Times": the time is always 24 hours, so 18:00 is shown as 18:00
    @Test
    fun timeIsShownInTwentyFourHours() {
        setCard(time = LocalTime.of(18, 0))

        composeTestRule.onNode(hasText("18:00", substring = true)).assertIsDisplayed()
    }

    // C-14: a preparation step and a trigger, the preparation step wins
    @Test
    fun cardWithPreparationStepAndTriggerShowsOnlyThePreparationStep() {
        setCard(preparationStep = "Shoes and clothes by the door", trigger = "Have coffee")

        composeTestRule.onNodeWithText(context.getString(R.string.habit_card_prep_label)).assertIsDisplayed()
        composeTestRule.onNodeWithText("Shoes and clothes by the door").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.habit_card_trigger_label)).assertDoesNotExist()
        composeTestRule.onNodeWithText("Have coffee").assertDoesNotExist()
    }

    // C-14: only a trigger
    @Test
    fun cardWithOnlyATriggerShowsTheTrigger() {
        setCard(trigger = "Have coffee")

        composeTestRule.onNodeWithText(context.getString(R.string.habit_card_trigger_label)).assertIsDisplayed()
        composeTestRule.onNodeWithText("Have coffee").assertIsDisplayed()
    }

    // C-14: neither, the card is only the header
    @Test
    fun cardWithNeitherHasNoDetail() {
        setCard()

        composeTestRule.onNodeWithTag("TestHabitCardDetailLabel").assertDoesNotExist()
        composeTestRule.onNodeWithTag("TestHabitCardDetail").assertDoesNotExist()
    }

    // Habits: with no habits, the invitation and the add button show their texts
    @Test
    fun noHabitsShowsTheInvitationAndTheAddButtonWithItsText() {
        composeTestRule.setContent {
            HabitTrackerTheme {
                HabitsListScreen(
                    uiState = HabitsListUIState.NoHabits,
                    onRefresh = {},
                    onAddHabitClick = {},
                    onHabitClick = {},
                )
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.habits_empty_title)).assertIsDisplayed()
        // Material hides the drawn text of the button from TalkBack, so it is read from the unmerged tree, and the
        // icon carries the name
        composeTestRule.onNodeWithText(context.getString(R.string.habits_add), useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription(context.getString(R.string.habits_add)).assertIsDisplayed()
    }

    // Habits: with one habit, the add button is only the icon, with its name for TalkBack
    @Test
    fun oneHabitShowsTheAddButtonAsIconWithItsName() {
        composeTestRule.setContent {
            HabitTrackerTheme {
                HabitsListScreen(
                    uiState = HabitsListUIState.Success(habits = listOf(testHabit())),
                    onRefresh = {},
                    onAddHabitClick = {},
                    onHabitClick = {},
                )
            }
        }

        composeTestRule.onNodeWithContentDescription(context.getString(R.string.habits_add)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.habits_add)).assertDoesNotExist()
    }

    private fun testHabit() =
        HabitUIData(
            id = "1",
            name = "Walk",
            daysOfWeek = DayOfWeek.entries,
            tasks = emptyList(),
            color = ColorUI.BLUE,
            time = LocalTime.of(7, 0),
            dailyGoal = null,
            preparationStep = null,
            trigger = null,
            twoMinuteVersion = null,
        )
}
