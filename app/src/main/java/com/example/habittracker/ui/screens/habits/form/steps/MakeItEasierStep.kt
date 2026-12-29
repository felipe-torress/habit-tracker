package com.example.habittracker.ui.screens.habits.form.steps

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.habittracker.R
import com.example.habittracker.ui.composables.buttons.AddTaskButton
import com.example.habittracker.ui.composables.buttons.PrimaryButton
import com.example.habittracker.ui.composables.input.OwnAnswerField
import com.example.habittracker.ui.composables.messages.SaveFailedMessage
import com.example.habittracker.ui.composables.options.OptionChip
import com.example.habittracker.ui.composables.options.OptionGroup
import com.example.habittracker.ui.composables.options.WriteYourOwnChip
import com.example.habittracker.ui.screens.habits.form.HabitFormDraft
import com.example.habittracker.ui.screens.habits.form.HabitQuestion
import com.example.habittracker.ui.screens.habits.form.OwnAnswerEdit
import com.example.habittracker.ui.screens.habits.form.TaskDraft
import com.example.habittracker.ui.screens.habits.form.suggestions.SuggestionGroup
import com.example.habittracker.ui.screens.habits.form.suggestions.suggestionGroupFor
import com.example.habittracker.ui.screens.habits.form.suggestions.suggestionWords
import com.example.habittracker.ui.screens.habits.form.withOwnAnswer
import com.example.habittracker.ui.screens.habits.model.ColorUI
import com.example.habittracker.ui.screens.habits.model.toColorUI
import com.example.habittracker.ui.screens.habits.model.tokens
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography
import com.example.habittracker.ui.utils.datetime.daysLabelText
import com.example.habittracker.ui.utils.datetime.toLocalizedTime
import com.example.habittracker.ui.utils.previews.Mocks
import com.example.habittracker.ui.utils.testTags.TestTagState

// The second step: the answers that make the habit easier, the tasks, "Your plan" and the save.
// The words that choose the group of suggestions come from the resource, and are passed to the rule.
@Composable
fun MakeItEasierStep(
    draft: HabitFormDraft,
    isSaving: Boolean,
    isSaveFailed: Boolean,
    onAnswerClick: (HabitQuestion, String) -> Unit,
    onWriteOwnClick: (HabitQuestion) -> Unit,
    onOwnTextChange: (String) -> Unit,
    onOwnConfirm: () -> Unit,
    onAddTaskClick: () -> Unit,
    onTaskClick: (String) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val testTagState = TestTagState("MakeItEasy")
    val color = draft.color.toColorUI()
    val group = suggestionGroupFor(draft.name, suggestionWords())
    val nightBefore = stringArrayResource(group.nightBeforeResource()).toList()
    val twoMinute = stringArrayResource(group.twoMinuteResource()).toList()
    val triggers = stringArrayResource(R.array.suggestions_trigger).toList()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.habit_easier_title),
                    style = HabitTrackerTypography.headline4,
                    color = HabitTrackerTokens.onSurface,
                )
                Text(
                    text = listOf(
                        draft.name.trim(),
                        draft.days.daysLabelText(),
                        draft.time?.toLocalizedTime().orEmpty(),
                    ).filter { it.isNotEmpty() }.joinToString(" · "),
                    style = HabitTrackerTypography.bodySmall,
                    color = HabitTrackerTokens.onSurfaceVariant,
                )
            }

            AnswerQuestion(
                question = HabitQuestion.PREPARATION,
                title = stringResource(R.string.habit_easier_prep_question),
                hint = null,
                selected = draft.preparation.selected,
                options = nightBefore.withOwnAnswer(draft.preparation.written),
                ownField = draft.ownField,
                color = color,
                onAnswerClick = onAnswerClick,
                onWriteOwnClick = onWriteOwnClick,
                onOwnTextChange = onOwnTextChange,
                onOwnConfirm = onOwnConfirm,
                testTagState = TestTagState(testTagState.origin, "Preparation"),
            )

            AnswerQuestion(
                question = HabitQuestion.TRIGGER,
                title = stringResource(R.string.habit_easier_trigger_question),
                hint = null,
                selected = draft.trigger.selected,
                options = triggers.withOwnAnswer(draft.trigger.written),
                ownField = draft.ownField,
                color = color,
                onAnswerClick = onAnswerClick,
                onWriteOwnClick = onWriteOwnClick,
                onOwnTextChange = onOwnTextChange,
                onOwnConfirm = onOwnConfirm,
                testTagState = TestTagState(testTagState.origin, "Trigger"),
            )

            AnswerQuestion(
                question = HabitQuestion.TWO_MINUTE_VERSION,
                title = stringResource(R.string.habit_easier_hard_days_question),
                hint = stringResource(R.string.habit_easier_hard_days_hint),
                selected = draft.twoMinuteVersion.selected,
                options = twoMinute.withOwnAnswer(draft.twoMinuteVersion.written),
                ownField = draft.ownField,
                color = color,
                onAnswerClick = onAnswerClick,
                onWriteOwnClick = onWriteOwnClick,
                onOwnTextChange = onOwnTextChange,
                onOwnConfirm = onOwnConfirm,
                testTagState = TestTagState(testTagState.origin, "TwoMinute"),
            )

            TasksSection(
                tasks = draft.tasks,
                color = color,
                onAddTaskClick = onAddTaskClick,
                onTaskClick = onTaskClick,
                testTagState = TestTagState(testTagState.origin, "Tasks"),
            )

            YourPlan(
                draft = draft,
                color = color,
                testTagState = TestTagState(testTagState.origin, "Plan"),
            )
        }

        SaveFailedMessage(
            isVisible = isSaveFailed,
            onTryAgainClick = onSaveClick,
            testTagState = TestTagState(testTagState.origin, "SaveFailed"),
            modifier = Modifier.padding(top = 16.dp),
        )
        PrimaryButton(
            onClick = onSaveClick,
            text = stringResource(R.string.habit_easier_save),
            enabled = !isSaving,
            testTagState = TestTagState(testTagState.origin, "Save"),
            modifier = Modifier.padding(vertical = 16.dp),
        )
    }
}

@Composable
private fun AnswerQuestion(
    question: HabitQuestion,
    title: String,
    hint: String?,
    selected: String?,
    options: List<String>,
    ownField: OwnAnswerEdit?,
    color: ColorUI,
    onAnswerClick: (HabitQuestion, String) -> Unit,
    onWriteOwnClick: (HabitQuestion) -> Unit,
    onOwnTextChange: (String) -> Unit,
    onOwnConfirm: () -> Unit,
    testTagState: TestTagState,
) {
    val isOwnOpen = ownField?.question == question
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = title, style = HabitTrackerTypography.subtitle1, color = HabitTrackerTokens.onSurface)
            hint?.let {
                Text(text = it, style = HabitTrackerTypography.bodySmall, color = HabitTrackerTokens.onSurfaceVariant)
            }
        }
        OptionGroup {
            options.forEachIndexed { index, option ->
                OptionChip(
                    text = option,
                    isSelected = option == selected,
                    onClick = { onAnswerClick(question, option) },
                    color = color,
                    testTagState = TestTagState(testTagState.origin, "Option").index(index),
                )
            }
            WriteYourOwnChip(
                onClick = { onWriteOwnClick(question) },
                testTagState = TestTagState(testTagState.origin, "WriteYourOwn"),
            )
        }
        AnimatedVisibility(
            visible = isOwnOpen,
            enter = expandVertically(animationSpec = androidx.compose.animation.core.tween(200)) +
                fadeIn(animationSpec = androidx.compose.animation.core.tween(200)),
            exit = shrinkVertically(animationSpec = androidx.compose.animation.core.tween(200)) +
                fadeOut(animationSpec = androidx.compose.animation.core.tween(200)),
        ) {
            OwnAnswerField(
                value = ownField?.text.orEmpty(),
                onValueChange = onOwnTextChange,
                onConfirm = onOwnConfirm,
                maxCharacters = HabitFormDraft.MAX_ANSWER_LENGTH,
                testTagState = TestTagState(testTagState.origin, "OwnAnswer"),
            )
        }
    }
}

@Composable
private fun TasksSection(
    tasks: List<TaskDraft>,
    color: ColorUI,
    onAddTaskClick: () -> Unit,
    onTaskClick: (String) -> Unit,
    testTagState: TestTagState,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.habit_easier_tasks_title),
                style = HabitTrackerTypography.subtitle1,
                color = HabitTrackerTokens.onSurface,
            )
            Text(
                text = stringResource(R.string.habit_easier_tasks_hint),
                style = HabitTrackerTypography.bodySmall,
                color = HabitTrackerTokens.onSurfaceVariant,
            )
        }
        tasks.forEachIndexed { index, task ->
            TaskRow(
                task = task,
                color = color,
                onClick = { onTaskClick(task.id) },
                testTagState = TestTagState(testTagState.origin, "Task").index(index),
            )
        }
        AddTaskButton(
            color = color,
            onClick = onAddTaskClick,
            testTagState = TestTagState(testTagState.origin, "AddTask"),
        )
    }
}

// A task of the form: the whole row is the touch area. The pencil opens the task too
@Composable
private fun TaskRow(
    task: TaskDraft,
    color: ColorUI,
    onClick: () -> Unit,
    testTagState: TestTagState,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .testTag(testTagState.origin + "Row")
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(HabitTrackerTokens.surfaceContainer)
            .clickable(onClick = onClick)
            .padding(12.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(color.tokens.container),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_clock_20dp),
                contentDescription = null,
                tint = color.tokens.onContainer,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.time.toLocalizedTime(),
                style = HabitTrackerTypography.caption,
                color = color.tokens.onContainer,
            )
            Text(
                text = task.name,
                style = HabitTrackerTypography.bodyLarge,
                color = HabitTrackerTokens.onSurface,
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_pencil_20dp),
            contentDescription = stringResource(R.string.a11y_edit_item, task.name),
            tint = HabitTrackerTokens.onSurfaceVariant,
        )
    }
}

// "Your plan" shows the answers that are filled in, one line each. It is hidden while no answer is selected
@Composable
private fun YourPlan(
    draft: HabitFormDraft,
    color: ColorUI,
    testTagState: TestTagState,
) {
    val hasAnswer = listOf(draft.preparation, draft.trigger, draft.twoMinuteVersion).any { it.selected != null }
    AnimatedVisibility(
        visible = hasAnswer,
        enter = expandVertically(animationSpec = androidx.compose.animation.core.tween(250)) +
            fadeIn(animationSpec = androidx.compose.animation.core.tween(250)),
        exit = shrinkVertically(animationSpec = androidx.compose.animation.core.tween(250)) +
            fadeOut(animationSpec = androidx.compose.animation.core.tween(250)),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .testTag(testTagState.origin)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(color.tokens.container.copy(alpha = PLAN_ALPHA))
                .padding(16.dp),
        ) {
            Text(
                text = stringResource(R.string.habit_easier_plan_title),
                style = HabitTrackerTypography.caption,
                color = color.tokens.onContainer,
            )
            Text(
                text = draft.name.trim() + draft.goal.trim().takeIf { it.isNotEmpty() }?.let { ", $it" }.orEmpty(),
                style = HabitTrackerTypography.bodyLarge,
                color = HabitTrackerTokens.onSurface,
            )
            draft.preparation.selected?.let { PlanLine(stringResource(R.string.habit_easier_plan_prep, it)) }
            draft.trigger.selected?.let { PlanLine(stringResource(R.string.habit_easier_plan_trigger, it)) }
            draft.time?.let { PlanLine(stringResource(R.string.habit_easier_plan_time, it.toLocalizedTime())) }
            draft.twoMinuteVersion.selected?.let {
                PlanLine(stringResource(R.string.habit_easier_plan_hard_days, it))
            }
        }
    }
}

@Composable
private fun PlanLine(text: String) {
    Text(
        text = text,
        style = HabitTrackerTypography.bodySmall,
        color = HabitTrackerTokens.onSurface,
    )
}

private const val PLAN_ALPHA = 0.5f

// The texts of the groups, read from the resources. Each group has its own night before and two minute answers
private fun SuggestionGroup.nightBeforeResource(): Int =
    when (this) {
        SuggestionGroup.WALKING -> R.array.suggestions_walking_night_before
        SuggestionGroup.MEDITATING -> R.array.suggestions_meditating_night_before
        SuggestionGroup.WATER -> R.array.suggestions_water_night_before
        SuggestionGroup.READING -> R.array.suggestions_reading_night_before
        SuggestionGroup.ANYTHING_ELSE -> R.array.suggestions_anything_else_night_before
    }

private fun SuggestionGroup.twoMinuteResource(): Int =
    when (this) {
        SuggestionGroup.WALKING -> R.array.suggestions_walking_two_minute
        SuggestionGroup.MEDITATING -> R.array.suggestions_meditating_two_minute
        SuggestionGroup.WATER -> R.array.suggestions_water_two_minute
        SuggestionGroup.READING -> R.array.suggestions_reading_two_minute
        SuggestionGroup.ANYTHING_ELSE -> R.array.suggestions_anything_else_two_minute
    }

//region --- Preview ---
@Preview
@Composable
private fun MakeItEasierStepNothingSelectedPreview() {
    HabitTrackerTheme {
        MakeItEasierStep(
            draft = Mocks.habitFormDraft_newFilled,
            isSaving = false,
            isSaveFailed = false,
            onAnswerClick = { _, _ -> },
            onWriteOwnClick = {},
            onOwnTextChange = {},
            onOwnConfirm = {},
            onAddTaskClick = {},
            onTaskClick = {},
            onSaveClick = {},
        )
    }
}

@Preview
@Composable
private fun MakeItEasierStepFilledPreview() {
    HabitTrackerTheme {
        MakeItEasierStep(
            draft = Mocks.habitFormDraft_easierFilled,
            isSaving = false,
            isSaveFailed = false,
            onAnswerClick = { _, _ -> },
            onWriteOwnClick = {},
            onOwnTextChange = {},
            onOwnConfirm = {},
            onAddTaskClick = {},
            onTaskClick = {},
            onSaveClick = {},
        )
    }
}

@Preview
@Composable
private fun MakeItEasierStepSaveFailedPreview() {
    HabitTrackerTheme {
        MakeItEasierStep(
            draft = Mocks.habitFormDraft_easierFilled,
            isSaving = false,
            isSaveFailed = true,
            onAnswerClick = { _, _ -> },
            onWriteOwnClick = {},
            onOwnTextChange = {},
            onOwnConfirm = {},
            onAddTaskClick = {},
            onTaskClick = {},
            onSaveClick = {},
        )
    }
}

@Preview
@Composable
private fun MakeItEasierStepSavingPreview() {
    HabitTrackerTheme {
        MakeItEasierStep(
            draft = Mocks.habitFormDraft_easierFilled,
            isSaving = true,
            isSaveFailed = false,
            onAnswerClick = { _, _ -> },
            onWriteOwnClick = {},
            onOwnTextChange = {},
            onOwnConfirm = {},
            onAddTaskClick = {},
            onTaskClick = {},
            onSaveClick = {},
        )
    }
}

@Preview
@Composable
private fun MakeItEasierStepDarkPreview() {
    HabitTrackerTheme(darkTheme = true) {
        MakeItEasierStep(
            draft = Mocks.habitFormDraft_easierFilled,
            isSaving = false,
            isSaveFailed = false,
            onAnswerClick = { _, _ -> },
            onWriteOwnClick = {},
            onOwnTextChange = {},
            onOwnConfirm = {},
            onAddTaskClick = {},
            onTaskClick = {},
            onSaveClick = {},
        )
    }
}
//endregion
