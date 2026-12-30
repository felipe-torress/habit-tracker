package com.example.habittracker.ui.composables.dialogs

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.habittracker.R
import com.example.habittracker.ui.composables.datetime.DialTimePicker
import com.example.habittracker.ui.composables.datetime.InputTimePicker
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography
import com.example.habittracker.ui.utils.datetime.getLocalTime
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    onCancel: () -> Unit,
    onConfirm: (localTime: LocalTime) -> Unit,
    initialTime: LocalTime? = null,
) {
    // It opens at the time already chosen, or at the current time
    val openingTime = initialTime ?: LocalTime.now()

    // 24 hour time picker
    val state = rememberTimePickerState(
        is24Hour = true,
        initialHour = openingTime.hour,
        initialMinute = openingTime.minute,
    )

    val localTime = remember { derivedStateOf { getLocalTime(state.hour, state.minute) } }
    var mode by rememberSaveable { mutableStateOf(TimePickerMode.Dial) }

    fun switchMode() {
        mode = when (mode) {
            TimePickerMode.Dial -> TimePickerMode.Input
            TimePickerMode.Input -> TimePickerMode.Dial
        }
    }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        DialogWindowStyle()
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = HabitTrackerTokens.surfaceContainerLow,
            modifier = Modifier
                .padding(16.dp)
                .widthIn(max = 316.dp)
                .fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Header()
                Content(state, mode)
                Footer(
                    mode = mode,
                    onSwitchMode = { switchMode() },
                    onCancel = onCancel,
                    onConfirm = onConfirm,
                    localTime = localTime,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Content(
    state: TimePickerState,
    mode: TimePickerMode,
) {
    AnimatedContent(
        contentAlignment = Alignment.Center,
        targetState = mode,
        label = "TimePíckerDialogContent",
        transitionSpec = {
            slideInVertically(
                animationSpec = tween(
                    durationMillis = 300,
                    delayMillis = 300,
                ),
                initialOffsetY = { height -> -height },
            ) +
                fadeIn(
                    animationSpec = tween(
                        durationMillis = 300,
                        delayMillis = 300,
                    ),
                ) togetherWith slideOutVertically(
                    animationSpec = tween(
                        durationMillis = 300,
                    ),
                    targetOffsetY = { height -> height },
                ) + fadeOut(
                    animationSpec = tween(
                        durationMillis = 300,
                    ),
                )
        },
    ) {
        when (it) {
            TimePickerMode.Dial -> DialTimePicker(state)
            TimePickerMode.Input -> InputTimePicker(state)
        }
    }
}

@Composable
private fun Header() {
    Text(
        text = stringResource(id = R.string.time_picker_dialog_title),
        style = HabitTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
        color = HabitTrackerTokens.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp),
    )
}

@Composable
private fun Footer(
    mode: TimePickerMode,
    onSwitchMode: () -> Unit,
    onCancel: () -> Unit,
    onConfirm: (localTime: LocalTime) -> Unit,
    localTime: State<LocalTime>,
) {
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ToggleModeIcon(
            mode = mode,
            onClick = onSwitchMode,
        )
        Spacer(modifier = Modifier.weight(1f))
        Buttons(
            onCancel = onCancel,
            onConfirm = onConfirm,
            localTime = localTime.value,
        )
    }
}

@Composable
private fun ToggleModeIcon(
    mode: TimePickerMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val iconResId = when (mode) {
        TimePickerMode.Dial -> R.drawable.ic_keyboard_24dp
        TimePickerMode.Input -> R.drawable.ic_clock_24dp
    }

    IconButton(
        modifier = modifier.size(48.dp),
        onClick = onClick,
    ) {
        Icon(
            painter = painterResource(iconResId),
            tint = HabitTrackerTokens.onSurfaceVariant,
            contentDescription = stringResource(
                when (mode) {
                    TimePickerMode.Dial -> R.string.a11y_time_typing
                    TimePickerMode.Input -> R.string.a11y_time_clock
                },
            ),
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun Buttons(
    onCancel: () -> Unit,
    onConfirm: (localTime: LocalTime) -> Unit,
    localTime: LocalTime,
) {
    TextButton(onClick = onCancel) {
        Text(
            text = stringResource(R.string.dialog_text_cancel),
            color = HabitTrackerTokens.onSurface,
            style = HabitTrackerTypography.bodySmall.copy(fontWeight = FontWeight.Bold),
        )
    }
    TextButton(onClick = { onConfirm(localTime) }) {
        Text(
            text = stringResource(R.string.dialog_text_ok),
            color = HabitTrackerTokens.onSurface,
            style = HabitTrackerTypography.bodySmall.copy(fontWeight = FontWeight.Bold),
        )
    }
}

enum class TimePickerMode {
    Dial,
    Input,
}

//region --- Preview ---
@Preview
@Composable
private fun TimePickerDialogPreview() {
    TimePickerDialog(
        onCancel = {},
        onConfirm = {},
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun TimePickerDialogPartsPreview() {
    HabitTrackerTheme {
        val state = rememberTimePickerState(is24Hour = true, initialHour = 9, initialMinute = 30)
        val localTime = remember { mutableStateOf(LocalTime.of(9, 30)) }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .background(HabitTrackerTokens.surfaceContainerLow)
                .padding(24.dp),
        ) {
            Header()
            Content(state = state, mode = TimePickerMode.Dial)
            Footer(
                mode = TimePickerMode.Dial,
                onSwitchMode = {},
                onCancel = {},
                onConfirm = {},
                localTime = localTime,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                ToggleModeIcon(mode = TimePickerMode.Input, onClick = {})
                Buttons(onCancel = {}, onConfirm = {}, localTime = LocalTime.of(9, 30))
            }
        }
    }
}
//endregion
