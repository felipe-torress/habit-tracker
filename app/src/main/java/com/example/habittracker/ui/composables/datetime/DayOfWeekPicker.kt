package com.example.habittracker.ui.composables.datetime

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.indication
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habittracker.ui.screens.habits.model.ColorUI
import com.example.habittracker.ui.screens.habits.model.tokens
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography
import com.example.habittracker.ui.utils.compose.rememberInteractionsSource
import com.example.habittracker.ui.utils.datetime.appLocale
import com.example.habittracker.ui.utils.datetime.toDayOfWeekInitial
import com.example.habittracker.ui.utils.datetime.toFullName
import com.example.habittracker.ui.utils.testTags.TestTagState
import java.time.DayOfWeek

/** The days of the week, from Monday. A selected day is filled with the color of the habit. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DayOfWeekPicker(
    selectedDaysOfWeek: List<DayOfWeek>,
    onDayOfWeekClick: (DayOfWeek) -> Unit,
    color: ColorUI,
    testTagState: TestTagState,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxWidth(),
    ) {
        DayOfWeek.entries.forEach { dayOfWeek ->
            DayOfWeekItem(
                dayOfWeek = dayOfWeek,
                isSelected = dayOfWeek in selectedDaysOfWeek,
                onClick = onDayOfWeekClick,
                color = color,
                modifier = Modifier.testTag("${testTagState.origin}DayOfWeek$dayOfWeek"),
            )
        }
    }
}

@Composable
private fun DayOfWeekItem(
    dayOfWeek: DayOfWeek,
    isSelected: Boolean,
    onClick: (DayOfWeek) -> Unit,
    color: ColorUI,
    modifier: Modifier = Modifier,
) {
    val locale = appLocale()
    val fullName = dayOfWeek.toFullName(locale)
    val interactionSource = rememberInteractionsSource()
    val container by animateColorAsState(
        targetValue = if (isSelected) color.tokens.container else Color.Transparent,
        animationSpec = tween(150),
        label = "DayContainer",
    )
    val border by animateColorAsState(
        targetValue = if (isSelected) color.tokens.container else HabitTrackerTokens.outlineVariant,
        animationSpec = tween(150),
        label = "DayBorder",
    )

    // The touch area has 48, and the circle drawn in it 44
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .selectable(
                selected = isSelected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Checkbox,
                onClick = { onClick(dayOfWeek) },
            )
            .semantics { contentDescription = fullName }
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
                .clip(CircleShape)
                .background(container)
                .border(1.dp, border, CircleShape)
                .indication(interactionSource, ripple())
                .padding(4.dp),
        ) {
            Text(
                text = dayOfWeek.toDayOfWeekInitial(locale),
                style = HabitTrackerTypography.bodySmall.copy(fontWeight = FontWeight.Bold, lineHeight = 20.sp),
                color = if (isSelected) color.tokens.onContainer else HabitTrackerTokens.onSurfaceVariant,
                // TalkBack says the full name, and not the initial
                modifier = Modifier.clearAndSetSemantics {},
            )
        }
    }
}

//region --- Preview ---
private data class DayOfWeekPickerPreviewData(
    val selectedDaysOfWeek: List<DayOfWeek> = emptyList(),
)

private class DayOfWeekPickerPreviewParameterProvider : PreviewParameterProvider<DayOfWeekPickerPreviewData> {
    override val values = sequenceOf(
        // No Days of Week Selected
        DayOfWeekPickerPreviewData(),
        // Monday Selected
        DayOfWeekPickerPreviewData(selectedDaysOfWeek = listOf(DayOfWeek.MONDAY)),
        // All Days of Week Selected
        DayOfWeekPickerPreviewData(selectedDaysOfWeek = DayOfWeek.entries),
    )
}

@Preview
@Composable
private fun DayOfWeekPickerPreview(
    @PreviewParameter(DayOfWeekPickerPreviewParameterProvider::class) previewData: DayOfWeekPickerPreviewData,
) {
    DayOfWeekPicker(
        selectedDaysOfWeek = previewData.selectedDaysOfWeek,
        onDayOfWeekClick = {},
        color = ColorUI.BLUE,
        testTagState = TestTagState("Preview"),
    )
}

@Preview
@Composable
private fun DayOfWeekItemPreview() {
    HabitTrackerTheme {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .background(HabitTrackerTokens.surface)
                .padding(16.dp),
        ) {
            DayOfWeekItem(
                dayOfWeek = DayOfWeek.MONDAY,
                isSelected = true,
                onClick = {},
                color = ColorUI.PURPLE,
            )
            DayOfWeekItem(
                dayOfWeek = DayOfWeek.TUESDAY,
                isSelected = false,
                onClick = {},
                color = ColorUI.PURPLE,
            )
        }
    }
}
//endregion
