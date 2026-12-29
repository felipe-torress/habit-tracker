package com.example.habittracker.ui.screens.habits.form

import org.junit.Assert.assertEquals
import org.junit.Test

// C-5: the options of a question are the suggestions, plus the selected answer and the written one when they are not
// among them. So a selected suggestion stays when the name changes the group.
class HabitFormDraftTest {
    private val suggestions = listOf("Book on the pillow", "Charge the e-reader")

    @Test
    fun aSelectedSuggestionOfAnotherGroupStaysAsAnOption() {
        val answer = HabitAnswer(selected = "Charge headphones")

        assertEquals(suggestions + "Charge headphones", suggestions.withOwnAnswer(answer))
    }

    @Test
    fun theSelectedAndTheWrittenAnswerBothStay() {
        val answer = HabitAnswer(selected = "Charge headphones", written = "Feed the cat")

        assertEquals(suggestions + "Charge headphones" + "Feed the cat", suggestions.withOwnAnswer(answer))
    }

    @Test
    fun anAnswerThatIsSelectedAndWrittenShowsOnce() {
        val answer = HabitAnswer(selected = "Feed the cat", written = "Feed the cat")

        assertEquals(suggestions + "Feed the cat", suggestions.withOwnAnswer(answer))
    }

    @Test
    fun aSelectedSuggestionOfTheGroupIsNotRepeated() {
        val answer = HabitAnswer(selected = "Book on the pillow")

        assertEquals(suggestions, suggestions.withOwnAnswer(answer))
    }

    @Test
    fun aClearedWrittenAnswerStaysAsAnOption() {
        val answer = HabitAnswer(selected = null, written = "Feed the cat")

        assertEquals(suggestions + "Feed the cat", suggestions.withOwnAnswer(answer))
    }

    @Test
    fun withNoAnswerOnlyTheSuggestionsShow() {
        assertEquals(suggestions, suggestions.withOwnAnswer(HabitAnswer()))
    }
}
