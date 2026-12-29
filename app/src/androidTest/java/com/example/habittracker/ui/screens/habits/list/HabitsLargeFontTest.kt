package com.example.habittracker.ui.screens.habits.list

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import com.example.habittracker.ui.screens.habits.model.ColorUI
import com.example.habittracker.ui.screens.habits.model.HabitUIData
import com.example.habittracker.ui.theme.HabitTrackerTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalTime

// C-16: with the font at 200% and 40 characters, the Habits screen cuts no text, the cards do not overlap
// each other, and the add button does not cover the last card when the list is scrolled to the end.
class HabitsLargeFontTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val fortyCharacters = "Walk the dog around the lake before work"

    private val listTag = "HabitsListScreenHabitsList"
    private val addButtonTag = "HabitsListScreenAddHabitButton"

    private fun cardTag(index: Int) = "HabitsListScreenHabitCard$index"

    private fun habit(id: String) =
        HabitUIData(
            id = id,
            name = fortyCharacters,
            daysOfWeek = listOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
            tasks = emptyList(),
            color = ColorUI.BLUE,
            time = LocalTime.of(18, 0),
            dailyGoal = null,
            preparationStep = "Shoes and clothes by the door, and the bag ready on the chair",
            trigger = null,
            twoMinuteVersion = null,
        )

    private fun setScreen(uiState: HabitsListUIState) {
        composeTestRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                HabitTrackerTheme {
                    HabitsListScreen(
                        uiState = uiState,
                        onRefresh = {},
                        onAddHabitClick = {},
                        onHabitClick = {},
                    )
                }
            }
        }
    }

    @Test
    fun habitsWithLongNamesAndAnswersAreNotCutAndTheCardsDoNotOverlap() {
        setScreen(HabitsListUIState.Success(habits = listOf(habit("1"), habit("2"), habit("3"), habit("4"))))

        assertNoCutText()

        // At the top of the list, the first two cards, one below the other
        val first = bounds(cardTag(0))
        val second = bounds(cardTag(1))
        assertTrue("Cards 0 and 1 overlap", first.overlapArea(second) <= 0f)
    }

    @Test
    fun theAddButtonDoesNotCoverTheLastCardWhenTheListIsScrolledToTheEnd() {
        setScreen(HabitsListUIState.Success(habits = listOf(habit("1"), habit("2"), habit("3"), habit("4"))))

        composeTestRule.onNodeWithTag(listTag).performScrollToIndex(3)

        // The last two cards are on the screen now, and the button is over the list
        val secondLast = bounds(cardTag(2))
        val last = bounds(cardTag(3))
        val button = bounds(addButtonTag)

        assertTrue("Cards 2 and 3 overlap", secondLast.overlapArea(last) <= 0f)
        assertTrue("The add button covers the last card", last.overlapArea(button) <= 0f)
        assertTrue("The last card is not above the button", last.bottom <= button.top)
    }

    @Test
    fun invitationAndAddButtonAreNotCutAndDoNotOverlapAtTwiceTheFontSize() {
        setScreen(HabitsListUIState.NoHabits)

        assertNoCutText()

        val description = bounds("HabitsListScreenEmptyDescription")
        val button = bounds(addButtonTag)
        assertTrue("The add button covers the description", description.overlapArea(button) <= 0f)
    }

    // Returns the bounds of the first node with the tag, and fails when it is not on the screen
    private fun bounds(tag: String): Rect {
        val nodes = composeTestRule.onAllNodesWithTag(tag).fetchSemanticsNodes()
        assertNotNull("No node with the tag $tag", nodes.firstOrNull())
        return nodes.first().boundsInRoot
    }

    private fun assertNoCutText() {
        val texts = composeTestRule
            .onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
            .fetchSemanticsNodes()
        texts.forEach { node -> assertFalse("Cut: ${node.textOrNull()}", node.layout().hasVisualOverflow) }
    }

    private fun Rect.overlapArea(other: Rect): Float {
        val width = minOf(right, other.right) - maxOf(left, other.left)
        val height = minOf(bottom, other.bottom) - maxOf(top, other.top)
        return if (width > 0f && height > 0f) width * height else 0f
    }

    private fun SemanticsNode.layout(): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
        return results.first()
    }

    private fun SemanticsNode.textOrNull() = config.getOrNull(SemanticsProperties.Text)
}
