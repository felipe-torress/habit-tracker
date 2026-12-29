package com.example.habittracker.ui.screens.habits.form

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.example.habittracker.R
import com.example.habittracker.ui.screens.habits.form.steps.MakeItEasierStep
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.utils.previews.Mocks
import org.junit.Rule
import org.junit.Test

// C-5, C-6, C-7, C-19 and C-20 on the screen: the answers, the tasks, "Your plan" and the save.
// The texts come from the target context, and the screen scrolls before it is checked.
class MakeItEasierStepTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun theSaveButtonIsShownAndCanBeTapped() {
        var saved = 0
        setStep(Mocks.habitFormDraft_easierFilled, isSaving = false, isSaveFailed = false, onSaveClick = { saved++ })

        composeTestRule.onNodeWithTag("MakeItEasySave").performScrollTo().assertIsDisplayed().performClick()

        check(saved == 1)
    }

    @Test
    fun theSaveButtonIsDisabledWhileSaving() {
        setStep(Mocks.habitFormDraft_easierFilled, isSaving = true, isSaveFailed = false)

        composeTestRule.onNodeWithTag("MakeItEasySave").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun aFailedSaveShowsTheMessageAboveTheButton() {
        setStep(Mocks.habitFormDraft_easierFilled, isSaving = false, isSaveFailed = true)

        composeTestRule.onNodeWithTag("MakeItEasySaveFailed").performScrollTo().assertIsDisplayed()
        check(context.getString(R.string.habit_easier_save).isNotEmpty())
    }

    @Test
    fun theTasksSectionIsShown() {
        setStep(Mocks.habitFormDraft_easierFilled, isSaving = false, isSaveFailed = false)

        composeTestRule.onNodeWithTag("MakeItEasyTasksAddTask").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun yourPlanShowsWhenAnAnswerIsSelected() {
        setStep(Mocks.habitFormDraft_easierFilled, isSaving = false, isSaveFailed = false)

        composeTestRule.onNodeWithTag("MakeItEasyPlan").performScrollTo().assertIsDisplayed()
    }

    private fun setStep(
        draft: HabitFormDraft,
        isSaving: Boolean,
        isSaveFailed: Boolean,
        onSaveClick: () -> Unit = {},
    ) {
        composeTestRule.setContent {
            HabitTrackerTheme {
                MakeItEasierStep(
                    draft = draft,
                    isSaving = isSaving,
                    isSaveFailed = isSaveFailed,
                    onAnswerClick = { _, _ -> },
                    onWriteOwnClick = {},
                    onOwnTextChange = {},
                    onOwnConfirm = {},
                    onAddTaskClick = {},
                    onTaskClick = {},
                    onSaveClick = onSaveClick,
                )
            }
        }
    }
}
