package com.example.data.database.migrations

import android.content.Context
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.data.database.HabitTrackerDatabase
import com.example.data.database.buildHabitTrackerDatabase
import com.example.data.database.insertHabit
import com.example.data.database.insertTask
import com.example.data.database.model.asHabit
import com.example.data.model.HabitColor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.DayOfWeek
import java.time.LocalTime

private const val DATABASE = "upgrade-from-version-1"

// C-13: the app itself runs the conversion
@RunWith(AndroidJUnit4::class)
class DatabaseUpgradeTest {
    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), HabitTrackerDatabase::class.java)

    private val context: Context = ApplicationProvider.getApplicationContext()

    @After
    fun deleteDatabase() {
        context.deleteDatabase(DATABASE)
    }

    @Test
    fun aFileOfVersion1OpensWithItsHabitsConverted(): Unit =
        runBlocking {
            helper.createDatabase(DATABASE, 1).apply {
                insertHabit("health", "Health", "blue")
                insertTask("read", "health", "Read", "21:00:00", "FRIDAY")
                insertTask("walk", "health", "Walk", "07:00:00", "MONDAY")
                close()
            }

            val database = buildHabitTrackerDatabase(context, DATABASE)
            val habit = database.habitDao().getAllHabits().first().single().asHabit()
            database.close()

            assertEquals("Health", habit.name)
            assertEquals(HabitColor.BLUE, habit.color)
            assertEquals(listOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY), habit.daysOfWeek)
            assertEquals(LocalTime.of(7, 0), habit.time)
            assertEquals(
                listOf("Read" to LocalTime.of(21, 0), "Walk" to LocalTime.of(7, 0)),
                habit.tasks.map { it.name to it.time },
            )
        }
}
