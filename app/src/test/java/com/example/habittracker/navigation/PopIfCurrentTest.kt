package com.example.habittracker.navigation

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// A back pops the screen that asked, only while it is still on top. Two cases: the asking screen is still on top,
// so the back is done; another screen was already closed, so the back closes nothing more.
class PopIfCurrentTest {
    @Test
    fun aBackFromTheScreenOnTopPops() {
        val asking = Any()
        assertTrue(isStillCurrent(current = asking, asking = asking))
    }

    @Test
    fun aBackWhoseScreenIsNoLongerOnTopPopsNothing() {
        val asking = Any()
        val other = Any()
        assertFalse(isStillCurrent(current = other, asking = asking))
    }

    @Test
    fun aBackWithNoScreenOnTopPopsNothing() {
        assertFalse(isStillCurrent<Any>(current = null, asking = Any()))
    }

    // L-92: a save that ends while another screen is above the form is not lost. The form leaves when it is shown again
    @Test
    fun aBackFromACoveredScreenPopsWhenItIsShownAgain() {
        val screen = Screen()
        var isOnTop = false
        var pops = 0
        popWhenCurrent(screen.lifecycle, isCurrent = { isOnTop }, pop = { pops++ })
        assertEquals(0, pops)

        isOnTop = true
        screen.lifecycle.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        assertEquals(1, pops)

        // It pops once: coming back to the foreground does not close a second screen
        screen.lifecycle.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        screen.lifecycle.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        assertEquals(1, pops)
    }

    // A screen that was already closed is never shown again, so it closes nothing more
    @Test
    fun aSecondBackFromAClosedScreenPopsNothing() {
        val screen = Screen()
        var pops = 0
        popWhenCurrent(screen.lifecycle, isCurrent = { false }, pop = { pops++ })

        screen.lifecycle.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)

        assertEquals(0, pops)
    }

    private class Screen : LifecycleOwner {
        override val lifecycle = LifecycleRegistry.createUnsafe(this).apply { currentState = Lifecycle.State.STARTED }
    }
}
