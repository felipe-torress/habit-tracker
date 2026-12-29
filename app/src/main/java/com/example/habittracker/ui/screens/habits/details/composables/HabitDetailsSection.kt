package com.example.habittracker.ui.screens.habits.details.composables

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habittracker.R
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography

/** The title of a section, in the color of the text, then its [content]. The title starts 24 dp from the side. */
@Composable
fun DetailsSection(
    @StringRes titleResId: Int,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column {
        Text(
            text = stringResource(titleResId),
            style = HabitTrackerTypography.subtitle1.copy(fontSize = 20.sp),
            color = HabitTrackerTokens.onSurface,
            textAlign = TextAlign.Start,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, top = 24.dp, end = 24.dp),
        )

        content()
    }
}

//region --- Preview ---
@Preview
@Composable
private fun DetailsSectionPreview() {
    HabitTrackerTheme {
        Column(modifier = Modifier.fillMaxWidth().background(HabitTrackerTokens.surface)) {
            DetailsSection(titleResId = R.string.habit_easier_title) {
                Text(
                    text = stringResource(R.string.habit_details_tasks_empty),
                    style = HabitTrackerTypography.bodySmall,
                    color = HabitTrackerTokens.onSurfaceVariant,
                    modifier = Modifier.padding(start = 24.dp, top = 8.dp, end = 24.dp),
                )
            }
        }
    }
}
//endregion
