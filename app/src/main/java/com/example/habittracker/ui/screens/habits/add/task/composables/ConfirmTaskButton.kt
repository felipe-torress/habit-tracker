package com.example.habittracker.ui.screens.habits.add.task.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.habittracker.R
import com.example.habittracker.ui.composables.buttons.PrimaryButton
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.utils.testTags.TestTagState

@Composable
fun ConfirmTaskButton(
    isConfirmEnabled: Boolean,
    isEditFlow: Boolean,
    onConfirmClick: () -> Unit,
    testTagState: TestTagState,
    modifier: Modifier = Modifier,
) {
    PrimaryButton(
        onClick = onConfirmClick,
        text = stringResource(
            if (isEditFlow) {
                R.string.task_entry_screen_confirm_add_task_button_title_edit
            } else {
                R.string.task_entry_screen_confirm_add_task_button_title_add
            },
        ),
        enabled = isConfirmEnabled,
        testTagState = testTagState.action("ConfirmTaskEntry"),
        modifier = modifier,
    )
}

//region --- Preview ---
@Preview
@Composable
private fun ConfirmTaskButtonPreview() {
    HabitTrackerTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .background(HabitTrackerTokens.surface)
                .padding(16.dp),
        ) {
            ConfirmTaskButton(
                isConfirmEnabled = true,
                isEditFlow = false,
                onConfirmClick = {},
                testTagState = TestTagState("ConfirmTaskButtonPreview"),
            )
            ConfirmTaskButton(
                isConfirmEnabled = false,
                isEditFlow = false,
                onConfirmClick = {},
                testTagState = TestTagState("ConfirmTaskButtonPreview"),
            )
            ConfirmTaskButton(
                isConfirmEnabled = true,
                isEditFlow = true,
                onConfirmClick = {},
                testTagState = TestTagState("ConfirmTaskButtonPreview"),
            )
        }
    }
}
//endregion
