package com.example.habittracker.ui.screens.habits.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

// Tasks: a name and a time are needed, and the name follows the same limit as the one of a habit
class TaskEntryUIDataTest {
    private val time = LocalTime.of(7, 0)

    @Test
    fun aNameAndATimeAreNeededToSave() {
        assertTrue(TaskEntryUIData(name = "Walk", time = time).isValidToSave())
        assertFalse(TaskEntryUIData(name = "Walk", time = null).isValidToSave())
        assertFalse(TaskEntryUIData(name = "", time = time).isValidToSave())
    }

    @Test
    fun aBlankNameIsNotAName() {
        assertFalse(TaskEntryUIData(name = "   ", time = time).isValidToSave())
    }

    @Test
    fun aNameOfFortyCharactersIsTheLimit() {
        val fortyCharacters = "a".repeat(40)
        val fortyOne = "a".repeat(41)

        assertTrue(TaskEntryUIData(name = fortyCharacters, time = time).isValidToSave())
        assertTrue(TaskEntryUIData(name = fortyOne, time = time).isNameTooLong())
        assertFalse(TaskEntryUIData(name = fortyOne, time = time).isValidToSave())
    }

    @Test
    fun anEmojiCountsAsOneCharacter() {
        // Forty emoji, each one with two code units, are still forty characters
        val fortyEmoji = "\uD83D\uDC4D".repeat(40)

        assertTrue(TaskEntryUIData(name = fortyEmoji, time = time).isValidToSave())
        assertFalse(TaskEntryUIData(name = fortyEmoji + "\uD83D\uDC4D", time = time).isValidToSave())
    }
}
