package com.example.habittracker.ui.screens.habits.details

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

// C-15 and the rule "Could not save or delete": only the habit asked for is deleted, and a failure is reported, not thrown
class HabitDeletionTest {
    @Test
    fun onlyTheHabitAskedForIsDeleted() =
        runBlocking {
            val deleted = mutableListOf<String>()

            val isDeleted = deleteOneHabit("walk") { deleted.add(it) }

            assertTrue(isDeleted)
            assertEquals(listOf("walk"), deleted)
        }

    @Test
    fun aFailedDeletionIsReportedAndNotThrown() =
        runBlocking {
            val isDeleted = deleteOneHabit("walk") { throw IllegalStateException("disk full") }

            assertFalse(isDeleted)
        }

    @Test
    fun aCancelledDeletionIsStillCancelled() {
        assertThrows(CancellationException::class.java) {
            runBlocking {
                deleteOneHabit("walk") { throw CancellationException("left the screen") }
            }
        }
    }
}
