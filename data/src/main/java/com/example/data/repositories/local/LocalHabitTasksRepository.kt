package com.example.data.repositories.local

import com.example.data.database.dao.HabitTaskDao
import com.example.data.database.model.HabitTaskEntity
import com.example.data.mappers.asHabitTask
import com.example.data.mappers.asHabitTaskEntity
import com.example.data.model.HabitTask
import com.example.data.repositories.HabitTasksRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.UUID
import javax.inject.Inject

class LocalHabitTasksRepository @Inject constructor(
    private val habitTaskDao: HabitTaskDao,
    private val clock: Clock,
) : HabitTasksRepository {
    override suspend fun createHabitTask(habitTask: HabitTask) = habitTaskDao.upsertHabitTask(habitTask.asHabitTaskEntity())

    override suspend fun createHabitTask(
        habitId: String,
        name: String,
        time: LocalTime,
    ) {
        val now = ZonedDateTime.now(clock)
        val habitTask = HabitTask(
            id = UUID.randomUUID().toString(),
            habitId = habitId,
            name = name.trim(),
            time = time,
            createdAt = now,
            updatedAt = now,
        )

        createHabitTask(habitTask)
    }

    override suspend fun deleteHabitTask(habitTaskId: String) =
        habitTaskDao.deleteHabitTask(
            habitTaskId,
        )

    override fun getAllHabitTasks(): Flow<List<HabitTask>> =
        habitTaskDao.getAllHabitTasks().map { habitTaskEntities ->
            habitTaskEntities.map(HabitTaskEntity::asHabitTask)
        }

    override fun getHabitTaskById(habitTaskId: String): Flow<HabitTask?> =
        habitTaskDao.getHabitTaskById(habitTaskId).map { habitTaskEntity ->
            habitTaskEntity.asHabitTask()
        }

    override suspend fun updateHabitTask(
        habitTaskId: String,
        name: String,
        time: LocalTime,
    ) {
        val habitTask = getHabitTaskById(habitTaskId)
        habitTask.first()?.let { task ->
            val updatedHabitTask = task.copy(
                name = name.trim(),
                time = time,
                updatedAt = ZonedDateTime.now(clock),
            )
            createHabitTask(updatedHabitTask)
        }
    }

    override fun getHabitTasksFromHabit(habitId: String): Flow<List<HabitTask>?> =
        habitTaskDao.getHabitTasksFromHabit(habitId).map { habitEntities ->
            habitEntities.map(HabitTaskEntity::asHabitTask)
        }
}
