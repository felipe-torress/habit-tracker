package com.example.habittracker.ui.composables.options

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habittracker.R
import com.example.habittracker.ui.screens.habits.model.ColorUI
import com.example.habittracker.ui.screens.habits.model.tokens
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography
import com.example.habittracker.ui.utils.compose.rememberInteractionsSource
import com.example.habittracker.ui.utils.previews.Mocks
import com.example.habittracker.ui.utils.testTags.TestTagState

/** The answers of a question, one next to the other, and in as many rows as they need. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OptionGroup(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    // Each option has a touch area of 48 around a chip of 36, so the rows look 12 apart
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        content()
    }
}

/** One answer. A selected one has a fill and a check. The caller decides what a second tap does. */
@Composable
fun OptionChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    color: ColorUI,
    testTagState: TestTagState,
    modifier: Modifier = Modifier,
) {
    val interactionSource = rememberInteractionsSource()

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .testTag("${testTagState.origin}Option${testTagState.index}")
            .selectable(
                selected = isSelected,
                interactionSource = interactionSource,
                indication = null,
                // Not RadioButton: the accessibility services cannot tap a selected one, and a second tap clears it
                role = Role.Checkbox,
                onClick = onClick,
            )
            .heightIn(min = 48.dp),
    ) {
        val container by animateColorAsState(
            targetValue = if (isSelected) color.tokens.container else Color.Transparent,
            animationSpec = tween(150),
            label = "OptionContainer",
        )
        ChipContent(
            text = text,
            iconResId = R.drawable.ic_check_18dp.takeIf { isSelected },
            container = container,
            border = if (isSelected) Color.Transparent else HabitTrackerTokens.outlineVariant,
            content = if (isSelected) color.tokens.onContainer else HabitTrackerTokens.onSurfaceVariant,
            interactionSource = interactionSource,
        )
    }
}

/** "Write your own", the last option of each question. */
@Composable
fun WriteYourOwnChip(
    onClick: () -> Unit,
    testTagState: TestTagState,
    modifier: Modifier = Modifier,
) {
    val interactionSource = rememberInteractionsSource()

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .testTag("${testTagState.origin}WriteYourOwn")
            .clickable(interactionSource = interactionSource, indication = null, role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp),
    ) {
        ChipContent(
            text = stringResource(R.string.habit_easier_write_own),
            iconResId = R.drawable.ic_plus_18dp,
            container = Color.Transparent,
            border = HabitTrackerTokens.outlineVariant,
            content = HabitTrackerTokens.onSurfaceVariant,
            interactionSource = interactionSource,
        )
    }
}

@Composable
private fun ChipContent(
    text: String,
    iconResId: Int?,
    container: Color,
    border: Color,
    content: Color,
    interactionSource: MutableInteractionSource,
) {
    val shape = RoundedCornerShape(8.dp)

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            // The 6 above and below complete the touch area of 48, and keep the rows 12 apart when a chip grows
            .padding(vertical = 6.dp)
            .heightIn(min = 36.dp)
            .clip(shape)
            .background(container)
            .border(1.dp, border, shape)
            .indication(interactionSource, ripple())
            .padding(start = if (iconResId == null) 16.dp else 8.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
    ) {
        iconResId?.let {
            Icon(
                painter = painterResource(it),
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = text,
            style = HabitTrackerTypography.bodySmall.copy(lineHeight = 20.sp),
            color = content,
        )
    }
}

//region --- Preview ---
@Preview
@Composable
private fun OptionGroupPreview() {
    HabitTrackerTheme {
        val testTagState = TestTagState("Preview")
        OptionGroup {
            OptionChip("Have coffee", isSelected = true, onClick = {}, color = ColorUI.BLUE, testTagState = testTagState)
            OptionChip("Wake up", isSelected = false, onClick = {}, color = ColorUI.BLUE, testTagState = testTagState)
            WriteYourOwnChip(onClick = {}, testTagState = testTagState)
        }
    }
}

@Preview
@Composable
private fun ChipContentPreview() {
    HabitTrackerTheme {
        val tokens = ColorUI.BLUE.tokens
        val interactionSource = remember { MutableInteractionSource() }
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .background(HabitTrackerTokens.surface)
                .padding(16.dp),
        ) {
            ChipContent(
                text = Mocks.habitUIData_withAnswers.trigger.orEmpty(),
                iconResId = R.drawable.ic_check_18dp,
                container = tokens.container,
                border = Color.Transparent,
                content = tokens.onContainer,
                interactionSource = interactionSource,
            )
            ChipContent(
                text = Mocks.habitUIData_withAnswers.preparationStep.orEmpty(),
                iconResId = null,
                container = Color.Transparent,
                border = HabitTrackerTokens.outlineVariant,
                content = HabitTrackerTokens.onSurfaceVariant,
                interactionSource = interactionSource,
            )
        }
    }
}
//endregion
