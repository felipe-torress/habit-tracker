package com.example.data.repositories

import android.database.sqlite.SQLiteConstraintException
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.database.HabitTrackerDatabase
import com.example.data.database.insertGoalLinkedToTask
import com.example.data.model.Habit
import com.example.data.model.HabitColor
import com.example.data.repositories.local.LocalHabitsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.DayOfWeek
import java.time.LocalTime

@RunWith(AndroidJUnit4::class)
class LocalHabitsRepositoryTest {
    private lateinit var database: HabitTrackerDatabase
    private lateinit var repository: HabitsRepository

    @Before
    fun openDatabase() {
        database = inMemoryDatabase()
        repository = LocalHabitsRepository(database.habitDao(), clock)
    }

    @After
    fun closeDatabase() = database.close()

    // C-3
    @Test
    fun everyFieldOfAHabitAndItsTasksIsReadBack(): Unit =
        runBlocking {
            val saved = habit(tasks = listOf(task("walk", "Walk")))

            repository.saveHabit(saved)

            assertEquals(saved.copy(updatedAt = now), savedHabit())
        }

    // C-11
    @Test
    fun theSameNewHabitSavedTwiceIsOneHabit(): Unit =
        runBlocking {
            val new = habit(tasks = listOf(task("walk", "Walk")))

            repository.saveHabit(new)
            repository.saveHabit(new)

            assertEquals(listOf(new.copy(updatedAt = now)), repository.getAllHabits().first())
        }

    // C-12
    @Test
    fun editingTheDaysChangesOnlyTheDaysAndTheDateOfTheChange(): Unit =
        runBlocking {
            repository.saveHabit(habit(tasks = listOf(task("walk", "Walk"))))
            database.openHelper.writableDatabase.insertGoalLinkedToTask("goal", "health", "walk")
            val before = savedHabit()
            val weekdays = DayOfWeek.entries.take(5)

            repository.saveHabit(before.copy(daysOfWeek = weekdays))

            assertEquals(
                listOf(before.copy(daysOfWeek = weekdays, updatedAt = now)),
                repository.getAllHabits().first(),
            )
        }

    // C-20
    @Test
    fun aHabitAndItsTaskAreSavedTogetherEachWithItsTime(): Unit =
        runBlocking {
            repository.saveHabit(habit(tasks = listOf(task("walk", "Walk", LocalTime.of(7, 0)))))

            val saved = savedHabit()
            assertEquals(LocalTime.of(18, 0), saved.time)
            assertEquals(listOf("Walk" to LocalTime.of(7, 0)), saved.tasks.map { it.name to it.time })
        }

    // C-22
    @Test
    fun renamingAHabitKeepsItsTasks(): Unit =
        runBlocking {
            repository.saveHabit(habit(tasks = listOf(task("walk", "Walk"), task("read", "Read"))))

            repository.saveHabit(savedHabit().copy(name = "Wellness"))

            val saved = savedHabit()
            assertEquals("Wellness", saved.name)
            assertEquals(listOf("walk" to "Walk", "read" to "Read"), saved.tasks.map { it.id to it.name })
        }

    @Test
    fun aTaskThatIsNoLongerInTheHabitIsDeleted(): Unit =
        runBlocking {
            repository.saveHabit(habit(tasks = listOf(task("walk", "Walk"), task("read", "Read"))))

            repository.saveHabit(habit(tasks = listOf(task("read", "Read"))))
            assertEquals(listOf("read"), savedHabit().tasks.map { it.id })

            repository.saveHabit(habit())
            assertEquals(emptyList<String>(), savedHabit().tasks.map { it.id })
        }

    @Test
    fun aSaveThatFailsInTheMiddleChangesNothing(): Unit =
        runBlocking {
            repository.saveHabit(habit(tasks = listOf(task("walk", "Walk"), task("read", "Read"))))
            val before = savedHabit()
            database.openHelper.writableDatabase.execSQL(
                "CREATE TRIGGER refuse_task BEFORE INSERT ON habit_tasks WHEN NEW.name = 'Refused' " +
                    "BEGIN SELECT RAISE(ABORT, 'refused by the test'); END",
            )

            // By then the habit was updated and the other tasks were deleted
            assertThrows(SQLiteConstraintException::class.java) {
                runBlocking {
                    repository.saveHabit(before.copy(name = "Wellness", tasks = listOf(task("new", "Refused"))))
                }
            }

            assertEquals(before, savedHabit())
        }

    @Test
    fun editingAHabitKeepsItsGoalsAndTheirLinksToTasks(): Unit =
        runBlocking {
            repository.saveHabit(habit(tasks = listOf(task("walk", "Walk"))))
            database.openHelper.writableDatabase.insertGoalLinkedToTask("goal", "health", "walk")

            repository.saveHabit(savedHabit().copy(name = "Wellness"))

            assertEquals(listOf("goal"), savedHabit().goals.map { it.id })
            database.query("SELECT goal_id, habit_task_id FROM goals_habit_tasks", null).use { links ->
                assertEquals(1, links.count)
                links.moveToFirst()
                assertEquals("goal" to "walk", links.getString(0) to links.getString(1))
            }
        }

    // C-3, in an edit: every field changed in the form is read back, and the goals stay
    @Test
    fun editingEveryFieldReadsTheNewValuesBack(): Unit =
        runBlocking {
            repository.saveHabit(habit(tasks = listOf(task("walk", "Walk"))))
            val edited = savedHabit().copy(
                name = "Wellness",
                color = HabitColor.GREEN,
                daysOfWeek = listOf(DayOfWeek.MONDAY),
                time = LocalTime.of(7, 0),
                dailyGoal = null,
                preparationStep = null,
                trigger = "Have coffee",
                twoMinuteVersion = "Take one sip",
                updatedAt = now,
            )

            repository.saveHabit(edited)

            assertEquals(listOf(edited), repository.getAllHabits().first())
        }

    // C-22: a task edited in the form keeps its creation date, and gets the date of the change
    @Test
    fun editingATaskKeepsItsCreationDateAndTakesTheDateOfTheChange(): Unit =
        runBlocking {
            repository.saveHabit(habit(tasks = listOf(task("walk", "Walk"))))
            val walk = savedHabit().tasks.single()

            repository.saveHabit(
                savedHabit().copy(tasks = listOf(walk.copy(name = "Walk fast", updatedAt = now))),
            )

            val saved = savedHabit().tasks.single()
            assertEquals(created, saved.createdAt)
            assertEquals(now, saved.updatedAt)
            assertEquals("Walk fast", saved.name)
        }

    // C-22: a rename keeps every field of each task, not only the name
    @Test
    fun renamingAHabitKeepsEveryFieldOfItsTasks(): Unit =
        runBlocking {
            repository.saveHabit(
                habit(tasks = listOf(task("walk", "Walk", LocalTime.of(7, 0)), task("read", "Read", LocalTime.of(8, 0)))),
            )
            val before = savedHabit().tasks

            repository.saveHabit(savedHabit().copy(name = "Wellness"))

            assertEquals(before, savedHabit().tasks)
        }

    private suspend fun savedHabit(): Habit = repository.getAllHabits().first().single()
}
