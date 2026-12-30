package com.example.habittracker.ui.composables.colorpicker

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.example.habittracker.R
import com.example.habittracker.ui.screens.habits.model.ColorUI
import com.example.habittracker.ui.screens.habits.model.tokens
import com.example.habittracker.ui.utils.testTags.TestTagState

@Composable
fun ColorPickerItem(
    color: ColorUI,
    onColorClick: (ColorUI) -> Unit,
    isSelected: Boolean,
    testTagState: TestTagState,
    modifier: Modifier = Modifier,
) {
    val name = stringResource(
        when (color) {
            ColorUI.BLUE -> R.string.a11y_color_blue
            ColorUI.GREEN -> R.string.a11y_color_green
            ColorUI.PURPLE -> R.string.a11y_color_purple
        },
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) color.tokens.onContainer else Color.Transparent,
        animationSpec = tween(150),
        label = "ColorBorder",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .testTag("${testTagState.origin}ColorPickerItem${testTagState.index}")
            .size(48.dp)
            .clip(CircleShape)
            .background(color.tokens.accent)
            .border(3.dp, borderColor, CircleShape)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onColorClick(color) })
            .semantics { contentDescription = name },
    ) {
        AnimatedVisibility(visible = isSelected, enter = fadeIn(tween(150)), exit = fadeOut(tween(150))) {
            Icon(
                painter = painterResource(R.drawable.ic_check_24dp),
                contentDescription = null,
                tint = color.tokens.onAccent,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

//region MARK: --- Preview ---
data class ColorPickerItemPreviewData(
    val color: ColorUI = ColorUI.GREEN,
    val isSelected: Boolean = false,
)

private class ColorPickerItemPreviewProvider : PreviewParameterProvider<ColorPickerItemPreviewData> {
    override val values = sequenceOf(
        // Green - Not Selected
        ColorPickerItemPreviewData(),
        // Green - Selected
        ColorPickerItemPreviewData(isSelected = true),
        // Blue - Not Selected
        ColorPickerItemPreviewData(color = ColorUI.BLUE),
        // Blue - Selected
        ColorPickerItemPreviewData(color = ColorUI.BLUE, isSelected = true),
        // Purple - Not Selected
        ColorPickerItemPreviewData(color = ColorUI.PURPLE),
        // Purple - Selected
        ColorPickerItemPreviewData(color = ColorUI.PURPLE, isSelected = true),
    )
}

@Preview
@Composable
fun ColorPickerItemPreview(
    @PreviewParameter(ColorPickerItemPreviewProvider::class) previewData: ColorPickerItemPreviewData,
) {
    ColorPickerItem(
        color = previewData.color,
        isSelected = previewData.isSelected,
        onColorClick = {},
        testTagState = TestTagState("ColorPickerItem"),
    )
}
//endregion
