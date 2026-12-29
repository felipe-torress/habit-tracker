package com.example.habittracker.ui.screens.habits.form

import com.example.data.model.Habit
import com.example.data.model.HabitColor
import com.example.data.model.HabitTask
import com.example.habittracker.ui.composables.input.characterCount
import java.io.Serializable
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZonedDateTime

// The draft of the habit form. It is kept in the SavedStateHandle, so it is Serializable. Nothing in it is logged.
// The step, the fields, the open "Write your own" field and the tasks are all here, so that the state of the
// form is the same after the system closes the app.

enum class HabitFormStep { NEW_HABIT, MAKE_IT_EASIER }

enum class HabitQuestion { PREPARATION, TRIGGER, TWO_MINUTE_VERSION }

/** The answer to one question: the option chosen, and the text the person wrote for their own answer. */
data class HabitAnswer(
    val selected: String? = null,
    val written: String? = null,
) : Serializable

data class TaskDraft(
    val id: String,
    val name: String,
    val time: LocalTime,
) : Serializable

/** The open field of "Write your own", for one question, with the text typed so far. */
data class OwnAnswerEdit(
    val question: HabitQuestion,
    val text: String,
) : Serializable

data class HabitFormDraft(
    val habitId: String,
    val step: HabitFormStep = HabitFormStep.NEW_HABIT,
    val name: String = "",
    val goal: String = "",
    val color: HabitColor = HabitColor.BLUE,
    val days: List<DayOfWeek> = DayOfWeek.entries.toList(),
    val time: LocalTime? = null,
    val preparation: HabitAnswer = HabitAnswer(),
    val trigger: HabitAnswer = HabitAnswer(),
    val twoMinuteVersion: HabitAnswer = HabitAnswer(),
    val tasks: List<TaskDraft> = emptyList(),
    val ownField: OwnAnswerEdit? = null,
) : Serializable {
    fun answerOf(question: HabitQuestion): HabitAnswer =
        when (question) {
            HabitQuestion.PREPARATION -> preparation
            HabitQuestion.TRIGGER -> trigger
            HabitQuestion.TWO_MINUTE_VERSION -> twoMinuteVersion
        }

    fun withAnswer(
        question: HabitQuestion,
        answer: HabitAnswer,
    ): HabitFormDraft =
        when (question) {
            HabitQuestion.PREPARATION -> copy(preparation = answer)
            HabitQuestion.TRIGGER -> copy(trigger = answer)
            HabitQuestion.TWO_MINUTE_VERSION -> copy(twoMinuteVersion = answer)
        }

    /** A name and a time are needed to go on. The limit is the typing limit, so a name never gets longer here. */
    fun canContinue(): Boolean = name.trim().isNotEmpty() && name.characterCount() <= MAX_NAME_LENGTH && time != null

    /** Whether something would be lost by leaving: any field changed, or an answer being typed. */
    fun hasChangesFrom(initial: HabitFormDraft): Boolean {
        val typed = ownField?.text?.trim().orEmpty().isNotEmpty()
        return typed || withoutStepAndField() != initial.withoutStepAndField()
    }

    private fun withoutStepAndField(): HabitFormDraft = copy(step = HabitFormStep.NEW_HABIT, ownField = null)

    /** The habit as it is saved: texts trimmed, an empty goal is no goal, and the days in the order of the week. */
    fun toHabit(
        now: ZonedDateTime,
        createdAt: ZonedDateTime = now,
    ): Habit =
        Habit(
            id = habitId,
            name = name.trim(),
            createdAt = createdAt,
            updatedAt = now,
            color = color,
            daysOfWeek = days.sorted(),
            time = requireNotNull(time) { "The time is needed to save" },
            dailyGoal = goal.trim().ifEmpty { null },
            preparationStep = preparation.selected,
            trigger = trigger.selected,
            twoMinuteVersion = twoMinuteVersion.selected,
            goals = emptyList(),
            tasks = tasks.map { task ->
                HabitTask(
                    id = task.id,
                    habitId = habitId,
                    name = task.name.trim(),
                    time = task.time,
                    createdAt = now,
                    updatedAt = now,
                )
            },
        )

    companion object {
        const val MAX_NAME_LENGTH = 40
        const val MAX_GOAL_LENGTH = 60
        const val MAX_ANSWER_LENGTH = 60
    }
}

/**
 * The options shown for a question: the suggestions, then the selected answer and the one the person wrote, when they
 * are not among them. That is how a selected answer stays when the name changes the suggestions.
 */
fun List<String>.withOwnAnswer(answer: HabitAnswer): List<String> =
    (this + listOfNotNull(answer.selected, answer.written).filter { it.isNotBlank() }).distinct()
