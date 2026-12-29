package com.example.habittracker.ui.utils.previews

import java.time.DayOfWeek
import java.time.LocalTime

object MockConstants {
    //region --- Days of Week ---
    val daysOfWeek_1: List<DayOfWeek> = listOf(
        DayOfWeek.MONDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.FRIDAY,
    )

    val daysOfWeek_weekDays: List<DayOfWeek> = listOf(
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY,
    )

    val daysOfWeek_allDays: List<DayOfWeek> = listOf(
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY,
        DayOfWeek.SATURDAY,
        DayOfWeek.SUNDAY,
    )
    //endregion

    //region --- LocalTime ---
    val localTime_11_00_AM = LocalTime.of(11, 0)
    val localTime_11_30_AM = LocalTime.of(11, 30)
    val localTime_18_30_AM = LocalTime.of(18, 30)
    //endregion

    //region --- Strings ---

    // Add Habit
    val add_habit_button_title: String = "Add habit"

    // Habit
    val habit_title_1: String = "Exercise regularly"

    // Habit Task
    val habitTask_title_1: String = "Warm up before training"
    val habitTask_title_2: String = "Go to the gym"
    val habitTask_title_3: String = "Do yoga"

    //endregion
}
