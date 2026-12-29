package com.example.habittracker.ui.screens.habits.details.composables

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habittracker.ui.screens.habits.model.ColorUI
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography
import com.example.habittracker.ui.utils.datetime.daysLabelText
import com.example.habittracker.ui.utils.datetime.toLocalizedTime
import com.example.habittracker.ui.utils.previews.Mocks
import com.example.habittracker.ui.utils.testTags.TestTagState
import java.time.DayOfWeek
import java.time.LocalTime

// The header takes the top of the list. The first section title starts 24 dp below its end, over the gradient.
val HEADER_HEIGHT: Dp = 360.dp

// From frame 6a: the name is centered at 142 dp, the time at 228 dp and the days at 270 dp
private val NAME_TOP: Dp = 116.dp
private val SPACE_AFTER_NAME: Dp = 30.dp

private const val NAME_SIZE = 44f
private const val NAME_SIZE_IN_TWO_LINES = 32f
private const val TIME_SIZE = 52f
private const val TIME_MAX_SCALED = 57f
private const val DAYS_SIZE = 18f
private const val DAYS_MAX_SCALED = 24f

/**
 * The header of the details: the name, the time as the large number and the days below it, all in white
 * over the gradient of the [color]. The sizes stop growing at 200%, as the frames show.
 */
@Composable
fun Header(
    name: String,
    time: LocalTime,
    daysOfWeek: List<DayOfWeek>,
    color: ColorUI,
    testTagState: TestTagState,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    // A name that does not fit in one line goes to 32 in two lines, and stays there
    var isTwoLines by remember(name) { mutableStateOf(false) }
    val nameSize = if (isTwoLines) {
        density.capped(NAME_SIZE_IN_TWO_LINES, NAME_SIZE_IN_TWO_LINES)
    } else {
        density.capped(NAME_SIZE, NAME_SIZE)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .height(HEADER_HEIGHT)
            .headerGradient(color, HabitTrackerTokens.surface)
            .padding(start = 16.dp, top = NAME_TOP, end = 16.dp),
    ) {
        Text(
            text = name,
            style = HabitTrackerTypography.headline4.copy(fontSize = nameSize),
            color = Color.White,
            textAlign = TextAlign.Center,
            onTextLayout = { result ->
                if (result.lineCount > 1) isTwoLines = true
            },
            modifier = Modifier.testTag("${testTagState.origin}HabitName"),
        )

        Spacer(modifier = Modifier.height(SPACE_AFTER_NAME))

        Text(
            text = time.toLocalizedTime(),
            style = HabitTrackerTypography.headline4.copy(fontSize = density.capped(TIME_SIZE, TIME_MAX_SCALED)),
            color = Color.White,
            modifier = Modifier.testTag("${testTagState.origin}HabitTime"),
        )

        Text(
            text = daysOfWeek.daysLabelText(),
            style = HabitTrackerTypography.subtitle1.copy(fontSize = density.capped(DAYS_SIZE, DAYS_MAX_SCALED)),
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("${testTagState.origin}HabitDays"),
        )
    }
}

// The size is in sp, and the system makes it larger with the font of the phone, not by the same amount for every
// size. So the density is asked how large the size gets, and the largest one is `maxScaled` on the screen.
private fun Density.capped(
    size: Float,
    maxScaled: Float,
): TextUnit = if (size.sp.toPx() > maxScaled.dp.toPx()) maxScaled.dp.toSp() else size.sp

//region --- Preview ---
@Preview
@Composable
private fun HeaderPreview() {
    HabitTrackerTheme {
        val habit = Mocks.habitUIData_purple
        Header(
            name = habit.name,
            time = habit.time,
            daysOfWeek = habit.daysOfWeek,
            color = habit.color,
            testTagState = TestTagState("HeaderPreview"),
        )
    }
}
//endregion
