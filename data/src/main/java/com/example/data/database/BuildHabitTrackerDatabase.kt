package com.example.data.database

import android.content.Context
import androidx.room.Room
import com.example.data.database.migrations.MIGRATION_1_2

private const val DATABASE_NAME = "habit-tracker-database"

/**
 * The one way to open the database, with its migrations. Tests open an older file through it
 */
internal fun buildHabitTrackerDatabase(
    context: Context,
    name: String = DATABASE_NAME,
): HabitTrackerDatabase =
    Room.databaseBuilder(
        context = context,
        klass = HabitTrackerDatabase::class.java,
        name = name,
    )
        .addMigrations(MIGRATION_1_2)
        .build()
