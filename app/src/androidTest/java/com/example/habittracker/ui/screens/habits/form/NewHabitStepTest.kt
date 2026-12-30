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
import java.time.LocalTime

// C-2: the four rows of the table. "Continue" is enabled only for a name that is not only spaces and a time, and the
// line of what is missing shows while it is not. The texts come from the target context.
class NewHabitStepTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val continueText get() = context.getString(R.string.habit_form_continue)
    private val missingText get() = context.getString(R.string.habit_form_missing)

    @Test
    fun emptyNameAndNoTimeDisableContinue() = checkRow(name = "", time = null, enabled = false)

    @Test
    fun onlySpacesAsNameDisableContinue() = checkRow(name = "   ", time = LocalTime.of(7, 0), enabled = false)

    @Test
    fun aNameWithoutTimeDisablesContinue() = checkRow(name = "Walk", time = null, enabled = false)

    @Test
    fun aNameAndATimeEnableContinue() = checkRow(name = "Walk", time = LocalTime.of(7, 0), enabled = true)

    // The keyboard hides the button and the line of what is missing, so the field in use is seen
    @Test
    fun theKeyboardHidesTheButtonAndTheMissingLine() {
        setStep(draft = Mocks.habitFormDraft_empty, isKeyboardOpen = true)

        composeTestRule.onNodeWithText(continueText).assertDoesNotExist()
        composeTestRule.onNodeWithText(missingText).assertDoesNotExist()
    }

    private fun checkRow(
        name: String,
        time: LocalTime?,
        enabled: Boolean,
    ) {
        val draft = Mocks.habitFormDraft_empty.copy(name = name, time = time)
        setStep(draft = draft)

        // The button and the line are below the part that scrolls
        composeTestRule.onNodeWithText(continueText).assertIsDisplayed()
        if (enabled) {
            composeTestRule.onNodeWithText(continueText).assertIsEnabled()
            composeTestRule.onNodeWithText(missingText).assertDoesNotExist()
        } else {
            composeTestRule.onNodeWithText(continueText).assertIsNotEnabled()
            composeTestRule.onNodeWithText(missingText).assertIsDisplayed()
        }
    }

    private fun setStep(
        draft: HabitFormDraft,
        isKeyboardOpen: Boolean = false,
    ) {
        composeTestRule.setContent {
            HabitTrackerTheme {
                NewHabitStep(
                    draft = draft,
                    isContinueEnabled = draft.canContinue(),
                    isTimePickerVisible = false,
                    isKeyboardOpen = isKeyboardOpen,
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
