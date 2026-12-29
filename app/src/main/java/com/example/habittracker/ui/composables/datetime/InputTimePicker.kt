package com.example.habittracker.ui.composables.datetime

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.example.habittracker.ui.theme.HabitTrackerTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputTimePicker(
    state: TimePickerState,
    modifier: Modifier = Modifier,
) {
    TimeInput(
        modifier = modifier,
        state = state,
        colors = TimePickerDefaults.colors(
            // container
            containerColor = HabitTrackerTokens.primarySurface,
            // clock dial
            clockDialColor = HabitTrackerTokens.primarySurface,
            selectorColor = HabitTrackerTokens.onPrimaryContainer,
            // clock dial text (content)
            clockDialSelectedContentColor = HabitTrackerTokens.primarySurface,
            clockDialUnselectedContentColor = HabitTrackerTokens.onSurface,
            // period selector
            periodSelectorBorderColor = HabitTrackerTokens.primary,
            periodSelectorSelectedContainerColor = HabitTrackerTokens.onPrimaryContainer,
            periodSelectorUnselectedContainerColor = HabitTrackerTokens.primaryContainer,
            periodSelectorSelectedContentColor = HabitTrackerTokens.primarySurface,
            periodSelectorUnselectedContentColor = HabitTrackerTokens.onSurface,
            // time selector
            timeSelectorSelectedContainerColor = HabitTrackerTokens.onPrimaryContainer,
            timeSelectorUnselectedContainerColor = HabitTrackerTokens.primaryContainer,
            timeSelectorSelectedContentColor = HabitTrackerTokens.primarySurface,
            timeSelectorUnselectedContentColor = HabitTrackerTokens.onSurface,
        ),
    )
}

//region --- Preview ---
private data class InputTimePickerPreviewData(
    val is24Hour: Boolean = false,
)

private class InputTimePickerPreviewParameterProvider : PreviewParameterProvider<InputTimePickerPreviewData> {
    override val values = sequenceOf(
        // 12 hour
        InputTimePickerPreviewData(),
        // 24 hour
        InputTimePickerPreviewData(is24Hour = true),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun InputTimePickerPreview(
    @PreviewParameter(InputTimePickerPreviewParameterProvider::class) previewData: InputTimePickerPreviewData,
) {
    InputTimePicker(state = rememberTimePickerState(is24Hour = previewData.is24Hour))
}
//endregion
