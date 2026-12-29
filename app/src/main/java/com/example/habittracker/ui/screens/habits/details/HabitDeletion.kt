package com.example.habittracker.ui.screens.habits.details

import kotlinx.coroutines.CancellationException

/**
 * Deletes the habit with [habitId] through [delete], and tells whether it worked. A failure is not
 * thrown: the screen shows its dialog and stays where it is. A cancelled coroutine is not a failure.
 */
suspend fun deleteOneHabit(
    habitId: String,
    delete: suspend (habitId: String) -> Unit,
): Boolean =
    try {
        delete(habitId)
        true
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        false
    }
