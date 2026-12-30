package com.example.habittracker.ui.composables

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.example.habittracker.R
import com.example.habittracker.ui.composables.colorpicker.ColorPicker
import com.example.habittracker.ui.composables.datetime.DayOfWeekPicker
import com.example.habittracker.ui.composables.options.OptionChip
import com.example.habittracker.ui.composables.options.OptionGroup
import com.example.habittracker.ui.screens.habits.model.ColorUI
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.utils.datetime.localeOf
import com.example.habittracker.ui.utils.datetime.toFullName
import com.example.habittracker.ui.utils.testTags.TestTagState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.DayOfWeek

// C-17: a color, a day and a suggestion are announced with the full name and whether they are selected
class ChoicesAccessibilityTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val locale = localeOf(context.getString(R.string.app_language))

    @Test
    fun eachColorHasItsNameAndSaysIfItIsSelected() {
        composeTestRule.setContent {
            HabitTrackerTheme {
                var selected by remember { mutableStateOf(ColorUI.BLUE) }
                ColorPicker(
                    colors = listOf(ColorUI.BLUE, ColorUI.GREEN, ColorUI.PURPLE),
                    selectedColor = selected,
                    onColorClick = { selected = it },
                    testTagState = TestTagState("Test"),
                )
            }
        }
        val blue = composeTestRule.onNodeWithContentDescription(context.getString(R.string.a11y_color_blue))
        val green = composeTestRule.onNodeWithContentDescription(context.getString(R.string.a11y_color_green))
        val purple = composeTestRule.onNodeWithContentDescription(context.getString(R.string.a11y_color_purple))

        blue.assertIsSelected()
        green.assertIsNotSelected()
        purple.assertIsNotSelected()

        green.performClick()

        green.assertIsSelected()
        blue.assertIsNotSelected()
    }

    @Test
    fun eachDayHasItsFullNameAndSaysIfItIsSelected() {
        composeTestRule.setContent {
            HabitTrackerTheme {
                DayOfWeekPicker(
                    selectedDaysOfWeek = listOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY),
                    onDayOfWeekClick = {},
                    color = ColorUI.GREEN,
                    testTagState = TestTagState("Test"),
                )
            }
        }
        DayOfWeek.entries.forEach { day ->
            val node = composeTestRule.onNodeWithContentDescription(day.toFullName(locale))
            if (day == DayOfWeek.MONDAY || day == DayOfWeek.THURSDAY) node.assertIsSelected() else node.assertIsNotSelected()
        }
    }

    @Test
    fun eachSuggestionHasItsTextAndSaysIfItIsSelected() {
        composeTestRule.setContent {
            HabitTrackerTheme {
                OptionGroup {
                    OptionChip("Have coffee", true, {}, ColorUI.PURPLE, TestTagState("Test", index = "0"))
                    OptionChip("Wake up", false, {}, ColorUI.PURPLE, TestTagState("Test", index = "1"))
                }
            }
        }
        composeTestRule.onNodeWithText("Have coffee").assertIsSelected()
        composeTestRule.onNodeWithText("Wake up").assertIsNotSelected()
    }

    // C-7 through TalkBack: the selected suggestion can still be tapped, to clear it
    @Test
    fun aSelectedSuggestionCanBeTappedByAnAccessibilityService() {
        composeTestRule.setContent {
            HabitTrackerTheme {
                OptionChip("Have coffee", true, {}, ColorUI.PURPLE, TestTagState("Test", index = "0"))
            }
        }
        val node = composeTestRule.onNodeWithText("Have coffee").fetchSemanticsNode()
        composeTestRule.runOnIdle {
            val view = (node.root as ViewRootForTest).view
            val info = view.accessibilityNodeProvider.createAccessibilityNodeInfo(node.id)!!
            assertTrue(info.isClickable)
            assertTrue(info.isChecked)
        }
    }
}
