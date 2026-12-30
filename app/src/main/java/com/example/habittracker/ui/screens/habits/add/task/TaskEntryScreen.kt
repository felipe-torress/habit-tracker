package com.example.habittracker.ui.screens.habits.add.task

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.habittracker.R
import com.example.habittracker.ui.composables.dialogs.DialogCallbacks
import com.example.habittracker.ui.composables.dialogs.GenericDialog
import com.example.habittracker.ui.composables.input.HabitTrackerTextField
import com.example.habittracker.ui.composables.topbar.BackButton
import com.example.habittracker.ui.composables.topbar.TopBar
import com.example.habittracker.ui.screens.habits.add.task.composables.ConfirmTaskButton
import com.example.habittracker.ui.screens.habits.add.task.composables.DeleteTaskButton
import com.example.habittracker.ui.screens.habits.add.task.section.TimeSection
import com.example.habittracker.ui.screens.habits.form.HabitFormTasks
import com.example.habittracker.ui.screens.habits.model.TaskEntryUIData
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography
import com.example.habittracker.ui.utils.compose.ObserveEvents
import com.example.habittracker.ui.utils.previews.Mocks
import com.example.habittracker.ui.utils.testTags.TestTagState
import kotlinx.coroutines.launch
import java.time.LocalTime
import com.example.habittracker.ui.theme.HabitTrackerTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background

@Composable
fun TaskEntryRoute(
    viewModel: TaskEntryViewModel = hiltViewModel(),
    taskEntryFlow: TaskEntryFlow,
    navigateBack: () -> Unit,
    formTasks: HabitFormTasks? = null,
) {
    val taskEntryData by viewModel.taskEntryData.collectAsStateWithLifecycle()
    val isTimePickerVisible by viewModel.isTimePickerVisible.collectAsStateWithLifecycle()
    val isConfirmEnabled by viewModel.isConfirmEnabled.collectAsStateWithLifecycle()
    val isNameTooLong by viewModel.isNameTooLong.collectAsStateWithLifecycle()
    val isMissingVisible by viewModel.isMissingVisible.collectAsStateWithLifecycle()
    val isLeaveAsked by viewModel.isLeaveAsked.collectAsStateWithLifecycle()
    val isEditFlow by viewModel.isEditFlow.collectAsStateWithLifecycle()
    val isDialogVisible by viewModel.isDialogVisible.collectAsStateWithLifecycle()
    val dialogCallbacks by viewModel.dialogCallbacks.collectAsStateWithLifecycle()
    val dialogType by viewModel.dialogType.collectAsStateWithLifecycle()

    LaunchedEffect(taskEntryFlow) {
        viewModel.loadTask(taskEntryFlow, formTasks)
    }

    // Events wait in a queue, so none is lost while the screen is in the background
    ObserveEvents(events = viewModel.uiEvent) { event ->
        when (event) {
            TaskEntryViewModel.TaskEntryEvent.NavigateBack -> navigateBack()
        }
    }

    // The back of the phone asks only when something would be lost. Otherwise the system leaves at once
    BackHandler(enabled = isLeaveAsked) {
        viewModel.onCloseClick()
    }

    TaskEntryScreen(
        taskEntryData = taskEntryData,
        isEditFlow = isEditFlow,
        isTimePickerVisible = isTimePickerVisible,
        isDialogVisible = isDialogVisible,
        dialogType = dialogType,
        dialogCallbacks = dialogCallbacks,
        isConfirmEnabled = isConfirmEnabled,
        isNameTooLong = isNameTooLong,
        isMissingVisible = isMissingVisible,
        onCloseClick = viewModel::onCloseClick,
        updateTaskName = viewModel::updateName,
        onTimeClick = viewModel::onTimeClick,
        onTimePickerDismiss = viewModel::onTimePickerDismiss,
        onTimePickerConfirm = viewModel::onTimePickerConfirm,
        onConfirmTaskEntryClick = viewModel::onConfirmTaskEntryClick,
        onDeleteTaskClick = viewModel::onDeleteTaskClick,
    )
}

@Composable
fun TaskEntryScreen(
    taskEntryData: TaskEntryUIData,
    isEditFlow: Boolean,
    isTimePickerVisible: Boolean,
    isDialogVisible: Boolean,
    dialogType: TaskEntryDialogType,
    dialogCallbacks: DialogCallbacks,
    isConfirmEnabled: Boolean,
    isNameTooLong: Boolean,
    isMissingVisible: Boolean,
    onCloseClick: () -> Unit,
    updateTaskName: (String) -> Unit,
    onTimeClick: () -> Unit,
    onTimePickerDismiss: () -> Unit,
    onTimePickerConfirm: (time: LocalTime?) -> Unit,
    onConfirmTaskEntryClick: () -> Unit,
    onDeleteTaskClick: () -> Unit,
) {
    val testTagState = TestTagState("TaskEntryScreen")

    Scaffold(
        topBar = {
            // Only the arrow. The heading is in the content, as in the frames
            TopBar(
                title = "",
                hasNavigationIcon = true,
                navigationIcon = { onClick, _ -> BackButton(onClick = onClick) },
                onNavigationIconClick = onCloseClick,
                // The content starts under the arrow, as in the frame 4a, the same as the form
                expandedHeight = 52.dp,
            )
        },
    ) { paddingValues ->
        Content(
            taskEntryData = taskEntryData,
            updateTaskName = updateTaskName,
            isNameTooLong = isNameTooLong,
            testTagState = testTagState,
            onTimeClick = onTimeClick,
            isTimePickerVisible = isTimePickerVisible,
            onTimePickerConfirm = onTimePickerConfirm,
            onTimePickerDismiss = onTimePickerDismiss,
            isConfirmEnabled = isConfirmEnabled,
            isMissingVisible = isMissingVisible,
            isEditFlow = isEditFlow,
            onConfirmTaskEntryClick = onConfirmTaskEntryClick,
            onDeleteTaskClick = onDeleteTaskClick,
            modifier = Modifier.padding(paddingValues).consumeWindowInsets(paddingValues),
        )

        GenericDialog(
            isVisible = isDialogVisible,
            resources = dialogType.getDialogResources(dialogType),
            callbacks = dialogCallbacks,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Content(
    taskEntryData: TaskEntryUIData,
    updateTaskName: (String) -> Unit,
    isNameTooLong: Boolean,
    testTagState: TestTagState,
    onTimeClick: () -> Unit,
    isTimePickerVisible: Boolean,
    onTimePickerConfirm: (time: LocalTime?) -> Unit,
    onTimePickerDismiss: () -> Unit,
    isConfirmEnabled: Boolean,
    isMissingVisible: Boolean,
    isEditFlow: Boolean,
    onConfirmTaskEntryClick: () -> Unit,
    onDeleteTaskClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // The field in use is brought above the keyboard, inside the scrolling part
    val nameRequester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()

    // The content starts under the arrow, with 16 on the sides and at the bottom, as in the frame 4a
    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
    ) {
        // Everything that can grow with the font or the text scrolls. The groups are 28 apart, and the title, its
        // line and the field are 21 apart, as in the frame 4a
        Column(
            verticalArrangement = Arrangement.spacedBy(28.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(21.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = stringResource(
                            if (isEditFlow) {
                                R.string.task_entry_screen_toolbar_title_edit
                            } else {
                                R.string.task_entry_screen_toolbar_title_add
                            },
                        ),
                        style = HabitTrackerTypography.headline4,
                        color = HabitTrackerTokens.onSurface,
                    )

                    Text(
                        text = stringResource(R.string.task_form_same_days),
                        style = HabitTrackerTypography.bodySmall,
                        color = HabitTrackerTokens.onSurfaceVariant,
                    )
                }

                HabitTrackerTextField(
                    value = taskEntryData.name,
                    onValueChange = updateTaskName,
                    label = stringResource(id = R.string.habit_form_name_label),
                    placeholder = stringResource(id = R.string.habit_form_name_placeholder),
                    maxCharacters = TaskEntryUIData.MAX_NAME_LENGTH,
                    errorMessage = if (isNameTooLong) {
                        stringResource(R.string.habit_form_name_too_long, TaskEntryUIData.MAX_NAME_LENGTH)
                    } else {
                        null
                    },
                    testTagState = testTagState.type("TaskName"),
                    modifier = Modifier
                        .bringIntoViewRequester(nameRequester)
                        .onFocusChanged { focus ->
                            if (focus.hasFocus) scope.launch { nameRequester.bringIntoView() }
                        },
                )
            }

            TimeSection(
                time = taskEntryData.time,
                onClick = onTimeClick,
                isTimePickerVisible = isTimePickerVisible,
                onTimePickerConfirm = onTimePickerConfirm,
                onTimePickerDismiss = onTimePickerDismiss,
                testTagState = testTagState.type("TaskTime"),
            )
        }

        // The line and the buttons stay at the bottom of the screen
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (isMissingVisible) {
                Text(
                    text = stringResource(R.string.task_form_missing),
                    style = HabitTrackerTypography.bodySmall,
                    color = HabitTrackerTokens.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // The buttons are 12 apart, as in the frame 4c. The line above them is 16 away
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ConfirmTaskButton(
                    isConfirmEnabled = isConfirmEnabled,
                    isEditFlow = isEditFlow,
                    onConfirmClick = onConfirmTaskEntryClick,
                    testTagState = testTagState.section("ConfirmAddTaskSection"),
                )

                if (isEditFlow) {
                    DeleteTaskButton(
                        onClick = onDeleteTaskClick,
                        testTagState = testTagState,
                    )
                }
            }
        }
    }
}

//region --- Preview ---
private data class AddTaskScreenPreviewData(
    val taskEntryData: TaskEntryUIData = Mocks.taskEntryUIData_empty,
    val isTimePickerVisible: Boolean = false,
    val isEditFlow: Boolean = false,
)

private class AddTaskScreenPreviewParameterProvider : PreviewParameterProvider<AddTaskScreenPreviewData> {
    override val values = sequenceOf(
        // Initial state
        AddTaskScreenPreviewData(),

        // Data Added
        AddTaskScreenPreviewData(taskEntryData = Mocks.taskEntryUIData_1),

        // Edit Flow
        AddTaskScreenPreviewData(isEditFlow = true),
    )
}

@Preview
@Composable
private fun AddTaskScreenPreview(@PreviewParameter(AddTaskScreenPreviewParameterProvider::class) previewData: AddTaskScreenPreviewData) {
    val isConfirmEnabled = previewData.taskEntryData.isValidToSave()

    TaskEntryScreen(
        taskEntryData = previewData.taskEntryData,
        isEditFlow = previewData.isEditFlow,
        isTimePickerVisible = previewData.isTimePickerVisible,
        isConfirmEnabled = isConfirmEnabled,
        isNameTooLong = false,
        isMissingVisible = !previewData.isEditFlow && !previewData.taskEntryData.isValidToSave(),
        isDialogVisible = false,
        dialogType = TaskEntryDialogType.Confirmation.Delete,
        dialogCallbacks = DialogCallbacks.BasicDialog(),
        onCloseClick = {},
        updateTaskName = {},
        onTimeClick = {},
        onTimePickerDismiss = {},
        onTimePickerConfirm = {},
        onConfirmTaskEntryClick = {},
        onDeleteTaskClick = {},
    )
}
@Preview
@Composable
private fun TaskEntryContentPreview() {
    HabitTrackerTheme {
        val taskEntryData = Mocks.taskEntryUIData_1
        Box(modifier = Modifier.fillMaxSize().background(HabitTrackerTokens.surface)) {
            Content(
                taskEntryData = taskEntryData,
                updateTaskName = {},
                isNameTooLong = false,
                testTagState = TestTagState("TaskEntryContentPreview"),
                onTimeClick = {},
                isTimePickerVisible = false,
                onTimePickerConfirm = {},
                onTimePickerDismiss = {},
                isConfirmEnabled = taskEntryData.isValidToSave(),
                isMissingVisible = false,
                isEditFlow = true,
                onConfirmTaskEntryClick = {},
                onDeleteTaskClick = {},
            )
        }
    }
}
//endregion
