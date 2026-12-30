package com.example.habittracker.ui.composables.rows

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habittracker.R
import com.example.habittracker.ui.screens.habits.model.ColorUI
import com.example.habittracker.ui.screens.habits.model.tokens
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography
import com.example.habittracker.ui.utils.compose.thenIf
import com.example.habittracker.ui.utils.testTags.TestTagState

/** Rows that belong together, with rounded corners around them and a small gap between them. */
@Composable
fun StepRowGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
        content = content,
    )
}

/**
 * A row with an icon in the color of the habit: an answer, or a task with its time as the [label].
 *
 * @param onClick Opens what the row shows. The whole row is the touch area, and it shows the pencil.
 */
@Composable
fun StepRow(
    @DrawableRes iconResId: Int,
    label: String,
    text: String,
    color: ColorUI,
    testTagState: TestTagState,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val editDescription = stringResource(R.string.a11y_edit_item, text)

    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .testTag("${testTagState.origin}StepRow${testTagState.index}")
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(HabitTrackerTokens.surfaceContainerLow)
            .thenIf(onClick != null) { clickable(role = Role.Button) { onClick?.invoke() } }
            // TalkBack reads the row as one item
            .semantics(mergeDescendants = true) {}
            .heightIn(min = 77.dp)
            .padding(horizontal = 16.dp, vertical = 17.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(color.tokens.container),
        ) {
            Icon(
                painter = painterResource(iconResId),
                contentDescription = null,
                tint = color.tokens.onContainer,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = label,
                style = HabitTrackerTypography.caption.copy(fontWeight = FontWeight.Bold, lineHeight = 17.sp),
                color = color.tokens.onContainer,
            )
            Text(
                text = text,
                style = HabitTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold, lineHeight = 22.sp),
                color = HabitTrackerTokens.onSurface,
            )
        }
        if (onClick != null) {
            Icon(
                painter = painterResource(R.drawable.ic_pencil_20dp),
                contentDescription = editDescription,
                tint = HabitTrackerTokens.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

//region --- Preview ---
@Preview
@Composable
private fun StepRowPreview() {
    HabitTrackerTheme {
        StepRowGroup {
            val testTagState = TestTagState("Preview")
            StepRow(R.drawable.ic_moon_20dp, "Night before", "Book on the pillow", ColorUI.BLUE, testTagState)
            StepRow(R.drawable.ic_clock_20dp, "07:30", "Stretch", ColorUI.BLUE, testTagState, onClick = {})
        }
    }
}
//endregion
