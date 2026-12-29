package com.example.habittracker.ui.utils.datetime

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SATURDAY
import java.time.DayOfWeek.SUNDAY
import java.time.DayOfWeek.THURSDAY
import java.time.DayOfWeek.TUESDAY
import java.time.DayOfWeek.WEDNESDAY
import java.util.Locale

// C-30: the text of the days is chosen from the set of days, whatever their order
class DaysLabelTest {
    @Test
    fun allSevenDaysAreEveryDay() {
        assertEquals(DaysLabel.EVERY_DAY, listOf(SUNDAY, WEDNESDAY, MONDAY, FRIDAY, TUESDAY, SATURDAY, THURSDAY).daysLabel())
    }

    @Test
    fun exactlyMondayToFridayIsWeekdays() {
        assertEquals(DaysLabel.WEEKDAYS, listOf(FRIDAY, MONDAY, WEDNESDAY, TUESDAY, THURSDAY).daysLabel())
    }

    @Test
    fun exactlySaturdayAndSundayAreWeekends() {
        assertEquals(DaysLabel.WEEKENDS, listOf(SUNDAY, SATURDAY).daysLabel())
    }

    @Test
    fun sixDaysAreTheList() {
        assertEquals(DaysLabel.LIST, listOf(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY).daysLabel())
    }

    @Test
    fun onlyOneWeekendDayIsTheList() {
        assertEquals(DaysLabel.LIST, listOf(SATURDAY).daysLabel())
        assertEquals(DaysLabel.LIST, listOf(SUNDAY).daysLabel())
    }

    @Test
    fun theListStartsOnMondayWhateverTheOrder() {
        assertEquals("Mon, Wed, Sun", listOf(SUNDAY, MONDAY, WEDNESDAY).toDaysOfWeekText(Locale.ENGLISH))
    }
}
