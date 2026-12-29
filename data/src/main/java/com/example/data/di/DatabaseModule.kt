package com.example.data.di

import android.content.Context
import com.example.data.database.HabitTrackerDatabase
import com.example.data.database.buildHabitTrackerDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {
    @Provides
    @Singleton
    fun providersHabitTrackerDatabase(
        @ApplicationContext context: Context,
    ): HabitTrackerDatabase = buildHabitTrackerDatabase(context)
}
