package com.example.habittracker.ui.screens.habits.form

import com.example.habittracker.ui.screens.habits.model.TaskEntryUIData
import java.time.LocalTime

/**
 * The tasks of the form, as the task screen opened from it sees them. The tasks are kept in the form, and are
 * saved only with the habit. The form view model implements it, and it is found through the entry behind the task.
 */
interface HabitFormTasks {
    fun findTask(taskId: String): TaskEntryUIData?

    fun addTask(
        name: String,
        time: LocalTime,
    )

    fun editTask(
        taskId: String,
        name: String,
        time: LocalTime,
    )

    fun deleteTask(taskId: String)
}
