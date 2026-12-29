package com.example.habittracker.ui.composables.buttons

import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.habittracker.R
import com.example.habittracker.ui.screens.habits.model.ColorUI
import com.example.habittracker.ui.screens.habits.model.tokens
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.utils.testTags.TestTagState

/** "Add task", in a light tone of the color of the habit. Gray is only for a disabled button. */
@Composable
fun AddTaskButton(
    color: ColorUI,
    onClick: () -> Unit,
    testTagState: TestTagState,
    modifier: Modifier = Modifier,
) {
    BasicButton(
        onClick = onClick,
        text = stringResource(R.string.task_entry_screen_confirm_add_task_button_title_add),
        iconResId = R.drawable.ic_plus_20dp,
        colors = ButtonDefaults.buttonColors(
            containerColor = color.tokens.container,
            contentColor = color.tokens.onContainer,
        ),
        testTagState = testTagState,
        modifier = modifier,
    )
}

//region --- Preview ---
@Preview
@Composable
private fun AddTaskButtonPreview() {
    HabitTrackerTheme {
        AddTaskButton(color = ColorUI.BLUE, onClick = {}, testTagState = TestTagState("Preview"))
    }
}
//endregion
