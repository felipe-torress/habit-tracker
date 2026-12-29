package com.example.habittracker.ui.screens.habits.form.suggestions

import android.content.Context
import com.example.habittracker.R
import com.example.habittracker.ui.screens.habits.form.HabitQuestion
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject

/**
 * The options that the suggestions give for a question, for a name. The form view model uses it to know whether a
 * saved answer is one of them. It reads the same resources as the step does.
 */
interface HabitSuggestions {
    fun optionsOf(
        question: HabitQuestion,
        name: String,
    ): List<String>
}

class ResourceHabitSuggestions @Inject constructor(
    @ApplicationContext private val context: Context,
) : HabitSuggestions {
    override fun optionsOf(
        question: HabitQuestion,
        name: String,
    ): List<String> {
        val resources = context.resources
        val words = mapOf(
            SuggestionGroup.WALKING to resources.getStringArray(R.array.suggestion_words_walking).toList(),
            SuggestionGroup.MEDITATING to resources.getStringArray(R.array.suggestion_words_meditating).toList(),
            SuggestionGroup.WATER to resources.getStringArray(R.array.suggestion_words_water).toList(),
            SuggestionGroup.READING to resources.getStringArray(R.array.suggestion_words_reading).toList(),
        )
        val group = suggestionGroupFor(name, words)
        val arrayId = when (question) {
            HabitQuestion.PREPARATION -> group.nightBeforeResource()
            HabitQuestion.TRIGGER -> R.array.suggestions_trigger
            HabitQuestion.TWO_MINUTE_VERSION -> group.twoMinuteResource()
        }
        return resources.getStringArray(arrayId).toList()
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class HabitSuggestionsModule {
    @Binds
    abstract fun bindHabitSuggestions(impl: ResourceHabitSuggestions): HabitSuggestions
}

// The texts of the groups, read from the resources. Each group has its own night before and two minute answers
internal fun SuggestionGroup.nightBeforeResource(): Int =
    when (this) {
        SuggestionGroup.WALKING -> R.array.suggestions_walking_night_before
        SuggestionGroup.MEDITATING -> R.array.suggestions_meditating_night_before
        SuggestionGroup.WATER -> R.array.suggestions_water_night_before
        SuggestionGroup.READING -> R.array.suggestions_reading_night_before
        SuggestionGroup.ANYTHING_ELSE -> R.array.suggestions_anything_else_night_before
    }

internal fun SuggestionGroup.twoMinuteResource(): Int =
    when (this) {
        SuggestionGroup.WALKING -> R.array.suggestions_walking_two_minute
        SuggestionGroup.MEDITATING -> R.array.suggestions_meditating_two_minute
        SuggestionGroup.WATER -> R.array.suggestions_water_two_minute
        SuggestionGroup.READING -> R.array.suggestions_reading_two_minute
        SuggestionGroup.ANYTHING_ELSE -> R.array.suggestions_anything_else_two_minute
    }
