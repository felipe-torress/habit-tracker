package com.example.data.repositories

import com.example.data.model.Habit
import kotlinx.coroutines.flow.Flow

interface HabitsRepository {
    /**
     * Saves a [Habit] and its tasks together, and sets the date of the change.
     * Tasks that are no longer in the habit are deleted. Its goals are not touched.
     */
    suspend fun saveHabit(habit: Habit)

    /**
     * Deletes a [Habit]
     */
    suspend fun deleteHabit(habitId: String)

    /**
     * Gets all [Habit]s from the user
     */
    fun getAllHabits(): Flow<List<Habit>>

    /**
     * Gets a [Habit] by it's id
     */
    fun getHabitById(habitId: String): Flow<Habit?>
}
