package com.example.habittracker.ui.screens.habits.form.suggestions

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringArrayResource
import com.example.habittracker.R

/** The words of each group, read from `suggestion_words.xml`, for [suggestionGroupFor]. */
@Composable
fun suggestionWords(): Map<SuggestionGroup, List<String>> =
    mapOf(
        SuggestionGroup.WALKING to stringArrayResource(R.array.suggestion_words_walking).toList(),
        SuggestionGroup.MEDITATING to stringArrayResource(R.array.suggestion_words_meditating).toList(),
        SuggestionGroup.WATER to stringArrayResource(R.array.suggestion_words_water).toList(),
        SuggestionGroup.READING to stringArrayResource(R.array.suggestion_words_reading).toList(),
    )
