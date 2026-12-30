package com.example.habittracker.ui.composables.input

import java.text.BreakIterator

/** Characters as the person sees them: an emoji of two code units counts as one. */
fun String.characterCount(): Int {
    val iterator = BreakIterator.getCharacterInstance()
    iterator.setText(this)
    var count = 0
    while (iterator.next() != BreakIterator.DONE) count++
    return count
}

private fun String.takeCharacters(max: Int): String {
    val iterator = BreakIterator.getCharacterInstance()
    iterator.setText(this)
    val end = iterator.next(max)
    return if (end == BreakIterator.DONE) this else substring(0, end)
}

/**
 * The text of a field after a change from [old] to [new], with a limit of [max] characters. Typing stops at
 * the limit. A longer text saved before is kept whole, and can only get shorter.
 */
fun limitText(
    old: String,
    new: String,
    max: Int,
): String {
    val newCount = new.characterCount()
    return when {
        newCount <= max || newCount <= old.characterCount() -> new
        old.characterCount() >= max -> old
        else -> new.takeCharacters(max)
    }
}
