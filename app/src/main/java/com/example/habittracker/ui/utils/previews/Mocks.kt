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
import java.time.ZoneOffset
import java.time.ZonedDateTime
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

    // A habit with its three answers filled in, for the details and the cards
    val habitUIData_withAnswers = habitUIData_purple.copy(
        preparationStep = "Shoes and clothes by the door",
        trigger = "Brush my teeth",
        twoMinuteVersion = "Walk to the corner",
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
    private val previewCreatedAt = ZonedDateTime.of(2026, 12, 1, 8, 0, 0, 0, ZoneOffset.UTC)

    private val previewTasks = listOf(
        TaskDraft(
            id = "preview-task-1",
            name = "Stretch",
            time = java.time.LocalTime.of(6, 50),
            createdAt = previewCreatedAt,
            updatedAt = previewCreatedAt,
        ),
        TaskDraft(
            id = "preview-task-2",
            name = "Drink a glass of water",
            time = java.time.LocalTime.of(7, 30),
            createdAt = previewCreatedAt,
            updatedAt = previewCreatedAt,
        ),
    )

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
        tasks = previewTasks,
        ownField = OwnAnswerEdit(question = HabitQuestion.TRIGGER, text = "Feed the cat"),
    )

    // An edit, as the frames 7a, 7b and 7c show it. The saved habit is on weekdays, and it is not the starting values
    val habitFormDraft_edit = HabitFormDraft(
        habitId = "preview-habit",
        name = "Walk",
        keptName = "Walk",
        goal = "20 min in the park",
        color = HabitColor.BLUE,
        days = listOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY),
        time = java.time.LocalTime.of(7, 0),
        createdAt = previewCreatedAt,
    )

    // 7b: the saved name was shortened by the person and is still too long
    val habitFormDraft_editNameTooLong = habitFormDraft_edit.copy(
        name = "Walk the dog around the lake before going to work",
    )

    // 7c: the second step, with a written answer, the tasks and no step chosen
    val habitFormDraft_editSecondStep = habitFormDraft_edit.copy(
        step = HabitFormStep.MAKE_IT_EASIER,
        preparation = HabitAnswer(selected = "Shoes and clothes by the door"),
        trigger = HabitAnswer(selected = "Feed the cat", written = "Feed the cat"),
        twoMinuteVersion = HabitAnswer(selected = "Walk to the corner"),
        tasks = previewTasks,
    )
    //endregion
}
