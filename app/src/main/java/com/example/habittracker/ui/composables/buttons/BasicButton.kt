package com.example.habittracker.ui.composables.buttons

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habittracker.R
import com.example.habittracker.ui.theme.HabitTrackerTypography
import com.example.habittracker.ui.theme.lightHabitTrackerPalette
import com.example.habittracker.ui.utils.previews.MockConstants
import com.example.habittracker.ui.utils.testTags.TestTagState

@Composable
fun BasicButton(
    onClick: () -> Unit,
    text: String,
    colors: ButtonColors,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTagState: TestTagState,
    @DrawableRes iconResId: Int? = null,
) {
    Button(
        shape = RoundedCornerShape(28.dp),
        colors = colors,
        onClick = onClick,
        enabled = enabled,
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            hoveredElevation = 0.dp,
            focusedElevation = 0.dp,
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag("${testTagState.origin}${testTagState.action}Button"),
    ) {
        iconResId?.let { icon ->
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(20.dp),
            )
        }

        Text(
            text = text,
            style = HabitTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold, lineHeight = 24.sp),
            textAlign = TextAlign.Center,
        )
    }
}

//region --- Preview ---
private data class BasicButtonPreviewData(
    val text: String = MockConstants.add_habit_button_title,
    val iconResId: Int? = null,
    // Default values of a data class cannot read the theme, so the light palette is used here
    val colors: ButtonColors = ButtonColors(
        containerColor = lightHabitTrackerPalette.action,
        contentColor = lightHabitTrackerPalette.onAction,
        disabledContainerColor = lightHabitTrackerPalette.action,
        disabledContentColor = lightHabitTrackerPalette.onAction,
    ),
    val enabled: Boolean = true,
)

private class BasicButtonPreviewParameterProvider : PreviewParameterProvider<BasicButtonPreviewData> {
    override val values = sequenceOf(
        // Button with no icon - enabled
        BasicButtonPreviewData(),
        // Button with icon - enabled
        BasicButtonPreviewData(iconResId = R.drawable.ic_habits_24dp),
    )
}

@Preview
@Composable
private fun BasicButtonPreview(
    @PreviewParameter(BasicButtonPreviewParameterProvider::class) previewData: BasicButtonPreviewData,
) {
    BasicButton(
        onClick = {},
        text = previewData.text,
        colors = previewData.colors,
        iconResId = previewData.iconResId,
        enabled = previewData.enabled,
        testTagState = TestTagState(""),
    )
}
//endregion
