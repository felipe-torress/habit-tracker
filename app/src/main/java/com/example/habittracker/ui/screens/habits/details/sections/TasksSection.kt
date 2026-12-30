package com.example.habittracker.ui.screens.habits.details.sections

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.habittracker.R
import com.example.habittracker.ui.composables.buttons.AddTaskButton
import com.example.habittracker.ui.composables.rows.StepRow
import com.example.habittracker.ui.composables.rows.StepRowGroup
import com.example.habittracker.ui.screens.habits.details.composables.DetailsSection
import com.example.habittracker.ui.screens.habits.model.ColorUI
import com.example.habittracker.ui.screens.habits.model.HabitTaskUIData
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography
import com.example.habittracker.ui.utils.datetime.toLocalizedTime
import com.example.habittracker.ui.utils.previews.Mocks
import com.example.habittracker.ui.utils.testTags.TestTagState

/**
 * "Tasks": one row for each task, with its time as the label. A tap anywhere on the row opens it.
 * With no tasks, a line says so. "Add task" is always below them, 8 dp under the last one.
 */
@Composable
fun TasksSection(
    tasks: List<HabitTaskUIData>,
    color: ColorUI,
    onEditTaskClick: (taskId: String) -> Unit,
    onAddTask: () -> Unit,
    testTagState: TestTagState,
) {
    DetailsSection(R.string.habit_easier_tasks_title) {
        if (tasks.isEmpty()) {
            Text(
                text = stringResource(R.string.habit_details_tasks_empty),
                style = HabitTrackerTypography.bodySmall,
                color = HabitTrackerTokens.onSurfaceVariant,
                modifier = Modifier.padding(start = 24.dp, top = 8.dp, end = 24.dp),
            )
        } else {
            StepRowGroup(modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp)) {
                tasks.forEachIndexed { index, task ->
                    StepRow(
                        iconResId = R.drawable.ic_clock_20dp,
                        label = task.time.toLocalizedTime(),
                        text = task.name,
                        color = color,
                        testTagState = testTagState.index(index),
                        onClick = { onEditTaskClick(task.id) },
                    )
                }
            }
        }

        AddTaskButton(
            color = color,
            onClick = onAddTask,
            testTagState = testTagState.action("AddTask"),
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp),
        )
    }
}

//region --- Preview ---
@Preview
@Composable
private fun TasksSectionPreview() {
    HabitTrackerTheme {
        Column(modifier = Modifier.fillMaxWidth().background(HabitTrackerTokens.surface)) {
            TasksSection(
                tasks = Mocks.habitUIData_1.tasks,
                color = Mocks.habitUIData_1.color,
                onEditTaskClick = {},
                onAddTask = {},
                testTagState = TestTagState("TasksSectionPreview"),
            )
            TasksSection(
                tasks = emptyList(),
                color = ColorUI.GREEN,
                onEditTaskClick = {},
                onAddTask = {},
                testTagState = TestTagState("TasksSectionEmptyPreview"),
            )
        }
    }
}
//endregion
