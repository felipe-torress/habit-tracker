package com.example.habittracker.ui.composables.input

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habittracker.R
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography
import com.example.habittracker.ui.utils.compose.rememberInteractionsSource
import com.example.habittracker.ui.utils.previews.DefaultBackgroundPreview
import com.example.habittracker.ui.utils.testTags.TestTagState

/**
 * A text field of a form, with its label inside. The counter shows while typing, or with an [errorMessage].
 *
 * @param maxCharacters Typing stops there. A longer text already in [value] is kept, and can only get shorter.
 * @param errorMessage What is wrong, below the field.
 * @param onDone Called by the key of the keyboard.
 */
@Composable
fun HabitTrackerTextField(
    value: String,
    onValueChange: (String) -> Unit,
    testTagState: TestTagState,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    label: String? = null,
    @DrawableRes labelIconResId: Int? = null,
    maxCharacters: Int? = null,
    errorMessage: String? = null,
    onDone: (() -> Unit)? = null,
) {
    val testTag = "${testTagState.origin}${testTagState.type}TextField"
    val innerTestTagState = TestTagState(testTag)
    val interactionSource = rememberInteractionsSource()
    val isFocused by interactionSource.collectIsFocusedAsState()
    val focusManager = LocalFocusManager.current
    val done = { onDone?.invoke() ?: focusManager.clearFocus() }
    val hasError = errorMessage != null
    val shape = RoundedCornerShape(16.dp)
    val borderColor = when {
        hasError -> HabitTrackerTokens.error
        isFocused -> HabitTrackerTokens.onSurface
        else -> Color.Transparent
    }
    val labelColor = if (hasError) HabitTrackerTokens.error else HabitTrackerTokens.onSurfaceVariant
    val valueStyle = HabitTrackerTypography.bodyLarge.copy(
        fontWeight = FontWeight.SemiBold,
        lineHeight = 22.sp,
        color = HabitTrackerTokens.onSurface,
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.testTag("${testTag}Container"),
    ) {
        BasicTextField(
            value = value,
            onValueChange = { typed ->
                // A text of a form is one line, even when it wraps: a line break is the key of the keyboard
                val oneLine = typed.replace("\n", "")
                onValueChange(maxCharacters?.let { limitText(value, oneLine, it) } ?: oneLine)
                if (typed.contains('\n')) done()
            },
            textStyle = valueStyle,
            cursorBrush = SolidColor(HabitTrackerTokens.onSurface),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { done() }),
            interactionSource = interactionSource,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            decorationBox = { innerTextField ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 68.dp)
                        .clip(shape)
                        .background(HabitTrackerTokens.surfaceContainer)
                        .border(2.dp, borderColor, shape)
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Label(
                            label = label,
                            iconResId = labelIconResId,
                            color = labelColor,
                            testTagState = innerTestTagState,
                            modifier = Modifier.weight(1f),
                        )
                        if (maxCharacters != null && (isFocused || hasError)) {
                            Counter(count = value.characterCount(), max = maxCharacters, color = labelColor)
                        }
                    }
                    Box {
                        if (value.isEmpty() && placeholder != null) {
                            Placeholder(placeholder = placeholder, testTagState = innerTestTagState)
                        }
                        innerTextField()
                    }
                }
            },
        )

        errorMessage?.let {
            Text(
                text = it,
                style = HabitTrackerTypography.caption.copy(lineHeight = 17.sp),
                color = HabitTrackerTokens.error,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}

@Composable
private fun Counter(
    count: Int,
    max: Int,
    color: Color,
) {
    val description = stringResource(R.string.a11y_counter, count, max)
    Text(
        text = stringResource(R.string.progress_indicator_text, "$count", "$max"),
        style = HabitTrackerTypography.caption.copy(fontWeight = FontWeight.SemiBold, lineHeight = 17.sp),
        color = color,
        modifier = Modifier.semantics { contentDescription = description },
    )
}

@Composable
private fun Placeholder(
    placeholder: String,
    testTagState: TestTagState,
    modifier: Modifier = Modifier,
) {
    Text(
        text = placeholder,
        style = HabitTrackerTypography.bodyLarge.copy(lineHeight = 22.sp),
        color = HabitTrackerTokens.onSurfaceVariant,
        modifier = modifier.testTag("${testTagState.origin}Placeholder"),
    )
}

@Composable
private fun Label(
    label: String?,
    @DrawableRes iconResId: Int?,
    color: Color,
    testTagState: TestTagState,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        iconResId?.let {
            Icon(
                painter = painterResource(iconResId),
                contentDescription = null,
                tint = color,
                modifier = Modifier
                    .size(16.dp)
                    .testTag("${testTagState.origin}LabelIcon"),
            )
        }

        label?.let {
            Text(
                text = label,
                style = HabitTrackerTypography.caption.copy(fontWeight = FontWeight.SemiBold, lineHeight = 17.sp),
                color = color,
                modifier = Modifier.testTag("${testTagState.origin}LabelText"),
            )
        }
    }
}

//region MARK: --- Preview ---
private data class HabitTrackerTextFieldPreviewData(
    val value: String = "",
    val placeholder: String = "Qual o nome do seu hábito?",
    val label: String = "Hábito",
    val iconResId: Int = R.drawable.ic_habits_16dp,
)

private class HabitTrackerTextFieldPreviewProvider : PreviewParameterProvider<HabitTrackerTextFieldPreviewData> {
    override val values = sequenceOf(
        HabitTrackerTextFieldPreviewData(),
        HabitTrackerTextFieldPreviewData(value = "Hábito 1"),
    )
}

@DefaultBackgroundPreview
@Composable
private fun HabitTrackerTextFieldPreview(
    @PreviewParameter(HabitTrackerTextFieldPreviewProvider::class) previewData: HabitTrackerTextFieldPreviewData,
) {
    HabitTrackerTextField(
        value = previewData.value,
        placeholder = previewData.placeholder,
        label = previewData.label,
        labelIconResId = previewData.iconResId,
        onValueChange = {},
        testTagState = TestTagState("HabitTrackerTextFieldPreview"),
    )
}

@Preview
@Composable
private fun HabitTrackerTextFieldPartsPreview() {
    HabitTrackerTheme {
        val testTagState = TestTagState("HabitTrackerTextFieldPartsPreview")
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .background(HabitTrackerTokens.surface)
                .padding(16.dp),
        ) {
            Label(
                label = stringResource(R.string.habit_form_name_label),
                iconResId = R.drawable.ic_habits_16dp,
                color = HabitTrackerTokens.onSurfaceVariant,
                testTagState = testTagState,
            )
            Placeholder(
                placeholder = stringResource(R.string.habit_form_name_placeholder),
                testTagState = testTagState,
            )
            Counter(count = 12, max = 40, color = HabitTrackerTokens.onSurfaceVariant)
            Counter(count = 40, max = 40, color = HabitTrackerTokens.error)
        }
    }
}
//endregion
