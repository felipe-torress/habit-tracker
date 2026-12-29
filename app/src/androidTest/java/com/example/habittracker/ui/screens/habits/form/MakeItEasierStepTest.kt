package com.example.habittracker.ui.screens.habits.form

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.example.habittracker.R
import com.example.habittracker.ui.screens.habits.form.steps.MakeItEasierStep
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.utils.previews.Mocks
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

    private var draft by mutableStateOf(Mocks.habitFormDraft_easierFilled)
    private var isKeyboardOpen by mutableStateOf(false)
    private var isSaveFailed by mutableStateOf(false)
    private var isSaving by mutableStateOf(false)

    @Test
    fun eachQuestionShowsItsOwnOptions() {
        val walking = context.resources.getStringArray(R.array.suggestions_walking_night_before)[0]
        val reading = context.resources.getStringArray(R.array.suggestions_reading_night_before)[0]
        setStep(draft.copy(name = "Walk"))
        composeTestRule.onNodeWithText(walking).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Brush my teeth").performScrollTo().assertIsDisplayed()

        // A new name changes the options, and the answer already selected stays in the plan
        composeTestRule.runOnUiThread { draft = draft.copy(name = "Read") }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText(reading).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText(walking).assertDoesNotExist()
        composeTestRule.onNodeWithText("Night before: $walking").assertDoesNotExist()
        composeTestRule.onNodeWithText("Brush my teeth").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun aWrittenAnswerIsInThePlanAndIsGoneWhenCleared() {
        setStep(
            Mocks.habitFormDraft_newFilled.copy(trigger = HabitAnswer(selected = "Feed the cat", written = "Feed the cat")),
        )
        composeTestRule.onNodeWithText("After: Feed the cat").performScrollTo().assertIsDisplayed()

        composeTestRule.runOnUiThread {
            draft = draft.copy(trigger = HabitAnswer(selected = null, written = "Feed the cat"))
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("After: Feed the cat").assertDoesNotExist()
    }

    // C-19: a failed save shows the message with "Try again", and the draft stays
    @Test
    fun aFailedSaveShowsTryAgain() {
        setStep(Mocks.habitFormDraft_easierFilled)
        composeTestRule.runOnUiThread { isSaveFailed = true }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText(tryAgainText).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Walk").assertIsDisplayed()
    }

    @Test
    fun theSaveButtonIsDisabledWhileSaving() {
        setStep(Mocks.habitFormDraft_easierFilled)
        composeTestRule.runOnUiThread { isSaving = true }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText(saveText).performScrollTo().assertIsNotEnabled()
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
                    onSaveClick = {},
                    onTitleVisibilityChange = {},
                )
            }
        }
    }
}
