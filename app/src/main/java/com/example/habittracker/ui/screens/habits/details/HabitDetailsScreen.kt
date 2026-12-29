package com.example.habittracker.ui.screens.habits.details

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.habittracker.R
import com.example.habittracker.ui.composables.buttons.NegativeButton
import com.example.habittracker.ui.composables.dialogs.DialogCallbacks
import com.example.habittracker.ui.composables.dialogs.GenericDialog
import com.example.habittracker.ui.composables.loading.Loader
import com.example.habittracker.ui.composables.topbar.GradientTopBar
import com.example.habittracker.ui.screens.habits.add.task.TaskEntryFlow
import com.example.habittracker.ui.screens.habits.details.HabitDetailsDialogType.Companion.getDialogResources
import com.example.habittracker.ui.screens.habits.details.composables.GRADIENT_HEIGHT
import com.example.habittracker.ui.screens.habits.details.composables.Header
import com.example.habittracker.ui.screens.habits.details.sections.AnswersSection
import com.example.habittracker.ui.screens.habits.details.sections.TasksSection
import com.example.habittracker.ui.screens.habits.model.HabitUIData
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.utils.compose.ObserveEvents
import com.example.habittracker.ui.utils.previews.Mocks
import com.example.habittracker.ui.utils.testTags.TestTagState
import com.example.habittracker.ui.theme.HabitTrackerTheme
import androidx.compose.foundation.background

// The bar of the screen, which the header of the details goes under
private val TOP_BAR_HEIGHT = 64.dp

@Composable
fun HabitDetailsRoute(
    viewModel: HabitDetailsViewModel = hiltViewModel(),
    habitId: String,
    navigateBack: () -> Unit,
    navigateToTaskEntry: (taskEntryFlow: TaskEntryFlow) -> Unit,
    navigateToHabitForm: (habitId: String) -> Unit,
) {
    val habitUIState by viewModel.habitUIState.collectAsStateWithLifecycle()
    val isDialogVisible by viewModel.isDialogVisible.collectAsStateWithLifecycle()
    val dialogType by viewModel.dialogType.collectAsStateWithLifecycle()
    val dialogCallbacks by viewModel.dialogCallbacks.collectAsStateWithLifecycle()

    // Refresh the habit data whenever the screen initializes
    LaunchedEffect(habitId) {
        viewModel.refreshHabit(habitId)
    }

    ObserveEvents(events = viewModel.uiEvents.flow) { event ->
        when (event) {
            HabitDetailsViewModel.HabitDetailsEvent.NavigateBack -> navigateBack()
            is HabitDetailsViewModel.HabitDetailsEvent.NavigateToTaskEntry -> navigateToTaskEntry(event.taskEntryFlow)
            is HabitDetailsViewModel.HabitDetailsEvent.NavigateToHabitForm -> navigateToHabitForm(event.habitId)
        }
    }

    HabitDetailsScreen(
        habitUIState = habitUIState,
        isDialogVisible = isDialogVisible,
        dialogType = dialogType,
        dialogCallbacks = dialogCallbacks,
        onCloseClick = viewModel::onCloseClick,
        onDeleteClick = viewModel::onDeleteClick,
        onEditTaskClick = viewModel::onEditTaskClick,
        onEditClick = viewModel::onEditClick,
        onAddTask = viewModel::onAddTask,
    )
}

@Composable
fun HabitDetailsScreen(
    habitUIState: HabitDetailsUIState,
    isDialogVisible: Boolean,
    dialogType: HabitDetailsDialogType,
    dialogCallbacks: DialogCallbacks,
    onCloseClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onAddTask: () -> Unit,
    onEditTaskClick: (taskId: String) -> Unit,
    onEditClick: () -> Unit,
) {
    val testTagState = TestTagState("HabitDetailsScreen")

    AnimatedContent(
        targetState = habitUIState,
        label = "HabitDetailsScreen",
        modifier = Modifier.fillMaxSize()
    ) { state ->
        when (state) {
            HabitDetailsUIState.Failure -> Box(modifier = Modifier.fillMaxSize())
            HabitDetailsUIState.Loading -> Loader()
            is HabitDetailsUIState.Success -> {
                SuccessContent(
                    habit = state.habit,
                    onCloseClick = onCloseClick,
                    testTagState = testTagState,
                    onDeleteClick = onDeleteClick,
                    onEditTaskClick = onEditTaskClick,
                    onEditClick = onEditClick,
                    onAddTask = onAddTask,
                )
            }
        }
    }

    Dialogs(
        isDialogVisible = isDialogVisible,
        dialogType = dialogType,
        dialogCallbacks = dialogCallbacks,
    )
}

@Composable
private fun Dialogs(
    isDialogVisible: Boolean,
    dialogType: HabitDetailsDialogType,
    dialogCallbacks: DialogCallbacks,
) {
    val resources = getDialogResources(dialogType)
    when (dialogType) {
        is HabitDetailsDialogType.BasicDialog -> {
            GenericDialog(
                isVisible = isDialogVisible,
                resources = resources,
                callbacks = dialogCallbacks,
            )
        }

    }
}

@Composable
fun SuccessContent(
    habit: HabitUIData,
    onCloseClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onEditTaskClick: (taskId: String) -> Unit,
    onAddTask: () -> Unit,
    onEditClick: () -> Unit,
    testTagState: TestTagState,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    // The content starts at the top of the screen, so the gradient is behind the status bar
    val statusBarPx = WindowInsets.statusBars.getTop(density)
    val topBarPx = with(density) { TOP_BAR_HEIGHT.toPx() }
    val gradientPx = with(density) { GRADIENT_HEIGHT.toPx() }

    val scrollState = rememberScrollState()
    // The gradient is behind the status bar, and behind the bar of the screen, while it still reaches them
    val isBehindStatusBar by remember(gradientPx, statusBarPx) {
        derivedStateOf { scrollState.value < gradientPx - statusBarPx }
    }
    val isBehindTopBar by remember(gradientPx, statusBarPx, topBarPx) {
        derivedStateOf { scrollState.value < gradientPx - statusBarPx - topBarPx }
    }

    StatusBarIcons(isOverGradient = isBehindStatusBar)

    val barContentColor = if (isBehindTopBar) Color.White else HabitTrackerTokens.onSurface

    Box(modifier = modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val minHeight = maxHeight

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
            ) {
                // At least the height of the screen, so that "Delete habit" sits at the bottom when the content is short
                Column(
                    modifier = Modifier.heightIn(min = minHeight),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Header(
                            name = habit.name,
                            time = habit.time,
                            daysOfWeek = habit.daysOfWeek,
                            color = habit.color,
                            testTagState = testTagState,
                        )

                        AnswersSection(
                            habit = habit,
                            testTagState = testTagState,
                        )

                        TasksSection(
                            tasks = habit.tasks,
                            color = habit.color,
                            onEditTaskClick = onEditTaskClick,
                            onAddTask = onAddTask,
                            testTagState = testTagState,
                        )
                    }

                    DeleteButton(
                        onClick = onDeleteClick,
                        testTagState = testTagState,
                    )
                }
            }
        }

        GradientTopBar(
            title = "",
            isOverGradient = isBehindTopBar,
            hasNavigationIcon = true,
            onNavigationIconClick = onCloseClick,
            hasActionButton = true,
            onActionButtonClick = onEditClick,
            actionButton = { onClick ->
                IconButton(
                    onClick = onClick,
                    modifier = Modifier.testTag("${testTagState.origin}EditButton"),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_pencil_24dp),
                        contentDescription = stringResource(R.string.habit_form_title_edit),
                        tint = barContentColor,
                        modifier = Modifier.size(24.dp),
                    )
                }
            },
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}

/**
 * The icons of the status bar are white while the header is behind them, and follow the theme once it
 * has scrolled away. They go back to the theme when the screen is left.
 */
@Composable
private fun StatusBarIcons(isOverGradient: Boolean) {
    val view = LocalView.current
    val isDarkTheme = isSystemInDarkTheme()

    DisposableEffect(view, isOverGradient, isDarkTheme) {
        val controller = view.context.findActivity()?.let { WindowCompat.getInsetsController(it.window, view) }
        controller?.isAppearanceLightStatusBars = !isOverGradient && !isDarkTheme
        onDispose {
            controller?.isAppearanceLightStatusBars = !isDarkTheme
        }
    }
}

private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

@Composable
private fun DeleteButton(
    onClick: () -> Unit,
    testTagState: TestTagState,
) {
    NegativeButton(
        onClick = onClick,
        title = stringResource(R.string.habit_details_screen_delete_button_title),
        iconResId = R.drawable.ic_trash_24dp,
        testTagState = testTagState.action("Delete"),
        modifier = Modifier.padding(start = 16.dp, top = 32.dp, end = 16.dp, bottom = 16.dp),
    )
}

//region --- Preview ---
private data class HabitDetailsScreenPreviewData(
    val habitUIState: HabitDetailsUIState = HabitDetailsUIState.Loading,
)

private class HabitDetailsScreenPreviewParameterProvider : PreviewParameterProvider<HabitDetailsScreenPreviewData> {
    override val values = sequenceOf(
        // Initial State - Loading
        HabitDetailsScreenPreviewData(),

        // Success State - Blue
        HabitDetailsScreenPreviewData(
            habitUIState = HabitDetailsUIState.Success(
                habit = Mocks.habitUIData_1
            )
        ),

        // Success State - Purple
        HabitDetailsScreenPreviewData(
            habitUIState = HabitDetailsUIState.Success(
                habit = Mocks.habitUIData_purple
            )
        ),

        // Success State - Green
        HabitDetailsScreenPreviewData(
            habitUIState = HabitDetailsUIState.Success(
                habit = Mocks.habitUIData_green
            )
        ),
    )
}

@Preview
@Composable
private fun HabitDetailsScreenPreview(@PreviewParameter(HabitDetailsScreenPreviewParameterProvider::class) previewData: HabitDetailsScreenPreviewData) {
    HabitDetailsScreen(
        habitUIState = previewData.habitUIState,
        isDialogVisible = false,
        dialogType = HabitDetailsDialogType.BasicDialog.DeleteHabit,
        dialogCallbacks = DialogCallbacks.BasicDialog(),
        onCloseClick = {},
        onDeleteClick = {},
        onEditTaskClick = {},
        onEditClick = {},
        onAddTask = {},
    )
}
@Preview
@Composable
private fun SuccessContentPreview() {
    HabitTrackerTheme {
        SuccessContent(
            habit = Mocks.habitUIData_withAnswers,
            onCloseClick = {},
            onDeleteClick = {},
            onEditTaskClick = {},
            onAddTask = {},
            onEditClick = {},
            testTagState = TestTagState("SuccessContentPreview"),
        )
    }
}

@Preview
@Composable
private fun DialogsPreview() {
    HabitTrackerTheme {
        Dialogs(
            isDialogVisible = true,
            dialogType = HabitDetailsDialogType.BasicDialog.DeleteHabit,
            dialogCallbacks = DialogCallbacks.BasicDialog(),
        )
    }
}

@Preview
@Composable
private fun DeleteButtonPreview() {
    HabitTrackerTheme {
        Box(modifier = Modifier.background(HabitTrackerTokens.surface)) {
            DeleteButton(onClick = {}, testTagState = TestTagState("DeleteButtonPreview"))
        }
    }
}
//endregion
