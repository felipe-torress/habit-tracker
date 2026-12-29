package com.example.habittracker.navigation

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
}
