package com.example.habittracker.ui.screens.habits.form

import android.os.SystemClock
import android.view.InputDevice
import android.view.KeyCharacterMap
import android.view.KeyEvent
import android.view.Window
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.example.habittracker.MainActivity
import com.example.habittracker.R
import org.junit.Rule
import org.junit.Test
import java.util.concurrent.CountDownLatch

// C-1, C-6 and C-20: Enter on a physical keyboard ends the typing and does nothing else. It does not reach the arrow
// of the screen, which would ask to discard what was typed, or leave. The key is held for a moment, as a person does:
// with a press and a release in the same instant, the keyboard app can lose or swap them (L-83)
class EnterKeyTest {
    @get:Rule
    val app = createAndroidComposeRule<MainActivity>()

    @Test
    fun enterInTheNameOfTheHabitOnlyEndsTheTyping() {
        app.openNewHabit()

        typeAndPressEnter("NewHabitNameTextField", "Walk")

        assertNothingElseHappened("NewHabitNameTextField", "Walk")
    }

    @Test
    fun enterInTheOwnAnswerOnlySelectsIt() {
        app.openNewHabit()
        app.typeAndClose("NewHabitNameTextField", "Walk")
        app.chooseTime("NewHabitTimeField")
        app.clickWhenShown(appString(R.string.habit_form_continue))
        app.waitFor(hasTestTag("MakeItEasyWriteYourOwn"))
        app.onAllNodesWithTag("MakeItEasyWriteYourOwn")[1].performScrollTo().performClick()
        app.waitFor(hasTestTag("MakeItEasyOwnAnswerTextField"))

        typeAndPressEnter("MakeItEasyOwnAnswerTextField", "Feed the cat")

        app.onNodeWithText(appString(R.string.habit_form_discard_title)).assertDoesNotExist()
        app.onNodeWithTag("MakeItEasyOwnAnswerTextField").assertDoesNotExist()
        app.onAllNodesWithTag("MakeItEasyWriteYourOwn")[0].assertExists()
        app.onNode(hasText("Feed the cat") and isSelectable())
            .assertIsSelected()
    }

    @Test
    fun enterInTheNameOfATaskOnlyEndsTheTyping() {
        app.openNewHabit()
        app.typeAndClose("NewHabitNameTextField", "Walk")
        app.chooseTime("NewHabitTimeField")
        app.clickWhenShown(appString(R.string.habit_form_continue))
        app.clickWhenShown(appString(R.string.task_entry_screen_confirm_add_task_button_title_add))
        app.waitFor(hasTestTag("TaskEntryScreenTaskNameTextField"))

        typeAndPressEnter("TaskEntryScreenTaskNameTextField", "Stretch")

        assertNothingElseHappened("TaskEntryScreenTaskNameTextField", "Stretch")
    }

    private fun typeAndPressEnter(
        fieldTag: String,
        text: String,
    ) {
        app.onNodeWithTag(fieldTag).performClick()
        app.typeIn(fieldTag, text)
        app.onNodeWithTag(fieldTag).assertIsFocused()
        pressEnterAndWaitForItsRelease()
    }

    // The key passes by the keyboard app before it reaches the window, so it can arrive after it was sent. The check
    // waits for the release, because that is what presses the button that has the focus
    private fun pressEnterAndWaitForItsRelease() {
        val released = CountDownLatch(1)
        app.runOnUiThread {
            val window = app.activity.window
            val original = window.callback
            window.callback = object : Window.Callback by original {
                override fun dispatchKeyEvent(event: KeyEvent): Boolean {
                    val handled = original.dispatchKeyEvent(event)
                    val isRelease = event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_UP
                    if (isRelease) released.countDown()
                    return handled
                }
            }
        }

        val pressedAt = SystemClock.uptimeMillis()
        injectEnter(KeyEvent.ACTION_DOWN, pressedAt)
        SystemClock.sleep(HOLD_MILLIS)
        injectEnter(KeyEvent.ACTION_UP, pressedAt)

        app.waitUntil(TIMEOUT_MILLIS) { released.count == 0L }
        app.waitForIdle()
    }

    private fun injectEnter(
        action: Int,
        pressedAt: Long,
    ) {
        val event = KeyEvent(
            pressedAt,
            SystemClock.uptimeMillis(),
            action,
            KeyEvent.KEYCODE_ENTER,
            0,
            0,
            KeyCharacterMap.VIRTUAL_KEYBOARD,
            0,
            0,
            InputDevice.SOURCE_KEYBOARD,
        )
        check(InstrumentationRegistry.getInstrumentation().uiAutomation.injectInputEvent(event, true))
    }

    private fun assertNothingElseHappened(
        fieldTag: String,
        text: String,
    ) {
        app.onNodeWithText(appString(R.string.habit_form_discard_title)).assertDoesNotExist()
        app.onNodeWithTag(fieldTag).assertIsNotFocused()
        app.onNodeWithText(text).assertExists()
    }

    private companion object {
        const val TIMEOUT_MILLIS = 5_000L
        const val HOLD_MILLIS = 80L
    }
}
