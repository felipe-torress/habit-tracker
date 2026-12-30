package com.example.data.model

import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZonedDateTime

data class Habit(
    val id: String,
    val name: String,
    val createdAt: ZonedDateTime,
    val updatedAt: ZonedDateTime,
    val color: HabitColor,
    val daysOfWeek: List<DayOfWeek>,
    val time: LocalTime,
    val dailyGoal: String?,
    val preparationStep: String?,
    val trigger: String?,
    val twoMinuteVersion: String?,
    val goals: List<Goal>,
    val tasks: List<HabitTask>,
)

enum class HabitColor {
    BLUE,
    GREEN,
    PURPLE,
}
