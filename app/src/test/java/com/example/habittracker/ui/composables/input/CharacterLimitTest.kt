package com.example.habittracker.ui.composables.input

import org.junit.Assert.assertEquals
import org.junit.Test

// The limits of the form: typing stops, and a longer text saved before is kept
class CharacterLimitTest {
    private val fortyLetters = "a".repeat(40)

    @Test
    fun typingStopsAtTheLimit() {
        assertEquals(fortyLetters, limitText(old = fortyLetters, new = fortyLetters + "b", max = 40))
        assertEquals(fortyLetters, limitText(old = fortyLetters, new = "b$fortyLetters", max = 40))
    }

    @Test
    fun aLongPasteIsCutAtTheLimit() {
        assertEquals(fortyLetters, limitText(old = "", new = "a".repeat(50), max = 40))
    }

    @Test
    fun anEmojiCountsAsOneCharacterAndIsNotCutInHalf() {
        val walker = "\uD83D\uDEB6"
        assertEquals(1, walker.characterCount())
        assertEquals("ab$walker", limitText(old = "ab", new = "ab$walker$walker", max = 3))
    }

    @Test
    fun aLongerSavedTextIsKeptAndCanOnlyGetShorter() {
        val saved = "a".repeat(49)
        assertEquals(saved, limitText(old = saved, new = saved + "b", max = 40))
        assertEquals("a".repeat(48), limitText(old = saved, new = "a".repeat(48), max = 40))
    }
}
