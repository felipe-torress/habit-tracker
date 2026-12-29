package com.example.habittracker.ui.screens.habits.form

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.platform.app.InstrumentationRegistry
import com.example.habittracker.R
import com.example.habittracker.ui.screens.habits.form.steps.NewHabitStep
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.utils.previews.Mocks
import org.junit.Rule
import org.junit.Test

// 7a and 7b: the first step of an edit. Its title is "Edit habit". A saved name that is too long shows the message
// only once it is edited, and "Continue" waits until it fits. The texts come from the target context.
class EditHabitStepTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val editTitle get() = context.getString(R.string.habit_form_title_edit)
    private val continueText get() = context.getString(R.string.habit_form_continue)
    private val tooLongText get() = context.getString(R.string.habit_form_name_too_long, HabitFormDraft.MAX_NAME_LENGTH)

    // 7a: a saved habit, with its name, goal, color, days and time filled in, and "Continue" enabled
    @Test
    fun frame7aShowsTheEditTitleAndContinues() {
        setStep(draft = Mocks.habitFormDraft_edit)

        composeTestRule.onNodeWithText(editTitle).assertIsDisplayed()
        composeTestRule.onNodeWithText(tooLongText).assertDoesNotExist()
        composeTestRule.onNodeWithText(continueText).assertIsEnabled()
    }

    // 7b: the saved name was edited and is still too long. The message shows, and "Continue" waits
    @Test
    fun frame7bShowsTheMessageAndWaitsUntilTheNameFits() {
        setStep(draft = Mocks.habitFormDraft_editNameTooLong)

        composeTestRule.onNodeWithText(tooLongText).assertIsDisplayed()
        composeTestRule.onNodeWithText(continueText).assertIsNotEnabled()
    }

    private fun setStep(draft: HabitFormDraft) {
        composeTestRule.setContent {
            HabitTrackerTheme {
                NewHabitStep(
                    draft = draft,
                    isContinueEnabled = draft.canContinue(),
                    isTimePickerVisible = false,
                    isKeyboardOpen = false,
                    onNameChange = {},
                    onGoalChange = {},
                    onColorClick = {},
                    onDayClick = {},
                    onTimeClick = {},
                    onTimePickerDismiss = {},
                    onTimePickerConfirm = {},
                    onContinueClick = {},
                    onTitleVisibilityChange = {},
                )
            }
        }
    }
}
