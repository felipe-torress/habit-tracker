package com.example.habittracker.ui.utils

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

// The check of cut texts of the large font tests, tried on texts that are cut on purpose and on texts that are whole
class TextCutTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val sentence = "Walk the dog around the lake before work"

    @Test
    fun aTextWiderThanItsPlaceIsCut() {
        assertCut { Text(sentence, softWrap = false, modifier = Modifier.width(60.dp)) }
    }

    @Test
    fun aTextTallerThanItsPlaceIsCut() {
        assertCut { Text(sentence, modifier = Modifier.width(60.dp).height(30.dp)) }
    }

    @Test
    fun aTextWithMoreLinesThanAllowedIsCut() {
        assertCut { Text(sentence, maxLines = 1, modifier = Modifier.width(60.dp)) }
    }

    @Test
    fun aTextThatEndsInDotsIsCut() {
        assertCut { Text(sentence, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(60.dp)) }
    }

    @Test
    fun wholeTextsAreNotCut() {
        composeTestRule.setContent {
            Box {
                Text("Name")
                Text("Wake up", textAlign = TextAlign.Center, modifier = Modifier.width(200.dp))
                Text("07:00", textAlign = TextAlign.End, modifier = Modifier.width(200.dp))
                Text(sentence, textAlign = TextAlign.Center, modifier = Modifier.width(60.dp))
            }
        }

        assertEquals(emptyList<String>(), composeTestRule.cutTexts())
    }

    private fun assertCut(content: @Composable () -> Unit) {
        composeTestRule.setContent(content)

        assertEquals(1, composeTestRule.cutTexts().size)
    }
}
