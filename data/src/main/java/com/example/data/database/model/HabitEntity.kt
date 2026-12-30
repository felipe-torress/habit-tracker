package com.example.data.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.HabitColor
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.UUID

/**
 * Defines a Habit.
 * It has a one to many relationship with [HabitTaskEntity] and [GoalEntity]
 */
@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val color: HabitColor,
    @ColumnInfo(name = "days_of_week")
    val daysOfWeek: List<DayOfWeek>,
    val time: LocalTime,
    @ColumnInfo(name = "daily_goal")
    val dailyGoal: String?,
    @ColumnInfo(name = "preparation_step")
    val preparationStep: String?,
    // Not named "trigger", which is a reserved word of SQLite
    @ColumnInfo(name = "trigger_moment")
    val triggerMoment: String?,
    @ColumnInfo(name = "two_minute_version")
    val twoMinuteVersion: String?,
    @ColumnInfo(name = "created_at")
    val createdAt: ZonedDateTime,
    @ColumnInfo(name = "updated_at")
    val updatedAt: ZonedDateTime,
)
