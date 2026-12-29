package com.example.habittracker.ui.screens.habits.form

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.HabitColor
import com.example.habittracker.ui.composables.dialogs.DialogCallbacks
import com.example.habittracker.ui.composables.dialogs.GenericDialog
import com.example.habittracker.ui.composables.dialogs.CommonDialogResources
import com.example.habittracker.ui.composables.loading.Loader
import com.example.habittracker.ui.composables.topbar.BackButton
import com.example.habittracker.ui.composables.topbar.TopBar
import com.example.habittracker.ui.screens.habits.add.task.TaskEntryFlow
import com.example.habittracker.ui.screens.habits.form.steps.MakeItEasierStep
import com.example.habittracker.ui.screens.habits.form.steps.NewHabitStep
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTypography
import com.example.habittracker.ui.utils.compose.ObserveEvents
import com.example.habittracker.ui.utils.previews.Mocks
import com.example.habittracker.R
import java.time.DayOfWeek
import java.time.LocalTime

@Composable
fun HabitFormRoute(
    viewModel: HabitFormViewModel = hiltViewModel(),
    navigateBack: () -> Unit,
    navigateToTaskEntry: (TaskEntryFlow) -> Unit,
) {
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val isContinueEnabled by viewModel.isContinueEnabled.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val isSaveFailed by viewModel.isSaveFailed.collectAsStateWithLifecycle()
    val isTimePickerVisible by viewModel.isTimePickerVisible.collectAsStateWithLifecycle()
    val isDiscardVisible by viewModel.isDiscardVisible.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Events wait in a queue, so none is lost while the screen is in the background
    ObserveEvents(events = viewModel.uiEvent) { event ->
        when (event) {
            HabitFormViewModel.HabitFormEvent.NavigateBack -> navigateBack()
            HabitFormViewModel.HabitFormEvent.NavigateToTaskEntryAdd -> navigateToTaskEntry(TaskEntryFlow.FormTask.Add)
            is HabitFormViewModel.HabitFormEvent.NavigateToTaskEntryEdit ->
                navigateToTaskEntry(TaskEntryFlow.FormTask.Edit(event.taskId))
        }
    }

    // Resumed means shown: no task screen covers the form, and none is on its way
    LifecycleResumeEffect(viewModel) {
        viewModel.onFormShown()
        onPauseOrDispose {}
    }

    // The back of the phone does what the arrow does: back a step, or leave, asking when something would be lost
    BackHandler { viewModel.onBackClick() }

    // Nothing of the draft is drawn, and nothing can be saved, until a saved habit is loaded
    when (uiState) {
        HabitFormUIState.Loading, HabitFormUIState.LoadFailed -> Loader()
        HabitFormUIState.Ready -> HabitFormScreen(
            draft = draft,
            isContinueEnabled = isContinueEnabled,
            isSaving = isSaving,
            isSaveFailed = isSaveFailed,
            isTimePickerVisible = isTimePickerVisible,
            isDiscardVisible = isDiscardVisible,
            onBackClick = viewModel::onBackClick,
            onNameChange = viewModel::updateName,
            onGoalChange = viewModel::updateGoal,
            onColorClick = viewModel::onColorClick,
            onDayClick = viewModel::onDayClick,
            onTimeClick = viewModel::onTimeClick,
            onTimePickerDismiss = viewModel::onTimePickerDismiss,
            onTimePickerConfirm = viewModel::onTimePickerConfirm,
            onContinueClick = viewModel::onContinueClick,
            onAnswerClick = viewModel::onAnswerClick,
            onWriteOwnClick = viewModel::onWriteOwnClick,
            onOwnTextChange = viewModel::onOwnTextChange,
            onOwnConfirm = viewModel::onOwnConfirm,
            onAddTaskClick = viewModel::onAddTaskClick,
            onTaskClick = viewModel::onTaskClick,
            onSaveClick = viewModel::onSaveClick,
            onDiscardConfirm = viewModel::onDiscardConfirm,
            onKeepEditingClick = viewModel::onKeepEditingClick,
        )
    }

    // The same dialog as the details: "OK" leaves the form
    GenericDialog(
        isVisible = uiState == HabitFormUIState.LoadFailed,
        resources = loadFailedDialogResources(),
        callbacks = DialogCallbacks.BasicDialog(
            onPositiveAction = viewModel::onLoadFailedConfirm,
            onDismiss = viewModel::onLoadFailedConfirm,
        ),
    )
}

@Composable
private fun loadFailedDialogResources() =
    CommonDialogResources.genericTryAgainDialog().copy(
        title = stringResource(R.string.habit_details_screen_load_habit_failed_dialog_title),
        description = stringResource(R.string.habit_details_screen_load_habit_failed_dialog_description),
    )

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HabitFormScreen(
    draft: HabitFormDraft,
    isContinueEnabled: Boolean,
    isSaving: Boolean,
    isSaveFailed: Boolean,
    isTimePickerVisible: Boolean,
    isDiscardVisible: Boolean,
    onBackClick: () -> Unit,
    onNameChange: (String) -> Unit,
    onGoalChange: (String) -> Unit,
    onColorClick: (HabitColor) -> Unit,
    onDayClick: (DayOfWeek) -> Unit,
    onTimeClick: () -> Unit,
    onTimePickerDismiss: () -> Unit,
    onTimePickerConfirm: (LocalTime) -> Unit,
    onContinueClick: () -> Unit,
    onAnswerClick: (HabitQuestion, String) -> Unit,
    onWriteOwnClick: (HabitQuestion) -> Unit,
    onOwnTextChange: (String) -> Unit,
    onOwnConfirm: () -> Unit,
    onAddTaskClick: () -> Unit,
    onTaskClick: (String) -> Unit,
    onSaveClick: () -> Unit,
    onDiscardConfirm: () -> Unit,
    onKeepEditingClick: () -> Unit,
) {
    // The large title is in the step. Once it has scrolled away, the small one shows in the top bar, as in the frame 3b
    var isLargeTitleVisible by remember { mutableStateOf(true) }
    val isKeyboardOpen = WindowInsets.isImeVisible
    val stepTitle = if (draft.step == HabitFormStep.NEW_HABIT) {
        stringResource(if (draft.isEdit) R.string.habit_form_title_edit else R.string.habit_form_title_new)
    } else {
        stringResource(R.string.habit_easier_title)
    }

    Scaffold(
        topBar = {
            TopBar(
                title = if (isLargeTitleVisible) "" else stepTitle,
                hasNavigationIcon = true,
                navigationIcon = { onClick, _ -> BackButton(onClick = onClick) },
                onNavigationIconClick = onBackClick,
                titleStyle = HabitTrackerTypography.subtitle1,
                // The content starts right under the arrow, as in the frames 2a and 3d
                expandedHeight = 52.dp,
            )
        },
    ) { paddingValues ->
        // The padding of the Scaffold has only the bars of the system. imePadding makes room for the keyboard, without
        // counting again the bar of navigation, which was already consumed
        AnimatedContent(
            targetState = draft.step,
            transitionSpec = {
                // Going forward the step comes from the right; going back it comes from the left, as the arrow goes
                val isForward = targetState.ordinal > initialState.ordinal
                val direction = if (isForward) 1 else -1
                slideInHorizontally(animationSpec = tween(300)) { direction * it } togetherWith
                    slideOutHorizontally(animationSpec = tween(300)) { -direction * it }
            },
            label = "HabitFormStep",
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .imePadding(),
        ) { step ->
            when (step) {
                HabitFormStep.NEW_HABIT -> NewHabitStep(
                    draft = draft,
                    isContinueEnabled = isContinueEnabled,
                    isTimePickerVisible = isTimePickerVisible,
                    isKeyboardOpen = isKeyboardOpen,
                    onNameChange = onNameChange,
                    onGoalChange = onGoalChange,
                    onColorClick = onColorClick,
                    onDayClick = onDayClick,
                    onTimeClick = onTimeClick,
                    onTimePickerDismiss = onTimePickerDismiss,
                    onTimePickerConfirm = onTimePickerConfirm,
                    onContinueClick = onContinueClick,
                    onTitleVisibilityChange = { isLargeTitleVisible = it },
                )

                HabitFormStep.MAKE_IT_EASIER -> MakeItEasierStep(
                    draft = draft,
                    isSaving = isSaving,
                    isSaveFailed = isSaveFailed,
                    isKeyboardOpen = isKeyboardOpen,
                    onAnswerClick = onAnswerClick,
                    onWriteOwnClick = onWriteOwnClick,
                    onOwnTextChange = onOwnTextChange,
                    onOwnConfirm = onOwnConfirm,
                    onAddTaskClick = onAddTaskClick,
                    onTaskClick = onTaskClick,
                    onSaveClick = onSaveClick,
                    onTitleVisibilityChange = { isLargeTitleVisible = it },
                )
            }
        }

        GenericDialog(
            isVisible = isDiscardVisible,
            resources = CommonDialogResources.discardDialog(),
            callbacks = DialogCallbacks.BasicDialog(
                onPositiveAction = onDiscardConfirm,
                onNegativeAction = onKeepEditingClick,
                onDismiss = onKeepEditingClick,
            ),
        )
    }
}

//region --- Preview ---
@Preview
@Composable
private fun HabitFormScreenPreview() {
    HabitTrackerTheme {
        HabitFormScreen(
            draft = Mocks.habitFormDraft_newFilled,
            isContinueEnabled = true,
            isSaving = false,
            isSaveFailed = false,
            isTimePickerVisible = false,
            isDiscardVisible = false,
            onBackClick = {},
            onNameChange = {},
            onGoalChange = {},
            onColorClick = {},
            onDayClick = {},
            onTimeClick = {},
            onTimePickerDismiss = {},
            onTimePickerConfirm = {},
            onContinueClick = {},
            onAnswerClick = { _, _ -> },
            onWriteOwnClick = {},
            onOwnTextChange = {},
            onOwnConfirm = {},
            onAddTaskClick = {},
            onTaskClick = {},
            onSaveClick = {},
            onDiscardConfirm = {},
            onKeepEditingClick = {},
        )
    }
}

// The three frames of an edit: 7a, the first step; 7b, a saved name too long once edited; 7c, the second step
@Preview
@Composable
private fun HabitFormScreenEditPreview() {
    HabitTrackerTheme {
        HabitFormScreen(
            draft = Mocks.habitFormDraft_edit,
            isContinueEnabled = true,
            isSaving = false,
            isSaveFailed = false,
            isTimePickerVisible = false,
            isDiscardVisible = false,
            onBackClick = {},
            onNameChange = {},
            onGoalChange = {},
            onColorClick = {},
            onDayClick = {},
            onTimeClick = {},
            onTimePickerDismiss = {},
            onTimePickerConfirm = {},
            onContinueClick = {},
            onAnswerClick = { _, _ -> },
            onWriteOwnClick = {},
            onOwnTextChange = {},
            onOwnConfirm = {},
            onAddTaskClick = {},
            onTaskClick = {},
            onSaveClick = {},
            onDiscardConfirm = {},
            onKeepEditingClick = {},
        )
    }
}

@Preview
@Composable
private fun HabitFormScreenEditNameTooLongPreview() {
    HabitTrackerTheme {
        HabitFormScreen(
            draft = Mocks.habitFormDraft_editNameTooLong,
            isContinueEnabled = false,
            isSaving = false,
            isSaveFailed = false,
            isTimePickerVisible = false,
            isDiscardVisible = false,
            onBackClick = {},
            onNameChange = {},
            onGoalChange = {},
            onColorClick = {},
            onDayClick = {},
            onTimeClick = {},
            onTimePickerDismiss = {},
            onTimePickerConfirm = {},
            onContinueClick = {},
            onAnswerClick = { _, _ -> },
            onWriteOwnClick = {},
            onOwnTextChange = {},
            onOwnConfirm = {},
            onAddTaskClick = {},
            onTaskClick = {},
            onSaveClick = {},
            onDiscardConfirm = {},
            onKeepEditingClick = {},
        )
    }
}

@Preview
@Composable
private fun HabitFormScreenEditSecondStepPreview() {
    HabitTrackerTheme {
        HabitFormScreen(
            draft = Mocks.habitFormDraft_editSecondStep,
            isContinueEnabled = true,
            isSaving = false,
            isSaveFailed = false,
            isTimePickerVisible = false,
            isDiscardVisible = false,
            onBackClick = {},
            onNameChange = {},
            onGoalChange = {},
            onColorClick = {},
            onDayClick = {},
            onTimeClick = {},
            onTimePickerDismiss = {},
            onTimePickerConfirm = {},
            onContinueClick = {},
            onAnswerClick = { _, _ -> },
            onWriteOwnClick = {},
            onOwnTextChange = {},
            onOwnConfirm = {},
            onAddTaskClick = {},
            onTaskClick = {},
            onSaveClick = {},
            onDiscardConfirm = {},
            onKeepEditingClick = {},
        )
    }
}
//endregion
