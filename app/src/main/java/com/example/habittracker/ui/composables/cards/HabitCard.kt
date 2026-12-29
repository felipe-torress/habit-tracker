package com.example.habittracker.ui.composables.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.example.habittracker.R
import com.example.habittracker.ui.screens.habits.model.ColorUI
import com.example.habittracker.ui.screens.habits.model.tokens
import com.example.habittracker.ui.theme.HabitColorTokens
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography
import com.example.habittracker.ui.utils.compose.rememberInteractionsSource
import com.example.habittracker.ui.utils.datetime.daysLabelText
import com.example.habittracker.ui.utils.datetime.toLocalizedTime
import com.example.habittracker.ui.utils.previews.MockConstants
import com.example.habittracker.ui.utils.previews.Mocks
import com.example.habittracker.ui.utils.testTags.TestTagState
import java.time.DayOfWeek
import java.time.LocalTime

// C-1, C-14: the header has the name and "days · time · tasks". Below it, the preparation step, or the trigger.
// With neither, the card is only the header. The weekly count and the bar are not on the card.
@Composable
fun HabitCard(
    title: String,
    daysOfWeek: List<DayOfWeek>,
    time: LocalTime,
    taskCount: Int,
    preparationStep: String?,
    trigger: String?,
    color: ColorUI,
    onHeaderClick: () -> Unit,
    testTagState: TestTagState,
    modifier: Modifier = Modifier,
) {
    val localTestTag = "${testTagState.origin}HabitCard${testTagState.index}"
    val localTestTagState = TestTagState(localTestTag)

    val colors = color.tokens

    val daysText = daysOfWeek.daysLabelText()
    val tasksText = if (taskCount > 0) {
        pluralStringResource(R.plurals.habit_card_tasks, taskCount, taskCount)
    } else {
        null
    }
    // The separator between the three parts of the line
    val infoText = listOfNotNull(daysText, time.toLocalizedTime(), tasksText).joinToString(" · ")

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .testTag(localTestTag),
    ) {
        Header(
            title = title,
            infoText = infoText,
            onClick = onHeaderClick,
            colors = colors,
            testTagState = localTestTagState,
        )
        Detail(
            preparationStep = preparationStep,
            trigger = trigger,
            colors = colors,
            testTagState = localTestTagState,
        )
    }
}

@Composable
private fun Header(
    title: String,
    infoText: String,
    onClick: () -> Unit,
    colors: HabitColorTokens,
    testTagState: TestTagState,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .heightIn(78.dp)
            .background(colors.container)
            .clickable(
                interactionSource = rememberInteractionsSource(),
                indication = ripple(color = colors.accent),
            ) { onClick() }
            .padding(16.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start,
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = title,
                style = HabitTrackerTypography.subtitle1,
                color = HabitTrackerTokens.onSurface,
                modifier = Modifier.testTag("${testTagState.origin}Title"),
            )

            Text(
                text = infoText,
                style = HabitTrackerTypography.bodySmall,
                fontWeight = FontWeight.Normal,
                color = HabitTrackerTokens.onSurface,
                modifier = Modifier.testTag("${testTagState.origin}RepeatInformation"),
            )
        }

        Icon(
            painter = painterResource(R.drawable.ic_maximize_24dp),
            contentDescription = null,
            tint = colors.onContainer,
        )
    }
}

@Composable
private fun Detail(
    preparationStep: String?,
    trigger: String?,
    colors: HabitColorTokens,
    testTagState: TestTagState,
) {
    val preparation = preparationStep?.takeIf { it.isNotBlank() }
    val afterTrigger = trigger?.takeIf { it.isNotBlank() }

    // The preparation step wins when there are both
    val (label, answer) = when {
        preparation != null -> stringResource(R.string.habit_card_prep_label) to preparation
        afterTrigger != null -> stringResource(R.string.habit_card_trigger_label) to afterTrigger
        else -> return
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        Text(
            text = label,
            style = HabitTrackerTypography.caption,
            fontWeight = FontWeight.Bold,
            color = colors.onContainer,
            modifier = Modifier.testTag("${testTagState.origin}DetailLabel"),
        )
        Text(
            text = answer,
            style = HabitTrackerTypography.bodySmall,
            fontWeight = FontWeight.Normal,
            color = HabitTrackerTokens.onSurface,
            modifier = Modifier.testTag("${testTagState.origin}Detail"),
        )
    }
}

//region --- Previews ---
private data class HabitCardPreviewData(
    val title: String = MockConstants.habit_title_1,
    val taskCount: Int = 2,
    val preparationStep: String? = null,
    val trigger: String? = null,
    val color: ColorUI = ColorUI.BLUE,
)

private class HabitCardPreviewParameterProvider : PreviewParameterProvider<HabitCardPreviewData> {
    override val values = sequenceOf(
        // Preparation step
        HabitCardPreviewData(preparationStep = "Shoes and clothes by the door"),
        // Trigger, purple
        HabitCardPreviewData(trigger = "Have coffee", color = ColorUI.PURPLE),
        // Neither, green
        HabitCardPreviewData(taskCount = 0, color = ColorUI.GREEN),
    )
}

@Preview
@Composable
private fun HabitCardPreview(
    @PreviewParameter(HabitCardPreviewParameterProvider::class) previewData: HabitCardPreviewData,
) {
    HabitCard(
        title = previewData.title,
        daysOfWeek = MockConstants.daysOfWeek_1,
        time = MockConstants.localTime_11_00_AM,
        taskCount = previewData.taskCount,
        preparationStep = previewData.preparationStep,
        trigger = previewData.trigger,
        color = previewData.color,
        onHeaderClick = {},
        testTagState = TestTagState(""),
    )
}

@Preview
@Composable
private fun HabitCardPartsPreview() {
    HabitTrackerTheme {
        val colors = ColorUI.PURPLE.tokens
        val testTagState = TestTagState("HabitCardPartsPreview")
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            Header(
                title = Mocks.habitUIData_purple.name,
                infoText = Mocks.habitUIData_purple.daysOfWeek.daysLabelText(),
                onClick = {},
                colors = colors,
                testTagState = testTagState,
            )
            // The preparation step wins when there are both, so the trigger is shown alone here
            Box(modifier = Modifier.background(colors.container)) {
                Detail(
                    preparationStep = Mocks.habitUIData_withAnswers.preparationStep,
                    trigger = null,
                    colors = colors,
                    testTagState = testTagState,
                )
            }
            Box(modifier = Modifier.background(colors.container)) {
                Detail(
                    preparationStep = null,
                    trigger = Mocks.habitUIData_withAnswers.trigger,
                    colors = colors,
                    testTagState = testTagState,
                )
            }
        }
    }
}
//endregion
