package com.example.habittracker.ui.utils.previews

import com.example.data.model.HabitColor
import com.example.habittracker.ui.screens.habits.form.HabitAnswer
import com.example.habittracker.ui.screens.habits.form.HabitFormDraft
import com.example.habittracker.ui.screens.habits.form.HabitFormStep
import com.example.habittracker.ui.screens.habits.form.HabitQuestion
import com.example.habittracker.ui.screens.habits.form.OwnAnswerEdit
import com.example.habittracker.ui.screens.habits.form.TaskDraft
import com.example.habittracker.ui.screens.habits.model.ColorUI
import com.example.habittracker.ui.screens.habits.model.HabitTaskUIData
import com.example.habittracker.ui.screens.habits.model.HabitUIData
import com.example.habittracker.ui.screens.habits.model.TaskEntryUIData
import java.time.DayOfWeek
import java.util.UUID

object Mocks {
    //region --- HabitTaskUIData ---
    val habitTaskUIData_1 = HabitTaskUIData(
        id = UUID.randomUUID().toString(),
        name = MockConstants.habitTask_title_1,
        time = MockConstants.localTime_11_00_AM,
    )

    val habitTaskUIData_2 = habitTaskUIData_1.copy(
        name = MockConstants.habitTask_title_2,
        time = MockConstants.localTime_11_30_AM,
    )

    val habitTaskUIData_3 = habitTaskUIData_1.copy(
        name = MockConstants.habitTask_title_3,
        time = MockConstants.localTime_18_30_AM,
    )
    //endregion

    //region --- HabitUIData ---
    val habitUIData_1 = HabitUIData(
        id = UUID.randomUUID().toString(),
        name = MockConstants.habit_title_1,
        daysOfWeek = MockConstants.daysOfWeek_1,
        tasks = listOf(
            habitTaskUIData_1,
            habitTaskUIData_2,
            habitTaskUIData_3,
        ),
        color = ColorUI.BLUE,
        time = MockConstants.localTime_11_00_AM,
        dailyGoal = null,
        preparationStep = null,
        trigger = null,
        twoMinuteVersion = null,
    )

    val habitUIData_purple = habitUIData_1.copy(
        color = ColorUI.PURPLE,
    )

    val habitUIData_green = habitUIData_1.copy(
        color = ColorUI.GREEN,
    )
    //endregion

    //region --- TaskEntryUIData ---
    val taskEntryUIData_1 = TaskEntryUIData(
        name = MockConstants.habitTask_title_1,
        time = MockConstants.localTime_11_00_AM,
    )

    val taskEntryUIData_empty = TaskEntryUIData(
        name = "",
        time = null,
    )
    //endregion

    //region --- HabitFormDraft ---
    // The habit form. A new habit with nothing filled in, one with its first step filled in, and one on the second
    // step with answers and a task. Names and times are sample data
    val habitFormDraft_empty = HabitFormDraft(habitId = "preview-habit")

    val habitFormDraft_newFilled = habitFormDraft_empty.copy(
        name = "Walk",
        goal = "20 min in the park",
        color = HabitColor.GREEN,
        days = listOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
        time = java.time.LocalTime.of(7, 0),
    )

    val habitFormDraft_easierFilled = habitFormDraft_newFilled.copy(
        step = HabitFormStep.MAKE_IT_EASIER,
        preparation = HabitAnswer(selected = "Shoes and clothes by the door"),
        trigger = HabitAnswer(selected = "Brush my teeth"),
        twoMinuteVersion = HabitAnswer(selected = "Walk to the corner"),
        tasks = listOf(
            TaskDraft(id = "preview-task-1", name = "Stretch", time = java.time.LocalTime.of(6, 50)),
            TaskDraft(id = "preview-task-2", name = "Drink a glass of water", time = java.time.LocalTime.of(7, 30)),
        ),
        ownField = OwnAnswerEdit(question = HabitQuestion.TRIGGER, text = "Feed the cat"),
    )
    //endregion
}
