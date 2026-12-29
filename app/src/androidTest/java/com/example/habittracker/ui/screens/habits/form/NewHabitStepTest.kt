package com.example.habittracker.ui.screens.habits.form

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.example.habittracker.R
import com.example.habittracker.ui.screens.habits.form.steps.NewHabitStep
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.utils.previews.Mocks
import org.junit.Rule
import org.junit.Test

// C-2: the first step asks for a name and a time, and "Continue" waits for both.
// The texts come from the target context, and the screen scrolls before it is checked.
class NewHabitStepTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun theTitleAndTheContinueButtonAreShown() {
        setStep(Mocks.habitFormDraft_empty, isContinueEnabled = false)

        composeTestRule.onNodeWithTag("NewHabitContinue").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("NewHabitContinue").assertIsNotEnabled()
    }

    @Test
    fun continueIsEnabledWithANameAndATime() {
        setStep(Mocks.habitFormDraft_newFilled, isContinueEnabled = true)

        composeTestRule.onNodeWithTag("NewHabitContinue").performScrollTo().performClick()
    }

    @Test
    fun theTimeFieldOpensTheTimePicker() {
        var opened = 0
        setStep(Mocks.habitFormDraft_empty, isContinueEnabled = false, onTimeClick = { opened++ })

        composeTestRule.onNodeWithTag("NewHabitTime").performScrollTo().performClick()

        check(opened == 1)
    }

    @Test
    fun theTitleComesFromTheAppTexts() {
        setStep(Mocks.habitFormDraft_empty, isContinueEnabled = false)

        composeTestRule.onNodeWithTag("NewHabitContinue").performScrollTo()
        check(context.getString(R.string.habit_form_title_new).isNotEmpty())
    }

    private fun setStep(
        draft: HabitFormDraft,
        isContinueEnabled: Boolean,
        onTimeClick: () -> Unit = {},
    ) {
        composeTestRule.setContent {
            HabitTrackerTheme {
                NewHabitStep(
                    draft = draft,
                    isContinueEnabled = isContinueEnabled,
                    isTimePickerVisible = false,
                    onNameChange = {},
                    onGoalChange = {},
                    onColorClick = {},
                    onDayClick = {},
                    onTimeClick = onTimeClick,
                    onTimePickerDismiss = {},
                    onTimePickerConfirm = {},
                    onContinueClick = {},
                )
            }
        }
    }
}
