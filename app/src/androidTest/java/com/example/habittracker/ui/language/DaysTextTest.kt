package com.example.habittracker.ui.language

import com.example.habittracker.ui.utils.datetime.localeOf
import com.example.habittracker.ui.utils.datetime.toDayOfWeekInitial
import com.example.habittracker.ui.utils.datetime.toDaysOfWeekText
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek

// C-30: the days of the week follow the language of the app, never the phone, and start on Monday
class DaysTextTest {
    private val allDays = DayOfWeek.entries

    @Test
    fun englishDaysAreWrittenInEnglish() {
        val locale = localeOf("en")
        assertEquals("Mon, Tue, Wed, Thu, Fri, Sat, Sun", allDays.toDaysOfWeekText(locale))
        assertEquals("M", DayOfWeek.MONDAY.toDayOfWeekInitial(locale))
        assertEquals("S", DayOfWeek.SATURDAY.toDayOfWeekInitial(locale))
    }

    @Test
    fun portugueseDaysAreWrittenInPortuguese() {
        val locale = localeOf("pt")
        assertEquals("Seg, Ter, Qua, Qui, Sex, Sáb, Dom", allDays.toDaysOfWeekText(locale))
        assertEquals("S T Q Q S S D", allDays.joinToString(" ") { it.toDayOfWeekInitial(locale) })
    }

    @Test
    fun otherLanguagesGetEnglish() {
        assertEquals(localeOf("en"), localeOf("es"))
    }
}
