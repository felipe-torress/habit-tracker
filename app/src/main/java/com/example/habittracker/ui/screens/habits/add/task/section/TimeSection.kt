package com.example.habittracker.ui.screens.habits.add.task.section

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habittracker.R
import com.example.habittracker.ui.composables.datetime.TimeField
import com.example.habittracker.ui.composables.dialogs.TimePickerDialog
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography
import com.example.habittracker.ui.utils.testTags.TestTagState
import java.time.LocalTime

/** The time of a task, under the label "Time". The picker opens at the time already chosen. */
@Composable
fun TimeSection(
    time: LocalTime?,
    onClick: () -> Unit,
    isTimePickerVisible: Boolean,
    onTimePickerConfirm: (localTime: LocalTime) -> Unit,
    onTimePickerDismiss: () -> Unit,
    testTagState: TestTagState,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier,
    ) {
        Text(
            text = stringResource(R.string.habit_form_time_title),
            style = HabitTrackerTypography.subtitle1.copy(lineHeight = 22.sp),
            color = HabitTrackerTokens.onSurface,
        )

        TimeField(
            time = time,
            onClick = onClick,
            testTagState = testTagState,
        )
    }

    if (isTimePickerVisible) {
        TimePickerDialog(
            onCancel = onTimePickerDismiss,
            onConfirm = onTimePickerConfirm,
            initialTime = time,
        )
    }
}

//region --- Preview ---
@Preview
@Composable
private fun TimeSectionPreview() {
    HabitTrackerTheme {
        TimeSection(
            time = LocalTime.of(7, 0),
            onClick = {},
            isTimePickerVisible = false,
            onTimePickerConfirm = {},
            onTimePickerDismiss = {},
            testTagState = TestTagState("Preview"),
        )
    }
}
//endregion
