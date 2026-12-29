package com.example.habittracker.ui.screens.habits.form.steps

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habittracker.R
import com.example.habittracker.ui.composables.buttons.AddTaskButton
import com.example.habittracker.ui.composables.buttons.PrimaryButton
import com.example.habittracker.ui.composables.input.OwnAnswerField
import com.example.habittracker.ui.composables.messages.SaveFailedMessage
import com.example.habittracker.ui.composables.options.OptionChip
import com.example.habittracker.ui.composables.options.OptionGroup
import com.example.habittracker.ui.composables.options.WriteYourOwnChip
import com.example.habittracker.ui.composables.rows.StepRow
import com.example.habittracker.ui.composables.rows.StepRowGroup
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
import com.example.habittracker.ui.utils.compose.ignoreTouchPadding
import com.example.habittracker.ui.utils.compose.keepInViewWhileFocused
import com.example.habittracker.ui.utils.datetime.daysLabelText
import com.example.habittracker.ui.utils.datetime.toLocalizedTime
import com.example.habittracker.ui.utils.previews.Mocks
import com.example.habittracker.ui.utils.testTags.TestTagState

// The second step: the answers that make the habit easier, the tasks, "Your plan" and the save.
// The spacing comes from the frames 3b, 3d and 3e: 26 between the groups, 22 under the title, 10 between a question
// and its options (12 under a hint), 24 above the message or the button. While the keyboard is open, the button is
// hidden, as on the first step.
@Composable
fun MakeItEasierStep(
    draft: HabitFormDraft,
    isSaving: Boolean,
    isSaveFailed: Boolean,
    isKeyboardOpen: Boolean,
    onAnswerClick: (HabitQuestion, String) -> Unit,
    onWriteOwnClick: (HabitQuestion) -> Unit,
    onOwnTextChange: (String) -> Unit,
    onOwnConfirm: () -> Unit,
    onAddTaskClick: () -> Unit,
    onTaskClick: (String) -> Unit,
    onSaveClick: () -> Unit,
    onTitleVisibilityChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
) {
    val testTagState = TestTagState("MakeItEasy")
    val color = draft.color.toColorUI()
    val group = suggestionGroupFor(draft.name, suggestionWords())
    val nightBefore = stringArrayResource(group.nightBeforeResource()).toList()
    val twoMinute = stringArrayResource(group.twoMinuteResource()).toList()
    val triggers = stringArrayResource(R.array.suggestions_trigger).toList()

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
            verticalArrangement = Arrangement.spacedBy(26.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = stringResource(R.string.habit_easier_title),
                        style = HabitTrackerTypography.headline4,
                        color = HabitTrackerTokens.onSurface,
                        modifier = Modifier.onSizeChanged { titleHeightPx = it.height },
                    )
                    Text(
                        text = listOf(
                            draft.name.trim(),
                            draft.days.daysLabelText(),
                            draft.time?.toLocalizedTime().orEmpty(),
                        ).filter { it.isNotEmpty() }.joinToString(" · "),
                        style = HabitTrackerTypography.bodySmall.copy(lineHeight = 20.sp),
                        color = HabitTrackerTokens.onSurfaceVariant,
                    )
                }
                AnswerQuestion(
                    question = HabitQuestion.PREPARATION,
                    title = stringResource(R.string.habit_easier_prep_question),
                    hint = null,
                    selected = draft.preparation.selected,
                    options = nightBefore.withOwnAnswer(draft.preparation),
                    ownField = draft.ownField,
                    color = color,
                    onAnswerClick = onAnswerClick,
                    onWriteOwnClick = onWriteOwnClick,
                    onOwnTextChange = onOwnTextChange,
                    onOwnConfirm = onOwnConfirm,
                    testTagState = TestTagState(testTagState.origin, "Preparation"),
                )
            }

            AnswerQuestion(
                question = HabitQuestion.TRIGGER,
                title = stringResource(R.string.habit_easier_trigger_question),
                hint = null,
                selected = draft.trigger.selected,
                options = triggers.withOwnAnswer(draft.trigger),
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
                options = twoMinute.withOwnAnswer(draft.twoMinuteVersion),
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
            modifier = Modifier.padding(top = 24.dp),
        )
        if (!isKeyboardOpen) {
            PrimaryButton(
                onClick = onSaveClick,
                text = stringResource(R.string.habit_easier_save),
                enabled = !isSaving,
                testTagState = TestTagState(testTagState.origin, "Save"),
                modifier = Modifier.padding(top = if (isSaveFailed) 16.dp else 24.dp, bottom = 16.dp),
            )
        }
    }
}

// One question with its options. The field for the person's own answer opens under the options, with the keyboard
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
    val focusRequester = remember { FocusRequester() }
    Column(verticalArrangement = Arrangement.spacedBy(if (hint == null) 10.dp else 12.dp)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(top = if (hint == null) 0.dp else 2.dp),
        ) {
            Text(
                text = title,
                style = HabitTrackerTypography.subtitle1.copy(lineHeight = 22.sp),
                color = HabitTrackerTokens.onSurface,
            )
            hint?.let {
                Text(
                    text = it,
                    style = HabitTrackerTypography.bodySmall.copy(lineHeight = 20.sp),
                    color = HabitTrackerTokens.onSurfaceVariant,
                )
            }
        }
        // Each option has a touch area of 48 around a chip of 36
        OptionGroup(modifier = Modifier.ignoreTouchPadding(vertical = 6.dp)) {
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
            enter = expandVertically(animationSpec = tween(200)) + fadeIn(animationSpec = tween(200)),
            exit = shrinkVertically(animationSpec = tween(200)) + fadeOut(animationSpec = tween(200)),
        ) {
            // The focus is asked once for each opening. Saved with the screen, so a theme change does not take it again
            var isFocusRequested by rememberSaveable(question.name) { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                if (!isFocusRequested) {
                    focusRequester.requestFocus()
                    isFocusRequested = true
                }
            }
            OwnAnswerField(
                value = ownField?.text.orEmpty(),
                onValueChange = onOwnTextChange,
                onConfirm = onOwnConfirm,
                maxCharacters = HabitFormDraft.MAX_ANSWER_LENGTH,
                testTagState = TestTagState(testTagState.origin, "OwnAnswer"),
                focusRequester = focusRequester,
                // The field opens while it takes the focus, so it is brought into view again when it is open
                modifier = Modifier.keepInViewWhileFocused(isSettled = transition.currentState == EnterExitState.Visible),
            )
        }
    }
}

// The tasks of the form, in the same group as the details. Tapping one opens it to change it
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
                style = HabitTrackerTypography.bodySmall.copy(lineHeight = 20.sp),
                color = HabitTrackerTokens.onSurfaceVariant,
            )
        }
        if (tasks.isNotEmpty()) {
            StepRowGroup {
                tasks.forEachIndexed { index, task ->
                    StepRow(
                        iconResId = R.drawable.ic_clock_20dp,
                        label = task.time.toLocalizedTime(),
                        text = task.name,
                        color = color,
                        testTagState = TestTagState(testTagState.origin, "Task").index(index),
                        onClick = { onTaskClick(task.id) },
                    )
                }
            }
        }
        AddTaskButton(
            color = color,
            onClick = onAddTaskClick,
            testTagState = TestTagState(testTagState.origin, "AddTask"),
        )
    }
}

// "Your plan": one line for each thing filled in. The label of each line has the color of the habit, the value
// the text color. Each line that appears does so in 250 ms
@Composable
private fun YourPlan(
    draft: HabitFormDraft,
    color: ColorUI,
    testTagState: TestTagState,
) {
    val hasAnswer = listOf(draft.preparation, draft.trigger, draft.twoMinuteVersion).any { it.selected != null }
    AnimatedVisibility(
        visible = hasAnswer,
        enter = expandVertically(animationSpec = tween(250)) + fadeIn(animationSpec = tween(250)),
        exit = shrinkVertically(animationSpec = tween(250)) + fadeOut(animationSpec = tween(250)),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .testTag(testTagState.origin)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(color.tokens.surface)
                .padding(16.dp),
        ) {
            Text(
                text = stringResource(R.string.habit_easier_plan_title),
                style = HabitTrackerTypography.caption.copy(lineHeight = 17.sp),
                color = color.tokens.onContainer,
            )
            Text(
                text = draft.name.trim() + draft.goal.trim().takeIf { it.isNotEmpty() }?.let { ", $it" }.orEmpty(),
                style = HabitTrackerTypography.bodyLarge.copy(lineHeight = 22.sp),
                color = HabitTrackerTokens.onSurface,
            )
            PlanLine(
                visible = draft.preparation.selected != null,
                prefix = stringResource(R.string.habit_easier_plan_prep, ""),
                value = draft.preparation.selected.orEmpty(),
                color = color,
            )
            PlanLine(
                visible = draft.trigger.selected != null,
                prefix = stringResource(R.string.habit_easier_plan_trigger, ""),
                value = draft.trigger.selected.orEmpty(),
                color = color,
            )
            PlanLine(
                visible = draft.time != null,
                prefix = stringResource(R.string.habit_easier_plan_time, ""),
                value = draft.time?.toLocalizedTime().orEmpty(),
                color = color,
            )
            PlanLine(
                visible = draft.twoMinuteVersion.selected != null,
                prefix = stringResource(R.string.habit_easier_plan_hard_days, ""),
                value = draft.twoMinuteVersion.selected.orEmpty(),
                color = color,
            )
        }
    }
}

// One line of the plan. The prefix is the text before the value, in the color of the habit
@Composable
private fun PlanLine(
    visible: Boolean,
    prefix: String,
    value: String,
    color: ColorUI,
) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(animationSpec = tween(250)) + fadeIn(animationSpec = tween(250)),
        exit = shrinkVertically(animationSpec = tween(250)) + fadeOut(animationSpec = tween(250)),
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = color.tokens.onContainer)) { append(prefix) }
                withStyle(SpanStyle(color = HabitTrackerTokens.onSurface)) { append(value) }
            },
            style = HabitTrackerTypography.bodySmall.copy(lineHeight = 20.sp),
        )
    }
}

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
            isKeyboardOpen = false,
            onAnswerClick = { _, _ -> },
            onWriteOwnClick = {},
            onOwnTextChange = {},
            onOwnConfirm = {},
            onAddTaskClick = {},
            onTaskClick = {},
            onSaveClick = {},
            onTitleVisibilityChange = {},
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
            isKeyboardOpen = false,
            onAnswerClick = { _, _ -> },
            onWriteOwnClick = {},
            onOwnTextChange = {},
            onOwnConfirm = {},
            onAddTaskClick = {},
            onTaskClick = {},
            onSaveClick = {},
            onTitleVisibilityChange = {},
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
            isKeyboardOpen = false,
            onAnswerClick = { _, _ -> },
            onWriteOwnClick = {},
            onOwnTextChange = {},
            onOwnConfirm = {},
            onAddTaskClick = {},
            onTaskClick = {},
            onSaveClick = {},
            onTitleVisibilityChange = {},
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
            isKeyboardOpen = false,
            onAnswerClick = { _, _ -> },
            onWriteOwnClick = {},
            onOwnTextChange = {},
            onOwnConfirm = {},
            onAddTaskClick = {},
            onTaskClick = {},
            onSaveClick = {},
            onTitleVisibilityChange = {},
        )
    }
}

@Preview
@Composable
private fun MakeItEasierStepKeyboardOpenPreview() {
    HabitTrackerTheme {
        MakeItEasierStep(
            draft = Mocks.habitFormDraft_easierFilled,
            isSaving = false,
            isSaveFailed = false,
            isKeyboardOpen = true,
            onAnswerClick = { _, _ -> },
            onWriteOwnClick = {},
            onOwnTextChange = {},
            onOwnConfirm = {},
            onAddTaskClick = {},
            onTaskClick = {},
            onSaveClick = {},
            onTitleVisibilityChange = {},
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
            isKeyboardOpen = false,
            onAnswerClick = { _, _ -> },
            onWriteOwnClick = {},
            onOwnTextChange = {},
            onOwnConfirm = {},
            onAddTaskClick = {},
            onTaskClick = {},
            onSaveClick = {},
            onTitleVisibilityChange = {},
        )
    }
}

@Preview
@Composable
private fun AnswerQuestionPreview() {
    HabitTrackerTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            AnswerQuestion(
                question = HabitQuestion.TRIGGER,
                title = stringResource(R.string.habit_easier_trigger_question),
                hint = null,
                selected = "Wake up",
                options = listOf("Brush my teeth", "Have coffee", "Wake up"),
                ownField = OwnAnswerEdit(question = HabitQuestion.TRIGGER, text = "Feed the cat"),
                color = ColorUI.BLUE,
                onAnswerClick = { _, _ -> },
                onWriteOwnClick = {},
                onOwnTextChange = {},
                onOwnConfirm = {},
                testTagState = TestTagState("Preview"),
            )
        }
    }
}

@Preview
@Composable
private fun TasksSectionPreview() {
    HabitTrackerTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            TasksSection(
                tasks = Mocks.habitFormDraft_easierFilled.tasks,
                color = ColorUI.BLUE,
                onAddTaskClick = {},
                onTaskClick = {},
                testTagState = TestTagState("Preview"),
            )
        }
    }
}

@Preview
@Composable
private fun YourPlanPreview() {
    HabitTrackerTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            YourPlan(
                draft = Mocks.habitFormDraft_easierFilled,
                color = ColorUI.BLUE,
                testTagState = TestTagState("Preview"),
            )
        }
    }
}

@Preview
@Composable
private fun PlanLinePreview() {
    HabitTrackerTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            PlanLine(visible = true, prefix = "After: ", value = "Feed the cat", color = ColorUI.BLUE)
        }
    }
}
//endregion
