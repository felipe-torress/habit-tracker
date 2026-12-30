package com.example.habittracker.ui.composables.messages

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.habittracker.R
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography
import com.example.habittracker.ui.utils.testTags.TestTagState

/** The solid red message of a failed save, above the main button. TalkBack reads it when it appears. */
@Composable
fun SaveFailedMessage(
    isVisible: Boolean,
    onTryAgainClick: () -> Unit,
    testTagState: TestTagState,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(200)),
        modifier = modifier,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .testTag("${testTagState.origin}SaveFailedMessage")
                .semantics { liveRegion = LiveRegionMode.Polite }
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(HabitTrackerTokens.fixedError)
                .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
        ) {
            // White on the fixed red, the same in both themes
            Icon(
                painter = painterResource(R.drawable.ic_error_20dp),
                contentDescription = null,
                tint = HabitTrackerTokens.onPrimary,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = stringResource(R.string.habit_form_save_failed),
                style = HabitTrackerTypography.bodySmall,
                color = HabitTrackerTokens.onPrimary,
                modifier = Modifier.weight(1f),
            )
            OutlinedButton(
                onClick = onTryAgainClick,
                border = BorderStroke(1.dp, HabitTrackerTokens.onPrimary),
                contentPadding = PaddingValues(horizontal = 12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = HabitTrackerTokens.onPrimary),
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .testTag("${testTagState.origin}TryAgainButton"),
            ) {
                Text(
                    text = stringResource(R.string.dialog_text_try_again),
                    style = HabitTrackerTypography.bodySmall.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

//region --- Preview ---
@Preview
@Composable
private fun SaveFailedMessagePreview() {
    HabitTrackerTheme {
        SaveFailedMessage(isVisible = true, onTryAgainClick = {}, testTagState = TestTagState("Preview"))
    }
}
//endregion
