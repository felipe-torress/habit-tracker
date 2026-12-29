package com.example.habittracker.ui.screens.habits.form.steps

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HabitColor
import com.example.habittracker.R
import com.example.habittracker.ui.composables.buttons.PrimaryButton
import com.example.habittracker.ui.composables.colorpicker.ColorPicker
import com.example.habittracker.ui.composables.datetime.DayOfWeekPicker
import com.example.habittracker.ui.composables.input.HabitTrackerTextField
import com.example.habittracker.ui.screens.habits.add.task.section.TimeSection
import com.example.habittracker.ui.screens.habits.form.HabitFormDraft
import com.example.habittracker.ui.screens.habits.model.ColorUI
import com.example.habittracker.ui.screens.habits.model.toColorUI
import com.example.habittracker.ui.screens.habits.model.toHabitColor
import com.example.habittracker.ui.screens.habits.model.tokens
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography
import com.example.habittracker.ui.utils.compose.ignoreTouchPadding
import com.example.habittracker.ui.utils.compose.keepInViewWhileFocused
import com.example.habittracker.ui.utils.datetime.daysLabelText
import com.example.habittracker.ui.utils.previews.Mocks
import com.example.habittracker.ui.utils.testTags.TestTagState
import java.time.DayOfWeek
import java.time.LocalTime

// The first step of the form: name, goal, color, days and time. "Continue" waits for a name and a time.
// The spacing comes from the frame 2a: 21 under the title, 12 between name and goal, 28 between the groups.
// While the keyboard is open, the button and the line of what is missing are hidden, so the field in use is seen.
@Composable
fun NewHabitStep(
    draft: HabitFormDraft,
    isContinueEnabled: Boolean,
    isTimePickerVisible: Boolean,
    isKeyboardOpen: Boolean,
    onNameChange: (String) -> Unit,
    onGoalChange: (String) -> Unit,
    onColorClick: (HabitColor) -> Unit,
    onDayClick: (DayOfWeek) -> Unit,
    onTimeClick: () -> Unit,
    onTimePickerDismiss: () -> Unit,
    onTimePickerConfirm: (LocalTime) -> Unit,
    onContinueClick: () -> Unit,
    onTitleVisibilityChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
) {
    val testTagState = TestTagState("NewHabit")
    val color = draft.color.toColorUI()
    var titleHeightPx by remember { mutableIntStateOf(0) }
    // The large title is shown until the content has scrolled past it
    val isTitleVisible by remember { derivedStateOf { titleHeightPx == 0 || scrollState.value < titleHeightPx } }
    LaunchedEffect(isTitleVisible) { onTitleVisibilityChange(isTitleVisible) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(28.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(21.dp)) {
                Text(
                    text = stringResource(
                        if (draft.isEdit) R.string.habit_form_title_edit else R.string.habit_form_title_new,
                    ),
                    style = HabitTrackerTypography.headline4,
                    color = HabitTrackerTokens.onSurface,
                    modifier = Modifier.onSizeChanged { titleHeightPx = it.height },
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HabitTrackerTextField(
                        value = draft.name,
                        onValueChange = onNameChange,
                        testTagState = TestTagState(testTagState.origin, "Name"),
                        label = stringResource(R.string.habit_form_name_label),
                        placeholder = stringResource(R.string.habit_form_name_placeholder),
                        maxCharacters = HabitFormDraft.MAX_NAME_LENGTH,
                        // A saved name that is longer is kept, and the message shows only once it is edited (7b)
                        errorMessage = if (draft.isNameTooLong()) {
                            stringResource(R.string.habit_form_name_too_long, HabitFormDraft.MAX_NAME_LENGTH)
                        } else {
                            null
                        },
                        modifier = Modifier.keepInViewWhileFocused(),
                    )
                    HabitTrackerTextField(
                        value = draft.goal,
                        onValueChange = onGoalChange,
                        testTagState = TestTagState(testTagState.origin, "Goal"),
                        label = stringResource(R.string.habit_form_goal_label),
                        placeholder = stringResource(R.string.habit_form_goal_placeholder),
                        maxCharacters = HabitFormDraft.MAX_GOAL_LENGTH,
                        modifier = Modifier.keepInViewWhileFocused(),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.habit_form_color_title),
                    style = HabitTrackerTypography.subtitle1,
                    color = HabitTrackerTokens.onSurface,
                )
                ColorPicker(
                    colors = listOf(ColorUI.BLUE, ColorUI.GREEN, ColorUI.PURPLE),
                    onColorClick = { onColorClick(it.toHabitColor()) },
                    selectedColor = color,
                    testTagState = TestTagState(testTagState.origin, "Color"),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.habit_form_days_title),
                        style = HabitTrackerTypography.subtitle1,
                        color = HabitTrackerTokens.onSurface,
                    )
                    Text(
                        text = draft.days.daysLabelText(),
                        style = HabitTrackerTypography.bodySmall.copy(fontWeight = FontWeight.Bold, lineHeight = 20.sp),
                        color = color.tokens.onContainer,
                        textAlign = TextAlign.End,
                    )
                }
                DayOfWeekPicker(
                    selectedDaysOfWeek = draft.days,
                    onDayOfWeekClick = onDayClick,
                    color = color,
                    testTagState = TestTagState(testTagState.origin, "Days"),
                    // The circles go from one edge to the other, and the rows are 12 and 28 from them
                    modifier = Modifier.ignoreTouchPadding(horizontal = 2.dp, vertical = 2.dp),
                )
            }

            TimeSection(
                time = draft.time,
                onClick = onTimeClick,
                isTimePickerVisible = isTimePickerVisible,
                onTimePickerConfirm = onTimePickerConfirm,
                onTimePickerDismiss = onTimePickerDismiss,
                testTagState = TestTagState(testTagState.origin, "Time"),
                // In the frame 2a the label is 2 lower than the gap of the other groups
                modifier = Modifier.padding(top = 2.dp),
            )
        }

        if (!isKeyboardOpen) {
            if (!isContinueEnabled) {
                Text(
                    text = stringResource(R.string.habit_form_missing),
                    style = HabitTrackerTypography.bodySmall,
                    color = HabitTrackerTokens.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                )
            }

            PrimaryButton(
                onClick = onContinueClick,
                text = stringResource(R.string.habit_form_continue),
                enabled = isContinueEnabled,
                testTagState = TestTagState(testTagState.origin, "Continue"),
                modifier = Modifier.padding(bottom = 16.dp),
            )
        }
    }
}

//region --- Preview ---
@Preview
@Composable
private fun NewHabitStepEmptyPreview() {
    HabitTrackerTheme {
        NewHabitStep(
            draft = Mocks.habitFormDraft_empty,
            isContinueEnabled = false,
            isTimePickerVisible = false,
            isKeyboardOpen = false,
            onTitleVisibilityChange = {},
            onNameChange = {},
            onGoalChange = {},
            onColorClick = {},
            onDayClick = {},
            onTimeClick = {},
            onTimePickerDismiss = {},
            onTimePickerConfirm = {},
            onContinueClick = {},
        )
    }
}

@Preview
@Composable
private fun NewHabitStepFilledPreview() {
    HabitTrackerTheme {
        NewHabitStep(
            draft = Mocks.habitFormDraft_newFilled,
            isContinueEnabled = true,
            isTimePickerVisible = false,
            isKeyboardOpen = false,
            onTitleVisibilityChange = {},
            onNameChange = {},
            onGoalChange = {},
            onColorClick = {},
            onDayClick = {},
            onTimeClick = {},
            onTimePickerDismiss = {},
            onTimePickerConfirm = {},
            onContinueClick = {},
        )
    }
}

@Preview
@Composable
private fun NewHabitStepKeyboardOpenPreview() {
    HabitTrackerTheme {
        NewHabitStep(
            draft = Mocks.habitFormDraft_empty,
            isContinueEnabled = false,
            isTimePickerVisible = false,
            isKeyboardOpen = true,
            onTitleVisibilityChange = {},
            onNameChange = {},
            onGoalChange = {},
            onColorClick = {},
            onDayClick = {},
            onTimeClick = {},
            onTimePickerDismiss = {},
            onTimePickerConfirm = {},
            onContinueClick = {},
        )
    }
}

@Preview
@Composable
private fun NewHabitStepDarkPreview() {
    HabitTrackerTheme(darkTheme = true) {
        NewHabitStep(
            draft = Mocks.habitFormDraft_newFilled,
            isContinueEnabled = true,
            isTimePickerVisible = false,
            isKeyboardOpen = false,
            onTitleVisibilityChange = {},
            onNameChange = {},
            onGoalChange = {},
            onColorClick = {},
            onDayClick = {},
            onTimeClick = {},
            onTimePickerDismiss = {},
            onTimePickerConfirm = {},
            onContinueClick = {},
        )
    }
}
//endregion
