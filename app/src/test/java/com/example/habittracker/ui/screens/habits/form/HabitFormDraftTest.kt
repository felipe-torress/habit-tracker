package com.example.habittracker.ui.screens.habits.form

import com.example.data.model.Habit
import com.example.data.model.HabitColor
import com.example.data.model.HabitTask
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.ZonedDateTime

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

    // C-16: a saved name longer than the limit is too long only once it is edited
    @Test
    fun aSavedNameIsTooLongOnlyWhenItIsEdited() {
        val saved = "W".repeat(41)
        val draft = HabitFormDraft(habitId = "habit-1", name = saved, keptName = saved)

        assertFalse(draft.isNameTooLong())
        assertTrue(draft.copy(time = LocalTime.of(7, 0)).canContinue())
        assertTrue(draft.copy(name = "V".repeat(41), time = LocalTime.of(7, 0)).isNameTooLong())
        assertFalse(draft.copy(name = "V".repeat(41), time = LocalTime.of(7, 0)).canContinue())
    }

    // A saved answer among the suggestions is only selected. Any other saved answer is also the person's own
    @Test
    fun aSavedAnswerIsOwnOnlyWhenItIsNotASuggestion() {
        val draft = HabitFormDraft.fromHabit(habit(trigger = "Wake up", twoMinute = "Feed the cat")) { question ->
            if (question == HabitQuestion.TRIGGER) listOf("Wake up") else emptyList()
        }

        assertEquals(HabitAnswer(selected = "Wake up"), draft.trigger)
        assertEquals(HabitAnswer(selected = "Feed the cat", written = "Feed the cat"), draft.twoMinuteVersion)
    }

    // An edit keeps the creation date of the habit and of each task, so saving it again changes none of them
    @Test
    fun anEditKeepsTheDatesOfTheHabitAndOfItsTasks() {
        val habit = habit(trigger = null, twoMinute = null)
        val draft = HabitFormDraft.fromHabit(habit) { emptyList() }
        val now = ZonedDateTime.of(2026, 12, 29, 10, 0, 0, 0, ZoneOffset.UTC)

        val saved = draft.toHabit(now)

        assertEquals(habit.createdAt, saved.createdAt)
        assertEquals(habit.tasks, saved.tasks)
        assertEquals(now, saved.updatedAt)
    }

    private fun habit(
        trigger: String?,
        twoMinute: String?,
    ): Habit {
        val createdAt = ZonedDateTime.of(2026, 12, 1, 8, 0, 0, 0, ZoneOffset.UTC)
        return Habit(
            id = "habit-1",
            name = "Walk",
            createdAt = createdAt,
            updatedAt = createdAt,
            color = HabitColor.GREEN,
            daysOfWeek = listOf(DayOfWeek.MONDAY),
            time = LocalTime.of(7, 0),
            dailyGoal = null,
            preparationStep = null,
            trigger = trigger,
            twoMinuteVersion = twoMinute,
            goals = emptyList(),
            tasks = listOf(
                HabitTask(
                    id = "task-1",
                    habitId = "habit-1",
                    name = "Stretch",
                    time = LocalTime.of(6, 50),
                    createdAt = createdAt.plusMinutes(5),
                    updatedAt = createdAt.plusMinutes(7),
                ),
            ),
        )
    }
}
