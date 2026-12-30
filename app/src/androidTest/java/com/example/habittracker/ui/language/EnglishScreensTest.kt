package com.example.habittracker.ui.language

import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import com.example.habittracker.MainActivity
import com.example.habittracker.R
import com.example.habittracker.ui.screens.habits.form.clickWhenShown
import com.example.habittracker.ui.screens.habits.form.openNewHabit
import com.example.habittracker.ui.screens.habits.form.shell
import com.example.habittracker.ui.screens.habits.form.typeAndClose
import com.example.habittracker.ui.screens.habits.form.typeIn
import com.example.habittracker.ui.screens.habits.form.waitFor
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

// C-30: with the app in English, every text and TalkBack description on each screen and dialog that this test walks
// through is one of the English texts of the app, or was typed by this test. A Portuguese text makes it fail.
// The app language is set to English for the test, and put back at the end, also when the test fails.
// The images of every screen and dialog come from .maestro/03-every-screen.yaml. This test covers the screens on
// the way of a new habit, its edit and its tasks, and the dialogs of discarding, deleting a task and deleting a habit.
class EnglishScreensTest {
    private val appLanguage = object : ExternalResource() {
        private var original = ""

        override fun before() {
            original = shell("cmd locale get-app-locales $PACKAGE --user current")
            shell("cmd locale set-app-locales $PACKAGE --user current --locales en-US")
        }

        // "und" or nothing means the app had no language of its own. Without --locales the command clears it: there is
        // no shell to take quotes away from an empty value
        override fun after() {
            val locales = Regex("\\[(.*)]").find(original)?.groupValues?.get(1)?.trim().orEmpty()
            val restored = if (locales.isEmpty() || locales == "und") "" else " --locales $locales"
            shell("cmd locale set-app-locales $PACKAGE --user current$restored")
        }
    }

    @get:Rule(order = 0)
    val language = appLanguage

    @get:Rule(order = 1)
    val app = createAndroidComposeRule<MainActivity>()

    private val english = englishContext()

    // The time picker is a component of Material, and brings its own texts and descriptions
    private val englishTexts =
        englishPatterns(english, R.string::class.java, androidx.compose.material3.R.string::class.java)
    private val englishWholeTexts = R.string::class.java.fields.map { english.getString(it.getInt(null)) }.toSet()

    @Test
    fun everyScreenAndDialogOnTheWayShowsOnlyEnglish() {
        app.waitFor(hasTestTag("HabitsListScreenAddHabitButton"))
        checkEnglish("the list")

        app.openNewHabit()
        checkEnglish("new habit, nothing typed")

        app.typeIn("NewHabitNameTextField", NAME)
        checkEnglish("new habit, typing the name")

        app.typeAndClose("NewHabitGoalTextField", GOAL)
        app.onNodeWithContentDescription(english.getString(R.string.a11y_color_green)).performClick()
        app.onNodeWithContentDescription(dayName(DayOfWeek.SATURDAY)).performScrollTo().performClick()
        app.onNodeWithContentDescription(dayName(DayOfWeek.SUNDAY)).performScrollTo().performClick()

        app.onNodeWithTag("NewHabitTimeField").performScrollTo().performClick()
        checkEnglish("new habit, the time picker")
        app.onNodeWithText(english.getString(R.string.dialog_text_ok)).performClick()
        app.waitForIdle()
        checkEnglish("new habit, filled in")

        app.clickWhenShown(english.getString(R.string.habit_form_continue))
        checkEnglish("make it easier, nothing selected")

        app.onAllNodesWithText(english.getString(R.string.habit_easier_write_own))[1].performScrollTo().performClick()
        checkEnglish("make it easier, writing your own")
        app.onNode(isFocused()).performTextInput(OWN)
        app.onNode(isFocused()).performImeAction()
        app.waitForIdle()

        val preparation = english.resources.getStringArray(R.array.suggestions_walking_night_before)[0]
        app.onNodeWithText(preparation).performScrollTo().performClick()
        checkEnglish("make it easier, with the plan")

        app.onNodeWithText(english.getString(R.string.task_entry_screen_toolbar_title_add)).performScrollTo().performClick()
        checkEnglish("add task, nothing filled in")
        app.onNodeWithTag("TaskEntryScreenTaskNameTextField").performTextInput(TASK)
        app.onNodeWithTag("TaskEntryScreenTimeField").performClick()
        checkEnglish("add task, the time picker")
        app.onNodeWithText(english.getString(R.string.dialog_text_ok)).performClick()
        app.waitForIdle()
        checkEnglish("add task, filled in")
        app.onNodeWithTag("TaskEntryScreenConfirmTaskEntryButton").performClick()

        // The task screen has to leave first: the form comes back with an animation
        app.clickWhenShown(english.getString(R.string.habit_easier_save))
        app.waitFor(hasText(NAME))
        checkEnglish("the list, with the new habit")

        app.onAllNodes(hasText(NAME) and hasClickAction()).onFirst().performClick()
        app.waitFor(hasTestTag("HabitDetailsScreenEditButton"))
        checkEnglish("habit details")

        app.onNodeWithTag("HabitDetailsScreenEditButton").performClick()
        checkEnglish("edit habit, first step")
        app.typeIn("NewHabitNameTextField", "X")
        app.onNodeWithContentDescription(english.getString(R.string.a11y_back)).performClick()
        checkEnglish("the discard warning of an edit")
        app.onNodeWithText(english.getString(R.string.habit_form_discard_confirm)).performClick()
        app.waitFor(hasTestTag("HabitDetailsScreenEditButton"))

        app.onAllNodes(hasText(TASK) and hasClickAction()).onFirst().performScrollTo().performClick()
        checkEnglish("edit task")
        app.onNodeWithText(english.getString(R.string.task_entry_screen_delete_task_button_title)).performClick()
        checkEnglish("the delete task warning")
        app.onNodeWithText(english.getString(R.string.dialog_text_cancel)).performClick()
        app.waitFor(hasTestTag("TaskEntryScreenConfirmTaskEntryButton"))
        app.onNodeWithContentDescription(english.getString(R.string.a11y_back)).performClick()

        app.onNodeWithText(english.getString(R.string.habit_details_screen_delete_button_title))
            .performScrollTo()
            .performClick()
        checkEnglish("the delete habit warning")
        // Deleted, not cancelled: the tests that run after this one start with no habits
        app.onNodeWithText(english.getString(R.string.dialog_text_delete)).performClick()
        app.waitFor(hasTestTag("HabitsListScreenAddHabitButton"))
        checkEnglish("the list, after deleting the habit")
    }

    // Every text and TalkBack description on the screen, with the dialogs that are open, must be English
    private fun checkEnglish(screen: String) {
        app.waitForIdle()
        val nodes = app.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes()
        val texts = nodes.flatMap { node ->
            node.config[SemanticsProperties.Text].map { it.text }
        }
        val descriptions = app.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.ContentDescription),
            useUnmergedTree = true,
        ).fetchSemanticsNodes().flatMap { node ->
            node.config[SemanticsProperties.ContentDescription]
        }

        assertTrue("$screen: no text was found, so the check would prove nothing", texts.isNotEmpty())
        // An empty text, such as the title of the top bar while the large one shows, says nothing in any language
        val notEnglish = (texts + descriptions).filter { it.isNotBlank() }.filterNot(::isEnglish).distinct()
        assertTrue("$screen shows texts that are not English: $notEnglish", notEnglish.isEmpty())
    }

    // Punctuation and digits alone, such as the ":" of the time picker, are in no language. Otherwise a text is English when it is, whole, a text of the app, such as a sentence with commas. Otherwise each of its
    // parts must be: a text of the app, a day name, a time, a number, or a typed one
    private fun isEnglish(text: String): Boolean {
        return text.none { it.isLetter() } ||
            text in englishWholeTexts || text.split(" · ", ", ").map { it.trim() }.all { part ->
                part in TYPED ||
                    part in ENGLISH_DAY_NAMES ||
                    TIME.matches(part) ||
                    NUMBER.matches(part) ||
                    englishTexts.any { it.matches(part) }
            }
    }

    private fun dayName(day: DayOfWeek): String = day.getDisplayName(TextStyle.FULL, Locale.ENGLISH)

    private companion object {
        const val PACKAGE = "com.example.habittracker"
        const val NAME = "Walk"
        const val GOAL = "20 min in the park"
        const val TASK = "Stretch"
        const val OWN = "Feed the cat"

        val TYPED = setOf(NAME, "${NAME}X", GOAL, TASK, OWN)
        val TIME = Regex("\\d{1,2}:\\d{2}( ?[AaPp][Mm])?")
        val NUMBER = Regex("\\d+")
        val ENGLISH_DAY_NAMES: Set<String> = DayOfWeek.entries.flatMap { day ->
            listOf(TextStyle.FULL, TextStyle.SHORT, TextStyle.NARROW).map { day.getDisplayName(it, Locale.ENGLISH) }
        }.toSet()

        fun englishContext(): Context {
            val base = InstrumentationRegistry.getInstrumentation().targetContext
            val configuration = Configuration(base.resources.configuration)
            configuration.setLocale(Locale.ENGLISH)
            return base.createConfigurationContext(configuration)
        }

        // Every English text of the app, as a pattern: "%d" and "%s" match any text
        fun englishPatterns(
            context: Context,
            vararg stringClasses: Class<*>,
        ): List<Regex> {
            val resources = context.resources
            val texts = mutableListOf<String>()
            stringClasses.flatMap { it.fields.toList() }.forEach { texts += resources.getString(it.getInt(null)) }
            R.plurals::class.java.fields.forEach { field ->
                texts += resources.getQuantityText(field.getInt(null), 1).toString()
                texts += resources.getQuantityText(field.getInt(null), 2).toString()
            }
            R.array::class.java.fields.forEach { texts += resources.getStringArray(it.getInt(null)) }
            return texts.map { text ->
                val parts = text.split(Regex("%(\\d+\\$)?[sd]"))
                Regex(parts.joinToString(".+") { Regex.escape(it) })
            }
        }
    }
}
