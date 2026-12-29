package com.example.habittracker.ui.screens.habits.details.sections

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.habittracker.R
import com.example.habittracker.ui.composables.rows.StepRow
import com.example.habittracker.ui.composables.rows.StepRowGroup
import com.example.habittracker.ui.screens.habits.details.composables.DetailsSection
import com.example.habittracker.ui.screens.habits.model.HabitUIData
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.utils.previews.Mocks
import com.example.habittracker.ui.utils.testTags.TestTagState

/**
 * "Make it easier": one row for each answer that is filled in, each under its own label. With no
 * answer, the section is not shown at all.
 */
@Composable
fun AnswersSection(
    habit: HabitUIData,
    testTagState: TestTagState,
) {
    val hasAnswers = listOf(habit.preparationStep, habit.trigger, habit.twoMinuteVersion).any { !it.isNullOrBlank() }
    if (!hasAnswers) return

    DetailsSection(R.string.habit_easier_title) {
        StepRowGroup(modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp)) {
            habit.preparationStep?.takeIf { it.isNotBlank() }?.let { answer ->
                StepRow(
                    iconResId = R.drawable.ic_moon_20dp,
                    label = stringResource(R.string.habit_card_prep_label),
                    text = answer,
                    color = habit.color,
                    testTagState = testTagState.index(0),
                )
            }

            habit.trigger?.takeIf { it.isNotBlank() }?.let { answer ->
                StepRow(
                    iconResId = R.drawable.ic_link_20dp,
                    label = stringResource(R.string.habit_card_trigger_label),
                    text = answer,
                    color = habit.color,
                    testTagState = testTagState.index(1),
                )
            }

            habit.twoMinuteVersion?.takeIf { it.isNotBlank() }?.let { answer ->
                StepRow(
                    iconResId = R.drawable.ic_bolt_20dp,
                    label = stringResource(R.string.habit_details_two_minute),
                    text = answer,
                    color = habit.color,
                    testTagState = testTagState.index(2),
                )
            }
        }
    }
}

//region --- Preview ---
@Preview
@Composable
private fun AnswersSectionPreview() {
    HabitTrackerTheme {
        Column(modifier = Modifier.fillMaxWidth().background(HabitTrackerTokens.surface)) {
            AnswersSection(
                habit = Mocks.habitUIData_withAnswers,
                testTagState = TestTagState("AnswersSectionPreview"),
            )
        }
    }
}
//endregion
