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

/** A task of the form. A saved task keeps its own dates, so an edit does not change them. */
data class TaskDraft(
    val id: String,
    val name: String,
    val time: LocalTime,
    val createdAt: ZonedDateTime,
    val updatedAt: ZonedDateTime,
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
    // The date the habit was created, when it is being edited. Null for a new habit
    val createdAt: ZonedDateTime? = null,
    // The name as it was saved. A longer one is kept whole until the person edits it (C-16)
    val keptName: String? = null,
) : Serializable {
    /** True when the form edits a saved habit, and false for a new one. */
    val isEdit: Boolean get() = createdAt != null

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

    /** A name longer than the limit, unless it is the saved name and the person has not changed it. */
    fun isNameTooLong(): Boolean = name.characterCount() > MAX_NAME_LENGTH && name != keptName

    /** A name and a time are needed to go on. A name that is too long, once edited, waits until it fits. */
    fun canContinue(): Boolean = name.trim().isNotEmpty() && !isNameTooLong() && time != null

    /** Whether something would be lost by leaving: any field changed, or an answer being typed. */
    fun hasChangesFrom(initial: HabitFormDraft): Boolean {
        val typed = ownField?.text?.trim().orEmpty().isNotEmpty()
        return typed || withoutStepAndField() != initial.withoutStepAndField()
    }

    private fun withoutStepAndField(): HabitFormDraft = copy(step = HabitFormStep.NEW_HABIT, ownField = null)

    /**
     * The habit as it is saved: texts trimmed, an empty goal is no goal, and the days in the order of the week.
     * An edit keeps the creation date and the dates of each task. The goals are not sent: the repository does
     * not change them when a habit is saved.
     */
    fun toHabit(now: ZonedDateTime): Habit =
        Habit(
            id = habitId,
            name = name.trim(),
            createdAt = createdAt ?: now,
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
                    createdAt = task.createdAt,
                    updatedAt = task.updatedAt,
                )
            },
        )

    companion object {
        const val MAX_NAME_LENGTH = 40
        const val MAX_GOAL_LENGTH = 60
        const val MAX_ANSWER_LENGTH = 60

        /**
         * The draft of a saved habit, as the form opens it. An answer that is not among [suggestionsOf] for its
         * question is the person's own answer: it is written and selected, so it stays an option after a clear.
         */
        fun fromHabit(
            habit: Habit,
            suggestionsOf: (HabitQuestion) -> List<String>,
        ): HabitFormDraft =
            HabitFormDraft(
                habitId = habit.id,
                name = habit.name,
                goal = habit.dailyGoal.orEmpty(),
                color = habit.color,
                days = habit.daysOfWeek,
                time = habit.time,
                preparation = savedAnswer(habit.preparationStep, suggestionsOf(HabitQuestion.PREPARATION)),
                trigger = savedAnswer(habit.trigger, suggestionsOf(HabitQuestion.TRIGGER)),
                twoMinuteVersion = savedAnswer(habit.twoMinuteVersion, suggestionsOf(HabitQuestion.TWO_MINUTE_VERSION)),
                tasks = habit.tasks.sortedBy { it.createdAt }.map { task ->
                    TaskDraft(
                        id = task.id,
                        name = task.name,
                        time = task.time,
                        createdAt = task.createdAt,
                        updatedAt = task.updatedAt,
                    )
                },
                createdAt = habit.createdAt,
                keptName = habit.name,
            )

        private fun savedAnswer(
            saved: String?,
            suggestions: List<String>,
        ): HabitAnswer =
            when {
                saved.isNullOrEmpty() -> HabitAnswer()
                saved in suggestions -> HabitAnswer(selected = saved)
                else -> HabitAnswer(selected = saved, written = saved)
            }
    }
}

/**
 * The options shown for a question: the suggestions, then the selected answer and the one the person wrote, when they
 * are not among them. That is how a selected answer stays when the name changes the suggestions.
 */
fun List<String>.withOwnAnswer(answer: HabitAnswer): List<String> =
    (this + listOfNotNull(answer.selected, answer.written).filter { it.isNotBlank() }).distinct()
