package com.example.data.mappers

import com.example.data.database.model.HabitEntity
import com.example.data.database.model.PopulatedHabit
import com.example.data.model.Goal
import com.example.data.model.Habit
import com.example.data.model.HabitTask

fun Habit.asHabitEntity() =
    HabitEntity(
        id = id,
        name = name,
        createdAt = createdAt,
        updatedAt = updatedAt,
        color = color,
        daysOfWeek = daysOfWeek,
        time = time,
        dailyGoal = dailyGoal,
        preparationStep = preparationStep,
        triggerMoment = trigger,
        twoMinuteVersion = twoMinuteVersion,
    )

fun Habit.asPopulatedHabit() =
    PopulatedHabit(
        habit = asHabitEntity(),
        goals = goals.map(Goal::asGoalEntity),
        tasks = tasks.map(HabitTask::asHabitTaskEntity),
    )

fun HabitEntity.asHabit() =
    Habit(
        id = id,
        name = name,
        createdAt = createdAt,
        updatedAt = updatedAt,
        color = color,
        daysOfWeek = daysOfWeek,
        time = time,
        dailyGoal = dailyGoal,
        preparationStep = preparationStep,
        trigger = triggerMoment,
        twoMinuteVersion = twoMinuteVersion,
        tasks = emptyList(),
        goals = emptyList(),
    )
