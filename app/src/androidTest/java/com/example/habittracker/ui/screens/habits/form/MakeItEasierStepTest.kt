package com.example.habittracker.ui.screens.habits.form

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.example.habittracker.R
import com.example.habittracker.ui.screens.habits.form.steps.MakeItEasierStep
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.utils.previews.Mocks
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

// C-5 (options follow the name), C-6 and C-7 (the plan shows the written answer, and not after it is cleared),
// C-19 (a failed save shows "Try again") and the keyboard. The texts come from the target context.
class MakeItEasierStepTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val saveText get() = context.getString(R.string.habit_easier_save)
    private val tryAgainText get() = context.getString(R.string.dialog_text_try_again)

    private var draft by mutableStateOf(Mocks.habitFormDraft_newFilled)
    private var isKeyboardOpen by mutableStateOf(false)
    private var isSaveFailed by mutableStateOf(false)
    private var isSaving by mutableStateOf(false)
    private var saveClicks = 0

    // C-5: each question shows the options of the group of the name. After a new name the options change, and the
    // selected answers stay: still options, still selected, and in "Your plan"
    @Test
    fun eachQuestionShowsItsOwnOptions() {
        val walkingNight = array(R.array.suggestions_walking_night_before)
        val walkingTwoMinute = array(R.array.suggestions_walking_two_minute)
        val readingNight = array(R.array.suggestions_reading_night_before)
        val readingTwoMinute = array(R.array.suggestions_reading_two_minute)
        val triggers = array(R.array.suggestions_trigger)
        setStep(
            Mocks.habitFormDraft_newFilled.copy(
                name = "Walk",
                preparation = HabitAnswer(selected = walkingNight[0]),
                trigger = HabitAnswer(selected = triggers[0]),
                twoMinuteVersion = HabitAnswer(selected = walkingTwoMinute[0]),
            ),
        )
        (walkingNight + walkingTwoMinute + triggers).forEach { assertShown(it) }

        composeTestRule.runOnUiThread { draft = draft.copy(name = "Read") }
        composeTestRule.waitForIdle()

        (readingNight + readingTwoMinute + triggers).forEach { assertShown(it) }
        composeTestRule.onNodeWithText(walkingNight[1]).assertDoesNotExist()
        composeTestRule.onNodeWithText(walkingTwoMinute[1]).assertDoesNotExist()
        listOf(walkingNight[0], triggers[0], walkingTwoMinute[0]).forEach {
            composeTestRule.onNodeWithText(it).performScrollTo().assertIsSelected()
        }
        assertShown(context.getString(R.string.habit_easier_plan_prep, walkingNight[0]))
        assertShown(context.getString(R.string.habit_easier_plan_trigger, triggers[0]))
        assertShown(context.getString(R.string.habit_easier_plan_hard_days, walkingTwoMinute[0]))
    }

    @Test
    fun aWrittenAnswerIsInThePlanAndIsGoneWhenCleared() {
        val planLine = context.getString(R.string.habit_easier_plan_trigger, "Feed the cat")
        setStep(
            Mocks.habitFormDraft_newFilled.copy(trigger = HabitAnswer(selected = "Feed the cat", written = "Feed the cat")),
        )
        assertShown(planLine)

        composeTestRule.runOnUiThread {
            draft = draft.copy(trigger = HabitAnswer(selected = null, written = "Feed the cat"))
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText(planLine).assertDoesNotExist()
        composeTestRule.onNodeWithText(context.getString(R.string.habit_easier_plan_title)).assertDoesNotExist()
    }

    // C-19: a failed save shows the message with "Try again", which saves again, and what was filled in stays
    @Test
    fun aFailedSaveShowsTryAgain() {
        setStep(Mocks.habitFormDraft_easierFilled.copy(ownField = null))
        composeTestRule.runOnUiThread { isSaveFailed = true }
        composeTestRule.waitForIdle()

        // The message and the button are below the part that scrolls
        composeTestRule.onNodeWithText(context.getString(R.string.habit_form_save_failed)).assertIsDisplayed()
        composeTestRule.onNodeWithText(tryAgainText).assertIsDisplayed().performClick()
        composeTestRule.runOnIdle { assertEquals(1, saveClicks) }

        listOf("Shoes and clothes by the door", "Brush my teeth", "Walk to the corner").forEach {
            composeTestRule.onNodeWithText(it).performScrollTo().assertIsSelected()
        }
        listOf("Stretch", "Drink a glass of water", "Walk, 20 min in the park").forEach { assertShown(it) }
    }

    @Test
    fun theSaveButtonIsDisabledWhileSaving() {
        setStep(Mocks.habitFormDraft_easierFilled.copy(ownField = null))
        composeTestRule.runOnUiThread { isSaving = true }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText(saveText).assertIsNotEnabled()
    }

    // While the keyboard is open, the save button is hidden, so the field in use is seen
    @Test
    fun theKeyboardHidesTheSaveButton() {
        setStep(Mocks.habitFormDraft_easierFilled)
        composeTestRule.runOnUiThread { isKeyboardOpen = true }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText(saveText).assertDoesNotExist()
    }

    // An own answer that is being written has the focus when it opens
    @Test
    fun writingAnOwnAnswerFocusesTheField() {
        setStep(Mocks.habitFormDraft_easierFilled.copy(ownField = OwnAnswerEdit(HabitQuestion.TRIGGER, "")))
        composeTestRule.onNode(hasSetTextAction()).assertIsFocused()
    }

    private fun array(id: Int): List<String> = context.resources.getStringArray(id).toList()

    // For what is inside the part that scrolls
    private fun assertShown(text: String) {
        composeTestRule.onNodeWithText(text).performScrollTo().assertIsDisplayed()
    }

    private fun setStep(initial: HabitFormDraft) {
        draft = initial
        composeTestRule.setContent {
            HabitTrackerTheme {
                MakeItEasierStep(
                    draft = draft,
                    isSaving = isSaving,
                    isSaveFailed = isSaveFailed,
                    isKeyboardOpen = isKeyboardOpen,
                    onAnswerClick = { _, _ -> },
                    onWriteOwnClick = {},
                    onOwnTextChange = {},
                    onOwnConfirm = {},
                    onAddTaskClick = {},
                    onTaskClick = {},
                    onSaveClick = { saveClicks++ },
                    onTitleVisibilityChange = {},
                )
            }
        }
    }
}
