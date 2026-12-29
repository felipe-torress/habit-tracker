package com.example.habittracker.ui.screens.habits.form.suggestions

import java.text.Normalizer
import java.util.Locale

private val NOT_A_LETTER = Regex("[^\\p{L}]+")
private val ACCENTS = Regex("\\p{Mn}+")

// C-5: the group comes from the words of the name. Accents and capital letters do not matter,
// and only whole words match ("bread" does not match "read"). A name that matches no word is ANYTHING_ELSE.
// The words come from the resource suggestion_words.xml, which the screen reads and passes here.
fun suggestionGroupFor(
    name: String,
    words: Map<SuggestionGroup, List<String>>,
): SuggestionGroup {
    val nameWords = name.normalizedWords().toSet()
    return SuggestionGroup.entries.firstOrNull { group ->
        words[group].orEmpty().any { word -> word.normalized() in nameWords }
    } ?: SuggestionGroup.ANYTHING_ELSE
}

// The accents are removed before the name is split: an accent stored as its own character is not a letter,
// and would cut the word (L-47)
private fun String.normalizedWords(): List<String> = normalized().split(NOT_A_LETTER).filter { it.isNotEmpty() }

private fun String.normalized(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(ACCENTS, "")
        .lowercase(Locale.ROOT)
