package com.example.data.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.data.database.model.HabitTaskEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for [HabitTask] and [HabitTaskEntity] access
 */
@Dao
interface HabitTaskDao {
    /**
     * Inserts a Task, or updates it without touching what is linked to it
     */
    @Upsert
    suspend fun upsertHabitTask(task: HabitTaskEntity)

    /**
     * Deletes a Tasks
     */
    @Query("DELETE FROM habit_tasks WHERE id = :habitTaskId")
    suspend fun deleteHabitTask(habitTaskId: String)

    /**
     * Fetches all the habit tasks of the user by descending order of creationDate
     */
    @Query(value = "SELECT * FROM habit_tasks ORDER BY created_at DESC")
    fun getAllHabitTasks(): Flow<List<HabitTaskEntity>>

    /**
     * Fetches a habit task by its id
     */
    @Query(value = "SELECT * FROM habit_tasks WHERE id = :taskId")
    fun getHabitTaskById(taskId: String): Flow<HabitTaskEntity>

    /**
     * Fetches all the tasks related to a given Habit, in the order they were added. The row number does not change
     * when a task is updated, so editing a task does not move it
     */
    @Query(value = "SELECT * FROM habit_tasks WHERE habit_id = :habitId ORDER BY rowid ASC")
    fun getHabitTasksFromHabit(habitId: String): Flow<List<HabitTaskEntity>>
}
