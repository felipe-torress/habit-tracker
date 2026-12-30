package com.example.habittracker.ui.utils.datetime

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import com.example.habittracker.R
import java.time.DayOfWeek

// The text for the days of a habit. The choice is in `daysLabel()`, the texts are read here.
@Composable
@ReadOnlyComposable
fun List<DayOfWeek>.daysLabelText(): String =
    when (daysLabel()) {
        DaysLabel.EVERY_DAY -> stringResource(R.string.days_every_day)
        DaysLabel.WEEKDAYS -> stringResource(R.string.days_weekdays)
        DaysLabel.WEEKENDS -> stringResource(R.string.days_weekends)
        DaysLabel.LIST -> toDaysOfWeekText(appLocale())
    }
