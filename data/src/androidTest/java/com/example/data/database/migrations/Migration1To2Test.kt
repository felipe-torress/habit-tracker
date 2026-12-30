package com.example.data.database.migrations

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.data.database.HabitTrackerDatabase
import com.example.data.database.insertGoalLinkedToTask
import com.example.data.database.insertHabit
import com.example.data.database.insertTask
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val DATABASE = "migration-1-to-2"

// C-13
@RunWith(AndroidJUnit4::class)
class Migration1To2Test {
    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), HabitTrackerDatabase::class.java)

    private lateinit var database: SupportSQLiteDatabase

    @Before
    fun migrateSavedHabits() {
        helper.createDatabase(DATABASE, 1).apply {
            insertHabit("one-task", "Health", "blue")
            insertTask("walk-1", "one-task", "Walk", "07:00:00", "MONDAY")

            insertHabit("two-tasks", "Health", "blue")
            insertTask("read-2", "two-tasks", "Read", "21:00:00", "FRIDAY")
            insertTask("walk-2", "two-tasks", "Walk", "07:00:00", "MONDAY")

            // The earliest task is neither the first nor the last saved, and days repeat
            insertHabit("green", "Study", "green")
            insertTask("notes", "green", "Notes", "18:30:00", "SUNDAY,TUESDAY")
            insertTask("cards", "green", "Cards", "06:15:00", "THURSDAY,TUESDAY")
            insertTask("video", "green", "Video", "12:00:00", "SUNDAY")

            // A task added to a saved habit got the id of the habit as its own
            insertHabit("purple", "Stretch", "purple")
            insertTask("purple", "purple", "Neck", "09:45:00", "SATURDAY,WEDNESDAY")
            insertGoalLinkedToTask("goal", "purple", "purple")

            insertHabit("no-tasks", "Water", "purple")
            close()
        }

        database = helper.runMigrationsAndValidate(DATABASE, 2, true, MIGRATION_1_2)
    }

    @Test
    fun habitsKeepNameAndColorAndGetTheDaysAndEarliestTimeOfTheirTasks() {
        val habits =
            rows("SELECT id, name, color, days_of_week, time FROM habits ORDER BY rowid")

        assertEquals(
            listOf(
                listOf("one-task", "Health", "blue", "MONDAY", "07:00:00"),
                listOf("two-tasks", "Health", "blue", "MONDAY,FRIDAY", "07:00:00"),
                listOf("green", "Study", "green", "TUESDAY,THURSDAY,SUNDAY", "06:15:00"),
                listOf("purple", "Stretch", "purple", "WEDNESDAY,SATURDAY", "09:45:00"),
                listOf(
                    "no-tasks",
                    "Water",
                    "purple",
                    "MONDAY,TUESDAY,WEDNESDAY,THURSDAY,FRIDAY,SATURDAY,SUNDAY",
                    "08:00:00",
                ),
            ),
            habits,
        )
    }

    @Test
    fun theNewAnswersOfAHabitStartEmpty() {
        val answers =
            rows(
                "SELECT COUNT(*) FROM habits WHERE daily_goal IS NULL AND preparation_step IS NULL " +
                    "AND trigger_moment IS NULL AND two_minute_version IS NULL",
            )

        assertEquals(listOf(listOf("5")), answers)
    }

    @Test
    fun tasksKeepTheirIdNameAndTimeInTheOrderTheyWereAdded() {
        val tasks = rows("SELECT id, habit_id, name, time FROM habit_tasks ORDER BY rowid")

        assertEquals(
            listOf(
                listOf("walk-1", "one-task", "Walk", "07:00:00"),
                listOf("read-2", "two-tasks", "Read", "21:00:00"),
                listOf("walk-2", "two-tasks", "Walk", "07:00:00"),
                listOf("notes", "green", "Notes", "18:30:00"),
                listOf("cards", "green", "Cards", "06:15:00"),
                listOf("video", "green", "Video", "12:00:00"),
                listOf("purple", "purple", "Neck", "09:45:00"),
            ),
            tasks,
        )
    }

    @Test
    fun aGoalAndItsLinkToATaskAreKept() {
        assertEquals(listOf(listOf("goal", "purple")), rows("SELECT id, habit_id FROM goals"))
        assertEquals(listOf(listOf("goal", "purple")), rows("SELECT goal_id, habit_task_id FROM goals_habit_tasks"))
    }

    private fun rows(sql: String): List<List<String>> =
        database.query(sql).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(List(cursor.columnCount) { cursor.getString(it) })
                }
            }
        }
}
