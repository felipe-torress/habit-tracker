package com.example.habittracker.ui.screens.habits.add.task

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.platform.app.InstrumentationRegistry
import com.example.habittracker.R
import com.example.habittracker.ui.composables.dialogs.DialogCallbacks
import com.example.habittracker.ui.screens.habits.model.TaskEntryUIData
import com.example.habittracker.ui.theme.HabitTrackerTheme
import org.junit.Rule
import org.junit.Test

// C-28: a task asks only for a name and a time
class TaskEntryScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun aNewTaskAsksOnlyForANameAndATime() {
        composeTestRule.setContent {
            HabitTrackerTheme {
                TaskEntryScreen(
                    taskEntryData = TaskEntryUIData(),
                    isEditFlow = false,
                    isTimePickerVisible = false,
                    isDialogVisible = false,
                    dialogType = TaskEntryDialogType.Confirmation.Delete,
                    dialogCallbacks = DialogCallbacks.BasicDialog(),
                    isConfirmEnabled = false,
                    isNameTooLong = false,
                    isMissingVisible = true,
                    onCloseClick = {},
                    updateTaskName = {},
                    onTimeClick = {},
                    onTimePickerDismiss = {},
                    onTimePickerConfirm = {},
                    onConfirmTaskEntryClick = {},
                    onDeleteTaskClick = {},
                )
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.habit_form_name_label)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.habit_form_time_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.habit_form_days_title)).assertDoesNotExist()
        composeTestRule.onNodeWithText(context.getString(R.string.task_form_missing)).assertIsDisplayed()
    }
}
