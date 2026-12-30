package com.example.habittracker.ui.utils

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.Constraints

// Whether a text on the screen is cut. The layout that the semantics give cannot be used for this: it is built again
// with all the space the text could use, so `hasVisualOverflow` says that every short text is cut, and it wraps a text
// that does not wrap on the screen. So each text is measured again, with the same style and the same width and with no
// limit of height or lines, and what it needs is compared with what it got.

/** The texts of the screen that are cut in width, in height or in number of lines. */
fun ComposeContentTestRule.cutTexts(): List<String> =
    onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
        .fetchSemanticsNodes()
        .filter { it.layout().isCut() }
        .map { it.config.getOrNull(SemanticsProperties.Text).toString() }

private fun TextLayoutResult.isCut(): Boolean {
    val input = layoutInput
    val whole = TextMeasurer(input.fontFamilyResolver, input.density, input.layoutDirection).measure(
        text = input.text,
        style = input.style,
        softWrap = input.softWrap,
        constraints = if (input.softWrap) Constraints(maxWidth = input.constraints.maxWidth) else Constraints(),
    )
    val isCutInLines = whole.lineCount > input.maxLines
    val isCutInHeight = whole.size.height > size.height + TOLERANCE_PX
    val isCutInWidth = !input.softWrap && whole.size.width > size.width + TOLERANCE_PX
    return isCutInLines || isCutInHeight || isCutInWidth
}

private fun SemanticsNode.layout(): TextLayoutResult {
    val results = mutableListOf<TextLayoutResult>()
    config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
    return results.first()
}

private const val TOLERANCE_PX = 1
