package com.example.habittracker.ui.screens.habits.form

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.example.habittracker.R
import com.example.habittracker.ui.screens.habits.form.steps.NewHabitStep
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.utils.previews.Mocks
import org.junit.Assert.assertTrue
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

    // The field in use is above the keyboard: the screen here is 200 dp high, and the goal field is scrolled into view
    @Test
    fun theFieldInUseIsAboveTheKeyboard() {
        setStep(draft = Mocks.habitFormDraft_empty, isKeyboardOpen = true, visibleHeight = 200.dp)

        composeTestRule.onNodeWithTag("NewHabitGoalTextField").performClick()

        val field = composeTestRule.onNodeWithTag("NewHabitGoalTextField").getBoundsInRoot()
        val screen = composeTestRule.onRoot().getBoundsInRoot()
        assertTrue("The goal field is below the visible part", field.bottom <= screen.bottom)
    }

    private fun checkRow(
        name: String,
        time: LocalTime?,
        enabled: Boolean,
    ) {
        val draft = Mocks.habitFormDraft_empty.copy(name = name, time = time)
        setStep(draft = draft)

        composeTestRule.onNodeWithText(continueText).performScrollTo()
        if (enabled) {
            composeTestRule.onNodeWithText(continueText).assertIsEnabled()
            composeTestRule.onNodeWithText(missingText).assertDoesNotExist()
        } else {
            composeTestRule.onNodeWithText(continueText).assertIsNotEnabled()
            composeTestRule.onNodeWithText(missingText).performScrollTo()
        }
    }

    private fun setStep(
        draft: HabitFormDraft,
        isKeyboardOpen: Boolean = false,
        visibleHeight: androidx.compose.ui.unit.Dp? = null,
    ) {
        composeTestRule.setContent {
            HabitTrackerTheme {
                val step: @androidx.compose.runtime.Composable () -> Unit = {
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
                if (visibleHeight != null) {
                    Box(modifier = Modifier.fillMaxWidth().height(visibleHeight)) { step() }
                } else {
                    step()
                }
            }
        }
    }
}
