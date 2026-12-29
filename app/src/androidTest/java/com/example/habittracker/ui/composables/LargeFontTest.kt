package com.example.habittracker.ui.composables

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.example.habittracker.R
import com.example.habittracker.ui.composables.datetime.DayOfWeekPicker
import com.example.habittracker.ui.composables.datetime.TimeField
import com.example.habittracker.ui.composables.input.HabitTrackerTextField
import com.example.habittracker.ui.composables.options.OptionChip
import com.example.habittracker.ui.composables.options.OptionGroup
import com.example.habittracker.ui.composables.options.WriteYourOwnChip
import com.example.habittracker.ui.composables.rows.StepRow
import com.example.habittracker.ui.screens.habits.form.steps.MakeItEasierStep
import com.example.habittracker.ui.screens.habits.form.steps.NewHabitStep
import com.example.habittracker.ui.screens.habits.model.ColorUI
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.utils.cutTexts
import com.example.habittracker.ui.utils.previews.Mocks
import com.example.habittracker.ui.utils.testTags.TestTagState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalTime

// C-16: with the font at 200% and 40 characters, the shared components cut no text and nothing overlaps.
// The Habits screen and the two steps of the form are checked with their own screens.
class LargeFontTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val fortyCharacters = "Walk the dog around the lake before work"

    // The two steps of the form, with the font at 200%: the same checks as the components above. Each step scrolls by
    // itself, so each one has its own test
    @Test
    fun theFirstStepOfTheFormCutsNoTextAndOverlapsNothingAtTwiceTheFontSize() {
        setContentAtTwiceTheFontSize {
            NewHabitStep(
                draft = Mocks.habitFormDraft_newFilled.copy(name = fortyCharacters),
                isContinueEnabled = true,
                isTimePickerVisible = false,
                isKeyboardOpen = false,
                onNameChange = {},
                onGoalChange = {},
                onColorClick = {},
                onDayClick = {},
                onTimeClick = {},
                onTimePickerDismiss = {},
                onTimePickerConfirm = {},
                onContinueClick = {},
                onTitleVisibilityChange = {},
            )
        }

        assertNoCutAndNoOverlap()
    }

    @Test
    fun theSecondStepOfTheFormCutsNoTextAndOverlapsNothingAtTwiceTheFontSize() {
        setContentAtTwiceTheFontSize {
            MakeItEasierStep(
                draft = Mocks.habitFormDraft_easierFilled.copy(name = fortyCharacters),
                isSaving = false,
                isSaveFailed = true,
                isKeyboardOpen = false,
                onTitleVisibilityChange = {},
                onAnswerClick = { _, _ -> },
                onWriteOwnClick = {},
                onOwnTextChange = {},
                onOwnConfirm = {},
                onAddTaskClick = {},
                onTaskClick = {},
                onSaveClick = {},
            )
        }

        assertNoCutAndNoOverlap()
    }

    // Frame 8c: the chips of an answer keep a gap between their rows, also when they grow with the font. From the text
    // of one row to the text of the next there are 8 and 8 inside the two chips, and the 12 between them
    @Test
    fun theRowsOfOptionsStayApartAtTwiceTheFontSize() {
        setContentAtTwiceTheFontSize {
            OptionGroup {
                OptionChip(fortyCharacters, false, {}, ColorUI.BLUE, TestTagState("Test").index(0))
                OptionChip(fortyCharacters.reversed(), false, {}, ColorUI.BLUE, TestTagState("Test").index(1))
            }
        }

        val first = composeTestRule.onNodeWithText(fortyCharacters, useUnmergedTree = true).fetchSemanticsNode()
        val second = composeTestRule.onNodeWithText(fortyCharacters.reversed(), useUnmergedTree = true).fetchSemanticsNode()
        val gap = second.boundsInRoot.top - first.boundsInRoot.bottom
        val expected = with(composeTestRule.density) { 28.dp.toPx() }
        assertTrue("The texts of the two rows are $gap apart, and not $expected", gap >= expected - 1f)
    }

    private fun setContentAtTwiceTheFontSize(content: @Composable () -> Unit) {
        composeTestRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                HabitTrackerTheme {
                    content()
                }
            }
        }
    }

    @Test
    fun noTextIsCutAndNothingOverlapsAtTwiceTheFontSize() {
        composeTestRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                HabitTrackerTheme {
                    val tags = TestTagState("Test")
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        HabitTrackerTextField(
                            value = fortyCharacters,
                            onValueChange = {},
                            label = "Name",
                            testTagState = tags,
                        )
                        DayOfWeekPicker(DayOfWeek.entries, {}, ColorUI.BLUE, tags)
                        TimeField(time = LocalTime.of(7, 0), onClick = {}, testTagState = tags)
                        OptionGroup {
                            OptionChip(fortyCharacters, true, {}, ColorUI.BLUE, tags.index(0))
                            OptionChip("Wake up", false, {}, ColorUI.BLUE, tags.index(1))
                            WriteYourOwnChip(onClick = {}, testTagState = tags)
                        }
                        StepRow(R.drawable.ic_clock_20dp, "07:00", fortyCharacters, ColorUI.BLUE, tags, onClick = {})
                    }
                }
            }
        }

        assertNoCutAndNoOverlap()
    }

    private fun assertNoCutAndNoOverlap() {
        assertEquals("Cut texts", emptyList<String>(), composeTestRule.cutTexts())

        // The things a person can tap or type in, one below or beside the other
        val targets = composeTestRule
            .onAllNodes(
                SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick),
            )
            .fetchSemanticsNodes()
        targets.forEachIndexed { index, first ->
            targets.drop(index + 1).forEach { second ->
                // Two things that scroll together are compared where they are, seen or not. A thing that scrolls and
                // one that is fixed are compared by what is seen of them, as one passes under the other
                val overlap = if (first.isInScroll() == second.isInScroll()) {
                    first.wholeBounds().overlapArea(second.wholeBounds())
                } else {
                    first.boundsInRoot.overlapArea(second.boundsInRoot)
                }
                assertTrue("Overlap between ${first.id} and ${second.id}", overlap <= 0f)
            }
        }
    }

    private fun SemanticsNode.isInScroll(): Boolean =
        generateSequence(parent) { it.parent }
            .any { it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null }

    private fun SemanticsNode.wholeBounds(): Rect = Rect(positionInRoot, size.toSize())

    private fun Rect.overlapArea(other: Rect): Float {
        val width = minOf(right, other.right) - maxOf(left, other.left)
        val height = minOf(bottom, other.bottom) - maxOf(top, other.top)
        return if (width > 0f && height > 0f) width * height else 0f
    }
}
