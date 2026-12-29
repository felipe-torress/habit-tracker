package com.example.habittracker.navigation

import androidx.lifecycle.Lifecycle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// L-57: two quick taps open a screen once. The first navigation makes the new screen the current one, and it is
// not resumed until its transition ends, so the second tap is refused.
class NavigationGuardTest {
    @Test
    fun aSecondTapBeforeTheNewScreenIsResumedOpensNothing() {
        var state: Lifecycle.State? = Lifecycle.State.RESUMED
        var opened = 0
        val guard = NavigationGuard { state }

        // The first tap opens the screen and the new one is only created
        val first = guard.run {
            opened++
            state = Lifecycle.State.CREATED
        }
        val second = guard.run { opened++ }

        assertTrue(first)
        assertFalse(second)
        assertEquals(1, opened)
    }

    @Test
    fun aTapAfterTheNewScreenIsResumedOpensItsOwnScreen() {
        var state: Lifecycle.State? = Lifecycle.State.RESUMED
        var opened = 0
        val guard = NavigationGuard { state }

        guard.run {
            opened++
            state = Lifecycle.State.CREATED
        }
        state = Lifecycle.State.RESUMED
        guard.run { opened++ }

        assertEquals(2, opened)
    }

    @Test
    fun noScreenOnTopOpensNothing() {
        var opened = 0
        val guard = NavigationGuard { null }

        assertFalse(guard.run { opened++ })
        assertEquals(0, opened)
    }
}
