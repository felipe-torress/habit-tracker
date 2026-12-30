package com.example.habittracker.ui.screens.habits.model

import com.example.data.model.HabitTask
import java.time.LocalTime
import java.time.ZonedDateTime

data class HabitTaskUIData(
    val id: String,
    val name: String,
    val time: LocalTime,
)

fun HabitTaskUIData.toHabitTask(
    habitId: String,
    createdAt: ZonedDateTime,
    updatedAt: ZonedDateTime,
): HabitTask {
    return HabitTask(
        id = id,
        name = name,
        time = time,
        habitId = habitId,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

fun HabitTask.toHabitTaskUIData(): HabitTaskUIData {
    return HabitTaskUIData(
        id = id,
        name = name,
        time = time,
    )
}
