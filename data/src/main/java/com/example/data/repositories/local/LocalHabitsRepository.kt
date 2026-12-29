package com.example.data.repositories.local

import com.example.data.database.dao.HabitDao
import com.example.data.database.model.PopulatedHabit
import com.example.data.database.model.asHabit
import com.example.data.mappers.asHabitEntity
import com.example.data.mappers.asHabitTaskEntity
import com.example.data.model.Habit
import com.example.data.repositories.HabitsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.ZonedDateTime
import javax.inject.Inject

class LocalHabitsRepository @Inject constructor(
    private val habitDao: HabitDao,
    private val clock: Clock,
) : HabitsRepository {
    override suspend fun saveHabit(habit: Habit) =
        habitDao.saveHabitWithTasks(
            habit = habit.copy(updatedAt = ZonedDateTime.now(clock)).asHabitEntity(),
            tasks = habit.tasks.map { task -> task.copy(habitId = habit.id).asHabitTaskEntity() },
        )

    override suspend fun deleteHabit(habitId: String) = habitDao.deleteHabit(habitId)

    override fun getAllHabits(): Flow<List<Habit>> =
        habitDao.getAllHabits().map { habitEntities ->
            habitEntities.map(PopulatedHabit::asHabit)
        }

    override fun getHabitById(habitId: String): Flow<Habit?> {
        return habitDao.getHabitById(habitId).map { habitEntity ->
            habitEntity?.asHabit()
        }
    }
}
