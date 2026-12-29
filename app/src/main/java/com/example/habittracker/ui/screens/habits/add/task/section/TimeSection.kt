package com.example.habittracker.ui.screens.habits.add.task.section

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.habittracker.R
import com.example.habittracker.ui.composables.dialogs.TimePickerDialog
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography
import com.example.habittracker.ui.utils.compose.rememberInteractionsSource
import com.example.habittracker.ui.utils.datetime.toLocalizedTime
import java.time.LocalTime

@Composable
fun TimeSection(
    time: LocalTime?,
    onClick: () -> Unit,
    isTimePickerVisible: Boolean,
    onTimePickerConfirm: (localTime: LocalTime) -> Unit,
    onTimePickerDismiss: () -> Unit,
) {
    TimeContainer(time = time, onClick = onClick)

    if (isTimePickerVisible) {
        TimePickerDialog(
            onCancel = onTimePickerDismiss,
            onConfirm = onTimePickerConfirm,
        )
    }
}

@Composable
private fun TimeContainer(
    time: LocalTime?,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = rememberInteractionsSource(),
                indication = ripple(color = HabitTrackerTokens.primary),
            ) {
                onClick()
            }
            .fillMaxWidth()
            .background(color = HabitTrackerTokens.primarySurface)
            .padding(16.dp),
    ) {
        Label()
        Time(time)
    }
}

@Composable
private fun Label(modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_clock_16dp),
            contentDescription = null,
            tint = HabitTrackerTokens.onPrimaryContainer,
            modifier = Modifier.size(16.dp),
        )

        Text(
            text = stringResource(R.string.task_entry_screen_time_picker_label),
            style = HabitTrackerTypography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = HabitTrackerTokens.onPrimaryContainer,
        )
    }
}

@Composable
private fun RowScope.Time(
    time: LocalTime?,
    modifier: Modifier = Modifier,
) {
    val (text, textColor) = if (time != null) {
        time.toLocalizedTime() to HabitTrackerTokens.onSurface
    } else {
        stringResource(R.string.task_entry_screen_time_picker_placeholder) to HabitTrackerTokens.onSurfaceVariant
    }

    Text(
        text = text,
        style = HabitTrackerTypography.bodyLarge,
        color = textColor,
        textAlign = TextAlign.Left,
        modifier = modifier.weight(1f),
    )
}
