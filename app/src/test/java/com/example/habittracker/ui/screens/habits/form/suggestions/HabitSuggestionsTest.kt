package com.example.habittracker.ui.screens.habits.form.suggestions

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

// C-5: the group follows the name. The words are read from the real resource file, not copied here,
// so the test fails if the file loses a word or puts one in the wrong group. It needs no phone.
class HabitSuggestionsTest {
    private val words: Map<SuggestionGroup, List<String>> by lazy { wordsFromResourceFile() }

    @Test
    fun everyWordOfBothLanguagesChoosesItsGroup() {
        val checked = words.flatMap { (group, groupWords) -> groupWords.map { group to it } }
        assertTrue("the file has words", checked.isNotEmpty())
        checked.forEach { (group, word) ->
            assertEquals("word '$word'", group, suggestionGroupFor(word, words))
        }
    }

    @Test
    fun theFileHasTheWordsOfTheSpec() {
        val expected = mapOf(
            SuggestionGroup.WALKING to listOf("walk", "caminhar", "caminhada", "andar"),
            SuggestionGroup.MEDITATING to listOf("meditate", "meditar", "meditação"),
            SuggestionGroup.WATER to listOf("water", "água"),
            SuggestionGroup.READING to listOf("read", "book", "ler", "leitura", "livro"),
        )
        assertEquals(expected, words)
    }

    @Test
    fun examplesOfTheSpec() {
        assertEquals(SuggestionGroup.WALKING, suggestionGroupFor("Go for a walk", words))
        assertEquals(SuggestionGroup.WATER, suggestionGroupFor("DRINK WATER", words))
        assertEquals(SuggestionGroup.ANYTHING_ELSE, suggestionGroupFor("Play the guitar", words))
    }

    @Test
    fun accentsAndCapitalsDoNotMatter() {
        assertEquals(SuggestionGroup.WATER, suggestionGroupFor("agua", words))
        assertEquals(SuggestionGroup.WATER, suggestionGroupFor("Água", words))
        assertEquals(SuggestionGroup.MEDITATING, suggestionGroupFor("MEDITACAO", words))
        assertEquals(SuggestionGroup.READING, suggestionGroupFor("Ler à noite", words))
    }

    // L-47: an accent stored as its own character, as in some pasted texts, must not cut the word
    @Test
    fun anAccentStoredApartDoesNotCutTheWord() {
        assertEquals(SuggestionGroup.WATER, suggestionGroupFor("A\u0301gua", words))
        assertEquals(SuggestionGroup.WATER, suggestionGroupFor("a\u0301gua", words))
        assertEquals(SuggestionGroup.MEDITATING, suggestionGroupFor("medita\u0063\u0327a\u0303o", words))
    }

    @Test
    fun onlyWholeWordsMatch() {
        assertEquals(SuggestionGroup.ANYTHING_ELSE, suggestionGroupFor("bread", words))
        assertEquals(SuggestionGroup.READING, suggestionGroupFor("read", words))
    }

    @Test
    fun punctuationSeparatesWords() {
        assertEquals(SuggestionGroup.WALKING, suggestionGroupFor("Walk, then water!", words))
    }

    @Test
    fun aNameWithTwoGroupsTakesTheFirstInTheTable() {
        assertEquals(SuggestionGroup.WATER, suggestionGroupFor("Read and water", words))
        assertEquals(SuggestionGroup.WALKING, suggestionGroupFor("Water after a walk", words))
    }

    @Test
    fun emptyNameIsAnythingElse() {
        assertEquals(SuggestionGroup.ANYTHING_ELSE, suggestionGroupFor("   ", words))
    }

    private fun wordsFromResourceFile(): Map<SuggestionGroup, List<String>> {
        val file = File("src/main/res/values/suggestion_words.xml")
        val arrays = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
            .getElementsByTagName("string-array")
        return (0 until arrays.length).associate { index ->
            val array = arrays.item(index) as Element
            val group = SuggestionGroup.valueOf(
                array.getAttribute("name").removePrefix("suggestion_words_").uppercase(),
            )
            val items = array.getElementsByTagName("item")
            group to (0 until items.length).map { items.item(it).textContent.trim() }
        }
    }
}
