package com.example.data.database.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.time.DayOfWeek

// For saved habits without tasks. It exists only here: the app never fills in a time
private const val TIME_WITHOUT_TASKS = "08:00:00"

private val allDays = DayOfWeek.entries.joinToString(",") { it.name }

// The days of all the tasks of a habit, from Monday to Sunday, such as "MONDAY,FRIDAY,"
private val daysOfTheTasks =
    DayOfWeek.entries.joinToString(" || ") { day ->
        "CASE WHEN EXISTS (SELECT 1 FROM habit_tasks AS t WHERE t.habit_id = h.id " +
            "AND instr(',' || t.days_of_week || ',', ',${day.name},') > 0) THEN '${day.name},' ELSE '' END"
    }

/**
 * Habits get their own days and time, taken from their tasks, and tasks lose their days and
 * weekly counts. SQLite of Android 11 cannot delete a column, so each table is created again.
 * Room runs it in one transaction, with the links between tables turned off, so deleting an old
 * table deletes nothing that is linked to it.
 */
internal val MIGRATION_1_2 =
    object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // The habits go first: their days and time come from the columns the tasks lose
            migrateHabits(db)
            migrateHabitTasks(db)
        }
    }

private fun migrateHabits(db: SupportSQLiteDatabase) {
    db.execSQL(
        "CREATE TABLE `habits_new` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `color` TEXT NOT NULL, " +
            "`days_of_week` TEXT NOT NULL, `time` TEXT NOT NULL, `daily_goal` TEXT, `preparation_step` TEXT, " +
            "`trigger_moment` TEXT, `two_minute_version` TEXT, `created_at` TEXT NOT NULL, " +
            "`updated_at` TEXT NOT NULL, PRIMARY KEY(`id`))",
    )
    db.execSQL(
        "INSERT INTO habits_new (id, name, color, days_of_week, time, created_at, updated_at) " +
            "SELECT h.id, h.name, h.color, " +
            "COALESCE(NULLIF(rtrim($daysOfTheTasks, ','), ''), '$allDays'), " +
            "COALESCE((SELECT MIN(t.time) FROM habit_tasks AS t WHERE t.habit_id = h.id), '$TIME_WITHOUT_TASKS'), " +
            "h.created_at, h.updated_at FROM habits AS h",
    )
    db.execSQL("DROP TABLE habits")
    db.execSQL("ALTER TABLE habits_new RENAME TO habits")
}

private fun migrateHabitTasks(db: SupportSQLiteDatabase) {
    db.execSQL(
        "CREATE TABLE `habit_tasks_new` (`id` TEXT NOT NULL, `habit_id` TEXT NOT NULL, `name` TEXT NOT NULL, " +
            "`time` TEXT NOT NULL, `created_at` TEXT NOT NULL, `updated_at` TEXT NOT NULL, PRIMARY KEY(`id`), " +
            "FOREIGN KEY(`habit_id`) REFERENCES `habits`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
    )
    // In the order they were added
    db.execSQL(
        "INSERT INTO habit_tasks_new (id, habit_id, name, time, created_at, updated_at) " +
            "SELECT id, habit_id, name, time, created_at, updated_at FROM habit_tasks ORDER BY rowid",
    )
    db.execSQL("DROP TABLE habit_tasks")
    db.execSQL("ALTER TABLE habit_tasks_new RENAME TO habit_tasks")
}
