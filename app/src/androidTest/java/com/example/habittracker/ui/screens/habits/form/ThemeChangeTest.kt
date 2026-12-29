package com.example.habittracker.ui.screens.habits.form

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.example.habittracker.ui.screens.habits.form.steps.MakeItEasierStep
import com.example.habittracker.ui.screens.habits.form.steps.NewHabitStep
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.utils.previews.Mocks
import org.junit.Rule
import org.junit.Test

// C-26: the phone's theme changes while the form is open. Only the colors change: what was filled in stays.
// The theme is switched in the test, as the system does; the draft is held outside the theme, as the view model does.
// Only the screens are checked here: the saved state of the view model is checked by its unit tests.
class ThemeChangeTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private var isDark by mutableStateOf(false)

    @Test
    fun theFirstStepKeepsWhatWasFilledInWhenTheThemeChanges() {
        val draft = Mocks.habitFormDraft_newFilled
        composeTestRule.setContent {
            HabitTrackerTheme(darkTheme = isDark) {
                NewHabitStep(
                    draft = draft,
                    isContinueEnabled = true,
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

        composeTestRule.onNodeWithTag("NewHabitNameTextField").assertTextEquals("Walk")
        composeTestRule.runOnUiThread { isDark = true }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("NewHabitNameTextField").assertTextEquals("Walk")
    }

    // With answers, a task and "Write your own" open with text, the theme changes and all of it is still there
    @Test
    fun theSecondStepKeepsWhatWasFilledInWhenTheThemeChanges() {
        val draft = Mocks.habitFormDraft_easierFilled.copy(
            ownField = OwnAnswerEdit(question = HabitQuestion.TRIGGER, text = "Feed the cat"),
        )
        composeTestRule.setContent {
            HabitTrackerTheme(darkTheme = isDark) {
                MakeItEasierStep(
                    draft = draft,
                    isSaving = false,
                    isSaveFailed = false,
                    isKeyboardOpen = false,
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

        composeTestRule.onNode(hasSetTextAction()).assertTextEquals("Feed the cat")
        composeTestRule.onNodeWithText("Stretch", substring = true).assertIsDisplayed()
        composeTestRule.runOnUiThread { isDark = true }
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasSetTextAction()).assertTextEquals("Feed the cat")
        composeTestRule.onNodeWithText("Stretch", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("After: Feed the cat").assertIsDisplayed()
    }
}
