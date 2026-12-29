package com.example.data.database

import androidx.sqlite.db.SupportSQLiteDatabase

// Rows as version 1 of the app wrote them. Sample data only

private const val CREATED_AT = "2026-12-01T10:00:00Z"

internal fun SupportSQLiteDatabase.insertHabit(
    id: String,
    name: String,
    color: String,
) = execSQL(
    "INSERT INTO habits (id, name, color, created_at, updated_at) VALUES (?, ?, ?, ?, ?)",
    arrayOf<Any>(id, name, color, CREATED_AT, CREATED_AT),
)

internal fun SupportSQLiteDatabase.insertTask(
    id: String,
    habitId: String,
    name: String,
    time: String,
    days: String,
) = execSQL(
    "INSERT INTO habit_tasks (id, habit_id, name, time, current_weekly_completions, " +
        "required_weekly_completions, days_of_week, created_at, updated_at) VALUES (?, ?, ?, ?, 0, ?, ?, ?, ?)",
    arrayOf<Any>(id, habitId, name, time, days.split(",").size, days, CREATED_AT, CREATED_AT),
)

internal fun SupportSQLiteDatabase.insertGoalLinkedToTask(
    goalId: String,
    habitId: String,
    taskId: String,
) {
    execSQL(
        "INSERT INTO goals (id, habit_id, name, weeks, current_completions, required_completions, reward, " +
            "start_date, created_at, updated_at) VALUES (?, ?, 'Four weeks', 4, 0, 12, 'A book', ?, ?, ?)",
        arrayOf<Any>(goalId, habitId, CREATED_AT, CREATED_AT, CREATED_AT),
    )
    execSQL(
        "INSERT INTO goals_habit_tasks (goal_id, habit_task_id) VALUES (?, ?)",
        arrayOf<Any>(goalId, taskId),
    )
}
