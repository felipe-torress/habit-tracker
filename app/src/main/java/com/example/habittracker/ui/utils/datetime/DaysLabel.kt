package com.example.habittracker.ui.utils.datetime

import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

// Which text shows the days of a habit. The choice depends only on the set of days, not on their order.
enum class DaysLabel { EVERY_DAY, WEEKDAYS, WEEKENDS, LIST }

private val ALL_DAYS = DayOfWeek.entries.toSet()
private val WEEKDAYS = setOf(
    DayOfWeek.MONDAY,
    DayOfWeek.TUESDAY,
    DayOfWeek.WEDNESDAY,
    DayOfWeek.THURSDAY,
    DayOfWeek.FRIDAY,
)
private val WEEKENDS = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)

fun List<DayOfWeek>.daysLabel(): DaysLabel =
    when (toSet()) {
        ALL_DAYS -> DaysLabel.EVERY_DAY
        WEEKDAYS -> DaysLabel.WEEKDAYS
        WEEKENDS -> DaysLabel.WEEKENDS
        else -> DaysLabel.LIST
    }

// The full name for TalkBack, with a capital first letter: "Monday", "Segunda-feira"
fun DayOfWeek.toFullName(locale: Locale): String = getDisplayName(TextStyle.FULL, locale).capitalize()
