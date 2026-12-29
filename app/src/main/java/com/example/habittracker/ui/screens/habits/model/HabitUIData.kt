package com.example.habittracker.ui.screens.habits.model

import com.example.data.model.Habit
import com.example.data.model.HabitTask
import java.time.DayOfWeek
import java.time.LocalTime

data class HabitUIData(
    val id: String,
    val name: String,
    val daysOfWeek: List<DayOfWeek>,
    val tasks: List<HabitTaskUIData>,
    val color: ColorUI,
    val time: LocalTime,
    val dailyGoal: String?,
    val preparationStep: String?,
    val trigger: String?,
    val twoMinuteVersion: String?,
)

fun Habit.toHabitUIData(): HabitUIData {
    return HabitUIData(
        id = id,
        name = name,
        daysOfWeek = daysOfWeek,
        tasks = tasks.map(HabitTask::toHabitTaskUIData),
        color = color.toColorUI(),
        time = time,
        dailyGoal = dailyGoal,
        preparationStep = preparationStep,
        trigger = trigger,
        twoMinuteVersion = twoMinuteVersion,
    )
}
