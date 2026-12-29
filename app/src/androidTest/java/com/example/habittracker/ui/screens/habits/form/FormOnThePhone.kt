package com.example.habittracker.ui.screens.habits.form

import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.habittracker.MainActivity
import com.example.habittracker.R

// What the tests that run the whole app share: the way into the form, and the settings of the phone

typealias AppTestRule = AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>

fun shell(command: String): String {
    val output = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command)
    return ParcelFileDescriptor.AutoCloseInputStream(output).bufferedReader().use { it.readText() }.trim()
}

fun appString(id: Int): String = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

fun AppTestRule.waitFor(matcher: SemanticsMatcher) {
    waitUntil(TIMEOUT_MILLIS) { onAllNodes(matcher).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty() }
}

fun AppTestRule.openNewHabit() {
    val addButton = "HabitsListScreenAddHabitButton"
    waitFor(hasTestTag(addButton))
    onNodeWithTag(addButton).performClick()
    waitFor(hasTestTag("NewHabitNameTextField"))
}

fun AppTestRule.typeIn(
    testTag: String,
    text: String,
) {
    onNodeWithTag(testTag).performTextInput(text)
}

/** Types and then taps the key of the keyboard, which closes it. The buttons of the form show again. */
fun AppTestRule.typeAndClose(
    testTag: String,
    text: String,
) {
    typeIn(testTag, text)
    onNodeWithTag(testTag).performImeAction()
}

/** The buttons are hidden while the keyboard is open, so this also waits for it to close. */
fun AppTestRule.clickWhenShown(text: String) {
    waitFor(hasText(text))
    onNodeWithText(text).performClick()
}

/** Opens the time picker of the field, and accepts the time it opens at. */
fun AppTestRule.chooseTime(fieldTag: String) {
    onNodeWithTag(fieldTag).performScrollTo().performClick()
    onNodeWithText(appString(R.string.dialog_text_ok)).performClick()
    waitForIdle()
}

private const val TIMEOUT_MILLIS = 10_000L
