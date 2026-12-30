package com.example.habittracker.ui.utils.datetime

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import com.example.habittracker.R
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private const val DEFAULT_TIME_FORMAT = "HH:mm"

// The language of the app, from `app_language` (`en` or `pt`). A phone in any other language gets English.
fun localeOf(language: String): Locale = if (language == "pt") Locale("pt", "BR") else Locale.ENGLISH

@Composable
@ReadOnlyComposable
fun appLocale(): Locale = localeOf(stringResource(R.string.app_language))

fun LocalTime.toLocalizedTime(): String = this.format(DateTimeFormatter.ofPattern(DEFAULT_TIME_FORMAT))

fun List<DayOfWeek>.toDaysOfWeekText(locale: Locale): String {
    val sortedDays = this.sortedBy { it.ordinal }
    val displayNames = sortedDays.map { it.getDisplayName(TextStyle.SHORT, locale) }
    return displayNames.joinToString { it.removeSuffix(".").capitalize() }
}

fun DayOfWeek.toDayOfWeekInitial(locale: Locale): String = this.getDisplayName(TextStyle.NARROW_STANDALONE, locale)

fun String.capitalize() = replaceFirstChar { it.uppercase() }

fun getLocalTime(
    hour: Int,
    minute: Int,
): LocalTime = LocalTime.of(hour, minute)
