package com.example.habittracker.ui.language

import com.example.habittracker.ui.utils.datetime.localeOf
import com.example.habittracker.ui.utils.datetime.toDayOfWeekInitial
import com.example.habittracker.ui.utils.datetime.toDaysOfWeekText
import com.example.habittracker.ui.utils.datetime.toFullName
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek

// C-30: the days of the week follow the language of the app, never the phone, and start on Monday
class DaysTextTest {
    private val allDays = DayOfWeek.entries

    @Test
    fun englishInitialsOfAllSevenDays() {
        val locale = localeOf("en")
        assertEquals("M T W T F S S", allDays.joinToString(" ") { it.toDayOfWeekInitial(locale) })
    }

    @Test
    fun portugueseInitialsOfAllSevenDays() {
        val locale = localeOf("pt")
        assertEquals("S T Q Q S S D", allDays.joinToString(" ") { it.toDayOfWeekInitial(locale) })
    }

    @Test
    fun englishFullNamesForTalkBack() {
        val locale = localeOf("en")
        assertEquals(
            listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"),
            allDays.map { it.toFullName(locale) },
        )
    }

    @Test
    fun portugueseFullNamesForTalkBack() {
        val locale = localeOf("pt")
        assertEquals(
            listOf("Segunda-feira", "Terça-feira", "Quarta-feira", "Quinta-feira", "Sexta-feira", "Sábado", "Domingo"),
            allDays.map { it.toFullName(locale) },
        )
    }

    @Test
    fun englishListStartsOnMonday() {
        assertEquals("Mon, Tue, Wed, Thu, Fri, Sat, Sun", allDays.toDaysOfWeekText(localeOf("en")))
    }

    @Test
    fun portugueseListStartsOnMonday() {
        assertEquals("Seg, Ter, Qua, Qui, Sex, Sáb, Dom", allDays.toDaysOfWeekText(localeOf("pt")))
    }

    @Test
    fun otherLanguagesGetEnglish() {
        assertEquals(localeOf("en"), localeOf("es"))
    }
}
