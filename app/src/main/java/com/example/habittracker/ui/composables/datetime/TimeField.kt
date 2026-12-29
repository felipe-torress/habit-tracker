package com.example.habittracker.ui.composables.datetime

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habittracker.R
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography
import com.example.habittracker.ui.utils.datetime.toLocalizedTime
import com.example.habittracker.ui.utils.testTags.TestTagState
import java.time.LocalTime

/** The time of a habit or of a task. A tap opens the time picker. */
@Composable
fun TimeField(
    time: LocalTime?,
    onClick: () -> Unit,
    testTagState: TestTagState,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .testTag("${testTagState.origin}TimeField")
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(HabitTrackerTokens.surfaceContainer)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_clock_24dp),
            contentDescription = null,
            tint = HabitTrackerTokens.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
        if (time == null) {
            Text(
                text = stringResource(R.string.habit_form_time_placeholder),
                style = HabitTrackerTypography.bodyLarge.copy(lineHeight = 22.sp),
                color = HabitTrackerTokens.onSurfaceVariant,
            )
        } else {
            Text(
                text = time.toLocalizedTime(),
                style = HabitTrackerTypography.subtitle1.copy(fontSize = 20.sp, lineHeight = 28.sp),
                color = HabitTrackerTokens.onSurface,
            )
        }
    }
}

//region --- Preview ---
@Preview
@Composable
private fun TimeFieldPreview() {
    HabitTrackerTheme {
        TimeField(time = LocalTime.of(7, 0), onClick = {}, testTagState = TestTagState("Preview"))
    }
}
//endregion
