package com.example.habittracker.ui.screens.habits.form

import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.habittracker.MainActivity
import com.example.habittracker.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource

// C-16: with the real keyboard of the phone open, the part of the form that scrolls ends above it, and the field in use
// is whole inside that part. One field of each step.
class KeyboardTest {
    // An emulator with the keyboard of the computer does not show the one of the screen without this setting
    private val screenKeyboard = object : ExternalResource() {
        private var original = "null"

        override fun before() {
            original = shell("settings get secure $SETTING")
            shell("settings put secure $SETTING 1")
        }

        override fun after() {
            if (original == "null") {
                shell("settings delete secure $SETTING")
            } else {
                shell("settings put secure $SETTING $original")
            }
        }
    }

    @get:Rule(order = 0)
    val keyboard = screenKeyboard

    @get:Rule(order = 1)
    val app = createAndroidComposeRule<MainActivity>()

    @Test
    fun theGoalFieldOfTheFirstStepIsAboveTheKeyboard() {
        app.openNewHabit()

        app.onNodeWithTag("NewHabitGoalTextField").performScrollTo().performClick()
        waitForKeyboard()

        assertAboveKeyboard("NewHabitGoalTextFieldContainer")
        app.onNodeWithText(appString(R.string.habit_form_continue)).assertDoesNotExist()
    }

    // The field of the last question is low on the screen, and opens with an animation while it takes the focus
    @Test
    fun theOwnAnswerOfTheSecondStepIsAboveTheKeyboard() {
        app.openNewHabit()
        app.typeAndClose("NewHabitNameTextField", "Walk")
        app.chooseTime("NewHabitTimeField")
        app.clickWhenShown(appString(R.string.habit_form_continue))
        app.waitFor(hasTestTag("MakeItEasyWriteYourOwn"))

        app.onAllNodesWithTag("MakeItEasyWriteYourOwn")[2].performScrollTo().performClick()
        app.waitFor(hasTestTag("MakeItEasyOwnAnswerTextField"))
        waitForKeyboard()

        assertAboveKeyboard("MakeItEasyOwnAnswerTextFieldContainer")
        app.onNodeWithText(appString(R.string.habit_easier_save)).assertDoesNotExist()
    }

    private fun keyboardHeight(): Int =
        ViewCompat.getRootWindowInsets(app.activity.window.decorView)
            ?.getInsets(WindowInsetsCompat.Type.ime())
            ?.bottom ?: 0

    // The keyboard slides in: it is open when its height stops changing
    private fun waitForKeyboard() {
        var last = 0
        app.waitUntil(10_000L) {
            Thread.sleep(300)
            val height = keyboardHeight()
            val isStill = height > 0 && height == last
            last = height
            isStill
        }
        app.waitForIdle()
    }

    private fun assertAboveKeyboard(fieldTag: String) {
        val keyboardTop = app.onRoot().fetchSemanticsNode().size.height - keyboardHeight()
        val scrolling = app.onNode(hasScrollAction()).fetchSemanticsNode()
        val field = app.onNodeWithTag(fieldTag).fetchSemanticsNode()

        assertTrue("The part that scrolls goes under the keyboard", scrolling.boundsInRoot.bottom <= keyboardTop)
        assertEquals("The field is cut", field.size.height.toFloat(), field.boundsInRoot.height, 1f)
        assertTrue("The field is under the keyboard", field.boundsInRoot.bottom <= keyboardTop)
    }

    private companion object {
        const val SETTING = "show_ime_with_hard_keyboard"
    }
}
