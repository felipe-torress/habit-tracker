package com.example.data.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.data.database.model.HabitEntity
import com.example.data.database.model.HabitTaskEntity
import com.example.data.database.model.PopulatedHabit
import kotlinx.coroutines.flow.Flow

/**
 * DAO for [Habit] and [HabitEntity] access
 */
@Dao
interface HabitDao {
    /**
     * Inserts a Habit, or updates it without touching what is linked to it
     */
    @Upsert
    suspend fun upsertHabit(habit: HabitEntity)

    /**
     * Inserts or updates the tasks of a Habit
     */
    @Upsert
    suspend fun upsertTasks(tasks: List<HabitTaskEntity>)

    /**
     * Deletes the tasks of a Habit that are not in [keptTaskIds]
     */
    @Query("DELETE FROM habit_tasks WHERE habit_id = :habitId AND id NOT IN (:keptTaskIds)")
    suspend fun deleteOtherTasks(
        habitId: String,
        keptTaskIds: List<String>,
    )

    /**
     * Saves a Habit and its tasks together. If anything fails, nothing changes
     */
    @Transaction
    suspend fun saveHabitWithTasks(
        habit: HabitEntity,
        tasks: List<HabitTaskEntity>,
    ) {
        upsertHabit(habit)
        deleteOtherTasks(habit.id, tasks.map(HabitTaskEntity::id))
        upsertTasks(tasks)
    }

    /**
     * Deletes a Habit
     */
    @Query("DELETE FROM habits WHERE id = :habitId")
    suspend fun deleteHabit(habitId: String)

    /**
     * Fetches all the habits of a user
     */
    @Transaction
    @Query(value = "SELECT * FROM habits ORDER BY created_at DESC")
    fun getAllHabits(): Flow<List<PopulatedHabit>>

    /**
     * Fetches a habit by its id
     * @param habitId id of the Habit
     */
    @Transaction
    @Query(value = "SELECT * FROM habits WHERE id = :habitId")
    fun getHabitById(habitId: String): Flow<PopulatedHabit?>
}
