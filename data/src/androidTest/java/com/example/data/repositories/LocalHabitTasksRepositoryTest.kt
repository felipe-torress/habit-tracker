package com.example.data.repositories

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.database.HabitTrackerDatabase
import com.example.data.repositories.local.LocalHabitTasksRepository
import com.example.data.repositories.local.LocalHabitsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalTime

@RunWith(AndroidJUnit4::class)
class LocalHabitTasksRepositoryTest {
    private lateinit var database: HabitTrackerDatabase
    private lateinit var habits: HabitsRepository
    private lateinit var tasks: HabitTasksRepository

    @Before
    fun openDatabase() {
        database = inMemoryDatabase()
        habits = LocalHabitsRepository(database.habitDao(), clock)
        tasks = LocalHabitTasksRepository(database.habitTaskDao(), clock)
    }

    @After
    fun closeDatabase() = database.close()

    // C-21
    @Test
    fun twoTasksAddedOneAfterTheOtherAreBothKept(): Unit =
        runBlocking {
            habits.saveHabit(habit())

            tasks.createHabitTask(habitId = "health", name = "Walk", time = LocalTime.of(7, 0))
            tasks.createHabitTask(habitId = "health", name = "Read", time = LocalTime.of(21, 0))

            val saved = habits.getHabitById("health").first()!!.tasks
            assertEquals(
                listOf("Walk" to LocalTime.of(7, 0), "Read" to LocalTime.of(21, 0)),
                saved.map { it.name to it.time },
            )
        }

    // C-20 and the order of the tasks: they are read back in the order they were added, though their times and IDs
    // would sort them another way. An edit keeps the place of a task.
    @Test
    fun tasksAreReadBackInTheOrderTheyWereAdded(): Unit =
        runBlocking {
            habits.saveHabit(habit())
            tasks.createHabitTask(habitId = "health", name = "Walk", time = LocalTime.of(18, 0))
            tasks.createHabitTask(habitId = "health", name = "Read", time = LocalTime.of(7, 0))
            tasks.createHabitTask(habitId = "health", name = "Stretch", time = LocalTime.of(12, 0))

            val walkId = habits.getHabitById("health").first()!!.tasks.single { it.name == "Walk" }.id
            tasks.updateHabitTask(habitTaskId = walkId, name = "Walk", time = LocalTime.of(6, 0))

            val names = habits.getHabitById("health").first()!!.tasks.map { it.name }
            assertEquals(listOf("Walk", "Read", "Stretch"), names)
            assertEquals(
                listOf("Walk", "Read", "Stretch"),
                tasks.getHabitTasksFromHabit("health").first()!!.map { it.name },
            )
        }

    // C-23
    @Test
    fun changingTheTimeOfATaskKeepsTheTimeOfItsHabit(): Unit =
        runBlocking {
            val walk = task("walk", "Walk", LocalTime.of(7, 0))
            habits.saveHabit(habit(tasks = listOf(walk)).copy(time = LocalTime.of(7, 0)))

            tasks.updateHabitTask(habitTaskId = "walk", name = "Walk", time = LocalTime.of(18, 0))

            val saved = habits.getHabitById("health").first()!!
            assertEquals(LocalTime.of(7, 0), saved.time)
            assertEquals(listOf(walk.copy(time = LocalTime.of(18, 0), updatedAt = now)), saved.tasks)
        }
}
