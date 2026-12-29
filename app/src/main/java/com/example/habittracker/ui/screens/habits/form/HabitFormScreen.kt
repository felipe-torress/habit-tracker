package com.example.habittracker.ui.screens.habits.form

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.HabitColor
import com.example.habittracker.ui.composables.dialogs.DialogCallbacks
import com.example.habittracker.ui.composables.dialogs.GenericDialog
import com.example.habittracker.ui.composables.dialogs.CommonDialogResources
import com.example.habittracker.ui.composables.topbar.BackButton
import com.example.habittracker.ui.composables.topbar.TopBar
import com.example.habittracker.ui.screens.habits.add.task.TaskEntryFlow
import com.example.habittracker.ui.screens.habits.form.steps.MakeItEasierStep
import com.example.habittracker.ui.screens.habits.form.steps.NewHabitStep
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.utils.compose.ObserveEvents
import com.example.habittracker.ui.utils.previews.Mocks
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

    // Events wait in a queue, so none is lost while the screen is in the background
    ObserveEvents(events = viewModel.uiEvent) { event ->
        when (event) {
            HabitFormViewModel.HabitFormEvent.NavigateBack -> navigateBack()
            HabitFormViewModel.HabitFormEvent.NavigateToTaskEntryAdd -> navigateToTaskEntry(TaskEntryFlow.FormTask.Add)
            is HabitFormViewModel.HabitFormEvent.NavigateToTaskEntryEdit ->
                navigateToTaskEntry(TaskEntryFlow.FormTask.Edit(event.taskId))
        }
    }

    // The back of the phone does what the arrow does: back a step, or leave, asking when something would be lost
    BackHandler { viewModel.onBackClick() }

    HabitFormScreen(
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
    Scaffold(
        topBar = {
            // Only the arrow. The title is in the content, as in the frames
            TopBar(
                title = "",
                hasNavigationIcon = true,
                navigationIcon = { onClick, _ -> BackButton(onClick = onClick) },
                onNavigationIconClick = onBackClick,
            )
        },
    ) { paddingValues ->
        // The two steps slide one over the other, 300 ms
        AnimatedContent(
            targetState = draft.step,
            transitionSpec = {
                slideInHorizontally(animationSpec = tween(300)) { it } togetherWith
                    slideOutHorizontally(animationSpec = tween(300)) { -it }
            },
            label = "HabitFormStep",
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) { step ->
            when (step) {
                HabitFormStep.NEW_HABIT -> NewHabitStep(
                    draft = draft,
                    isContinueEnabled = isContinueEnabled,
                    isTimePickerVisible = isTimePickerVisible,
                    onNameChange = onNameChange,
                    onGoalChange = onGoalChange,
                    onColorClick = onColorClick,
                    onDayClick = onDayClick,
                    onTimeClick = onTimeClick,
                    onTimePickerDismiss = onTimePickerDismiss,
                    onTimePickerConfirm = onTimePickerConfirm,
                    onContinueClick = onContinueClick,
                )

                HabitFormStep.MAKE_IT_EASIER -> MakeItEasierStep(
                    draft = draft,
                    isSaving = isSaving,
                    isSaveFailed = isSaveFailed,
                    onAnswerClick = onAnswerClick,
                    onWriteOwnClick = onWriteOwnClick,
                    onOwnTextChange = onOwnTextChange,
                    onOwnConfirm = onOwnConfirm,
                    onAddTaskClick = onAddTaskClick,
                    onTaskClick = onTaskClick,
                    onSaveClick = onSaveClick,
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
//endregion
