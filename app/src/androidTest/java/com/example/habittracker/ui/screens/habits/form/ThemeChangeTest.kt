package com.example.habittracker.ui.screens.habits.form

import android.content.res.Configuration
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.habittracker.MainActivity
import com.example.habittracker.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource

// C-26: the theme of the phone changes while a habit is being filled in, in the second step, with answers, a task
// and "Write your own" open with text. The activity is recreated, the colors change, and what was filled in stays.
// The first test does not save the habit. The second one saves it first and changes the theme while it is edited.
class ThemeChangeTest {
    // The app starts in light, and the phone gets its own theme back at the end, also when the test fails
    private val phoneTheme = object : ExternalResource() {
        private var original = "auto"

        override fun before() {
            original = shell("cmd uimode night").substringAfter(": ")
            shell("cmd uimode night no")
        }

        override fun after() {
            shell("cmd uimode night $original")
        }
    }

    @get:Rule(order = 0)
    val theme = phoneTheme

    @get:Rule(order = 1)
    val app = createAndroidComposeRule<MainActivity>()

    @Test
    fun theFormKeepsWhatWasFilledInWhenThePhoneThemeChanges() {
        val nightBefore = nightBeforeAnswer()

        app.openNewHabit()
        app.typeAndClose("NewHabitNameTextField", "Walk")
        app.typeAndClose("NewHabitGoalTextField", "20 min in the park")
        app.onNodeWithContentDescription(appString(R.string.a11y_color_purple)).performScrollTo().performClick()
        app.onNodeWithTag("NewHabitDayOfWeekSATURDAY").performScrollTo().performClick()
        app.chooseTime("NewHabitTimeField")
        val time = timeShown()
        app.clickWhenShown(appString(R.string.habit_form_continue))

        app.waitFor(hasText(nightBefore))
        app.onNodeWithText(nightBefore).performScrollTo().performClick()
        addStretchTask()
        typeOwnAnswer("Feed the cat")

        assertTrue("The form starts in light", backgroundLuminance() > 0.5f)
        changeThemeToNight()
        assertTrue("The form is in dark", backgroundLuminance() < 0.5f)

        app.onNodeWithTag("MakeItEasyOwnAnswerTextField").performScrollTo().assertTextContains("Feed the cat")
        scrollToAndSee("Stretch")
        app.onNodeWithText(nightBefore).performScrollTo().assertIsSelected()
        app.onNodeWithText(planLineOf(nightBefore)).performScrollTo().assertIsDisplayed()

        // The first step, behind the second one, is the same too
        app.onNodeWithContentDescription(appString(R.string.a11y_back)).performClick()
        app.waitFor(hasTestTag("NewHabitNameTextField"))
        app.onNodeWithTag("NewHabitNameTextField").assertTextContains("Walk")
        app.onNodeWithTag("NewHabitGoalTextField").assertTextContains("20 min in the park")
        app.onNodeWithContentDescription(appString(R.string.a11y_color_purple)).performScrollTo().assertIsSelected()
        app.onNodeWithTag("NewHabitDayOfWeekSATURDAY").performScrollTo().assertIsNotSelected()
        app.onNodeWithTag("NewHabitDayOfWeekSUNDAY").assertIsSelected()
        assertEquals(time, timeShown())
    }

    // C-26, in an edit: the habit is saved with an answer and a task, opened from its card, and edited in the second
    // step with Saturday taken off and "Write your own" open with text. The theme changes, and nothing is lost
    @Test
    fun theEditKeepsWhatWasFilledInWhenThePhoneThemeChanges() {
        val nightBefore = nightBeforeAnswer()
        saveWalkWithAnAnswerAndATask(nightBefore)
        openEditOfWalk()

        app.onNodeWithContentDescription(appString(R.string.a11y_color_purple)).performScrollTo().assertIsSelected()
        app.onNodeWithTag("NewHabitDayOfWeekSATURDAY").performScrollTo().assertIsSelected()
        val time = timeShown()
        app.onNodeWithTag("NewHabitDayOfWeekSATURDAY").performScrollTo().performClick()
        app.onNodeWithTag("NewHabitDayOfWeekSATURDAY").performScrollTo().assertIsNotSelected()
        app.onNodeWithTag("NewHabitDayOfWeekSUNDAY").assertIsSelected()
        app.clickWhenShown(appString(R.string.habit_form_continue))

        app.waitFor(hasText(nightBefore))
        app.onNodeWithText(nightBefore).performScrollTo().assertIsSelected()
        scrollToAndSee("Stretch")
        assertTrue("The edit starts in light", backgroundLuminance() > 0.5f)
        typeOwnAnswer("Feed the cat")

        changeThemeToNight()
        assertTrue("The edit is in dark", backgroundLuminance() < 0.5f)
        app.onNodeWithTag("MakeItEasyOwnAnswerTextField").performScrollTo().assertTextContains("Feed the cat")
        app.onNodeWithText(nightBefore).performScrollTo().assertIsSelected()
        app.onNodeWithText(planLineOf(nightBefore)).performScrollTo().assertIsDisplayed()
        scrollToAndSee("Stretch")

        app.onNodeWithContentDescription(appString(R.string.a11y_back)).performClick()
        app.waitFor(hasTestTag("NewHabitNameTextField"))
        app.onNodeWithText(appString(R.string.habit_form_title_edit)).assertIsDisplayed()
        app.onNodeWithTag("NewHabitNameTextField").assertTextContains("Walk")
        app.onNodeWithContentDescription(appString(R.string.a11y_color_purple)).performScrollTo().assertIsSelected()
        app.onNodeWithTag("NewHabitDayOfWeekSATURDAY").performScrollTo().assertIsNotSelected()
        app.onNodeWithTag("NewHabitDayOfWeekSUNDAY").assertIsSelected()
        assertEquals(time, timeShown())
    }

    // The first answer of the walking suggestions, the one the prep step shows
    private fun nightBeforeAnswer(): String =
        app.activity.resources.getStringArray(R.array.suggestions_walking_night_before)[0]

    private fun planLineOf(answer: String): String = appString(R.string.habit_easier_plan_prep).format(answer)

    // Creates "Walk" with purple, every day at a time, the answer and the task "Stretch", and saves it
    private fun saveWalkWithAnAnswerAndATask(nightBefore: String) {
        app.openNewHabit()
        app.typeAndClose("NewHabitNameTextField", "Walk")
        app.onNodeWithContentDescription(appString(R.string.a11y_color_purple)).performScrollTo().performClick()
        app.chooseTime("NewHabitTimeField")
        app.clickWhenShown(appString(R.string.habit_form_continue))

        app.waitFor(hasText(nightBefore))
        app.onNodeWithText(nightBefore).performScrollTo().performClick()
        addStretchTask()
        app.clickWhenShown(appString(R.string.habit_easier_save))
        app.waitFor(hasText("Walk"))
        app.onNodeWithText("Walk").performClick()
        app.waitFor(hasTestTag("HabitDetailsScreenEditButton"))
    }

    private fun openEditOfWalk() {
        app.onNodeWithTag("HabitDetailsScreenEditButton").performClick()
        app.waitFor(hasTestTag("NewHabitNameTextField"))
        app.onNodeWithText(appString(R.string.habit_form_title_edit)).assertIsDisplayed()
    }

    // On the second step, with the add button of the tasks: a task "Stretch" at the time the picker opens at
    private fun addStretchTask() {
        app.onNodeWithText(appString(R.string.task_entry_screen_confirm_add_task_button_title_add))
            .performScrollTo()
            .performClick()
        app.waitFor(hasTestTag("TaskEntryScreenTaskNameTextField"))
        app.typeAndClose("TaskEntryScreenTaskNameTextField", "Stretch")
        app.chooseTime("TaskEntryScreenTimeField")
        app.onNodeWithTag("TaskEntryScreenConfirmTaskEntryButton").performClick()
        app.waitFor(hasText("Stretch"))
    }

    // Opens "Write your own" of the trigger, the second one on the step, and types into it. The field stays open
    private fun typeOwnAnswer(text: String) {
        app.onAllNodesWithTag("MakeItEasyWriteYourOwn")[1].performScrollTo().performClick()
        app.waitFor(hasTestTag("MakeItEasyOwnAnswerTextField"))
        app.typeIn("MakeItEasyOwnAnswerTextField", text)
    }

    // Records the activity before the change, so the wait cannot miss a recreation that already happened
    private fun changeThemeToNight() {
        val before = app.activity
        shell("cmd uimode night yes")
        app.waitUntil(10_000L) {
            val activity = app.activity
            val night = activity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            activity !== before && night == Configuration.UI_MODE_NIGHT_YES
        }
        app.waitFor(hasTestTag("MakeItEasyOwnAnswerTextField"))
    }

    // The new activity opens the keyboard again while the field has the focus. A scroll made while it comes up can
    // be left short, so it is made again until the text shows
    private fun scrollToAndSee(text: String) {
        app.waitUntil(10_000L) { runCatching { app.onNodeWithText(text).performScrollTo().assertIsDisplayed() }.isSuccess }
    }

    private fun timeShown(): String =
        app.onNodeWithTag("NewHabitTimeField")
            .fetchSemanticsNode()
            .config[SemanticsProperties.Text]
            .joinToString { it.text }

    // The pixel is in the margin of the form, where only the background is
    private fun backgroundLuminance(): Float {
        app.waitForIdle()
        val pixels = app.onRoot().captureToImage().toPixelMap()
        return pixels[2, pixels.height / 2].luminance()
    }
}
