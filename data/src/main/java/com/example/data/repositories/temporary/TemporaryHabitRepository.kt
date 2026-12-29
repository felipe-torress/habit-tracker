package com.example.data.repositories.temporary

import com.example.data.model.Habit
import com.example.data.model.HabitColor
import com.example.data.model.HabitTask
import com.example.data.repositories.HabitsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.UUID
import javax.inject.Inject

interface TemporaryHabitRepository {
    val temporaryTasks: StateFlow<List<HabitTask>>

    suspend fun createTask(
        name: String,
        time: LocalTime,
    )

    suspend fun editTask(
        taskId: String,
        name: String,
        time: LocalTime,
    )

    suspend fun deleteTask(taskId: String)

    suspend fun saveTemporaryHabit(
        name: String,
        color: HabitColor,
    )

    fun discardTemporaryHabit()
}

class TemporaryHabitRepositoryImpl @Inject constructor(
    private val habitsRepository: HabitsRepository,
    private val clock: Clock,
) : TemporaryHabitRepository {
    private val _temporaryTasks = MutableStateFlow<List<HabitTask>>(emptyList())
    override val temporaryTasks: StateFlow<List<HabitTask>> get() = _temporaryTasks.asStateFlow()

    override suspend fun editTask(
        taskId: String,
        name: String,
        time: LocalTime,
    ) {
        temporaryTasks.value.find {
            it.id == taskId
        }?.let { task ->
            val updatedTask = task.copy(
                name = name.trim(),
                time = time,
                updatedAt = ZonedDateTime.now(clock),
            )

            _temporaryTasks.update { temporaryTasks ->
                temporaryTasks.map { task ->
                    if (task.id == taskId) updatedTask else task
                }
            }
        }
    }

    override suspend fun createTask(
        name: String,
        time: LocalTime,
    ) {
        val task = HabitTask(
            id = UUID.randomUUID().toString(),
            habitId = "",
            name = name.trim(),
            time = time,
            createdAt = ZonedDateTime.now(clock),
            updatedAt = ZonedDateTime.now(clock),
        )

        _temporaryTasks.update { temporaryTasks -> temporaryTasks + task }
    }

    override suspend fun deleteTask(taskId: String) {
        _temporaryTasks.update { temporaryTasks ->
            temporaryTasks.filterNot { it.id == taskId }
        }
    }

    override suspend fun saveTemporaryHabit(
        name: String,
        color: HabitColor,
    ) {
        val habitId = UUID.randomUUID().toString()
        val createdAt = ZonedDateTime.now(clock)

        val tasks = temporaryTasks.value.map { task ->
            task.copy(
                habitId = habitId,
                createdAt = createdAt,
                updatedAt = createdAt,
            )
        }

        val habit = Habit(
            id = habitId,
            name = name.trim(),
            color = color,
            // The screen that uses this does not ask for days or a time yet. It needs a task to save
            daysOfWeek = DayOfWeek.entries,
            time = tasks.minOf { it.time },
            dailyGoal = null,
            preparationStep = null,
            trigger = null,
            twoMinuteVersion = null,
            tasks = tasks,
            goals = emptyList(),
            createdAt = ZonedDateTime.now(clock),
            updatedAt = ZonedDateTime.now(clock),
        )

        habitsRepository.saveHabit(habit)
        discardTemporaryHabit()
    }

    override fun discardTemporaryHabit() {
        _temporaryTasks.update { emptyList() }
    }
}
