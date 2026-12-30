package com.example.data.repositories

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.HabitTrackerDatabase
import com.example.data.model.Habit
import com.example.data.model.HabitColor
import com.example.data.model.HabitTask
import java.time.Clock
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.ZonedDateTime

internal val created: ZonedDateTime = ZonedDateTime.of(2026, 12, 1, 10, 0, 0, 0, ZoneOffset.UTC)

/** The moment of every change made in a test */
internal val now: ZonedDateTime = ZonedDateTime.of(2027, 1, 5, 9, 30, 0, 0, ZoneOffset.UTC)

internal val clock: Clock = Clock.fixed(Instant.from(now), ZoneOffset.UTC)

internal fun inMemoryDatabase(): HabitTrackerDatabase =
    Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext<Context>(),
        HabitTrackerDatabase::class.java,
    ).build()

internal fun task(
    id: String,
    name: String,
    time: LocalTime = LocalTime.of(7, 0),
    habitId: String = "health",
) = HabitTask(id = id, habitId = habitId, name = name, time = time, createdAt = created, updatedAt = created)

// Nothing here uses a starting value of the form, so that a value that was not saved is noticed
internal fun habit(tasks: List<HabitTask> = emptyList()) =
    Habit(
        id = "health",
        name = "Health",
        createdAt = created,
        updatedAt = created,
        color = HabitColor.PURPLE,
        daysOfWeek = listOf(DayOfWeek.TUESDAY, DayOfWeek.SATURDAY),
        time = LocalTime.of(18, 0),
        dailyGoal = "20 min in the park",
        preparationStep = "Shoes by the door",
        trigger = "Feed the cat",
        twoMinuteVersion = "Just put on shoes",
        goals = emptyList(),
        tasks = tasks,
    )
