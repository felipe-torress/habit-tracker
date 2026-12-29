package com.example.habittracker.ui.screens.habits.form.suggestions

// The groups of suggestions, in the order of the Suggestions table of spec 03.
// The order matters: when a name matches two groups, the first one wins.
enum class SuggestionGroup {
    WALKING,
    MEDITATING,
    WATER,
    READING,
    ANYTHING_ELSE,
}
