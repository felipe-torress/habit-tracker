package com.example.habittracker.ui.composables.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habittracker.R
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography

// TODO: Add TestTagState
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenericDialog(
    isVisible: Boolean,
    resources: DialogResources,
    callbacks: DialogCallbacks,
    modifier: Modifier = Modifier,
    additionalContent: @Composable () -> Unit = {},
) {
    if (isVisible) {
        BasicAlertDialog(
            onDismissRequest = callbacks.onDismiss,
            modifier = modifier
                .clip(RoundedCornerShape(28.dp))
                .background(HabitTrackerTokens.surfaceContainerLow),
        ) {
            DialogWindowStyle()
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 12.dp),
            ) {
                Title(title = resources.title)
                Description(description = resources.description)
                additionalContent()
                Buttons(
                    positiveTitle = resources.positiveTitle,
                    negativeTitle = resources.negativeTitle,
                    isDestructive = resources.isDestructive,
                    onPositiveAction = callbacks.onPositiveAction,
                    onNegativeAction = callbacks.onNegativeAction,
                )
            }
        }
    }
}

@Composable
private fun Title(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        style = HabitTrackerTypography.subtitle1.copy(fontSize = 22.sp),
        color = HabitTrackerTokens.onSurface,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun Description(
    description: String?,
    modifier: Modifier = Modifier,
) {
    description?.let {
        Text(
            text = description,
            style = HabitTrackerTypography.bodySmall.copy(lineHeight = 20.sp),
            color = HabitTrackerTokens.onSurfaceVariant,
            modifier = modifier.fillMaxWidth(),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Buttons(
    positiveTitle: String,
    negativeTitle: String?,
    isDestructive: Boolean,
    onPositiveAction: () -> Unit,
    onNegativeAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        modifier = modifier.fillMaxWidth(),
    ) {
        negativeTitle?.let { title ->
            DialogButton(title = title, color = HabitTrackerTokens.onSurface, onClick = onNegativeAction)
        }

        DialogButton(
            title = positiveTitle,
            color = if (isDestructive) HabitTrackerTokens.error else HabitTrackerTokens.onSurface,
            onClick = onPositiveAction,
        )
    }
}

@Composable
private fun DialogButton(
    title: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = color),
    ) {
        Text(
            text = title,
            style = HabitTrackerTypography.bodySmall.copy(fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center,
        )
    }
}

//region --- Preview ---
private data class GenericDialogPreviewData(
    val title: String = "Ops, algo deu errado",
    val description: String = "Sentimos muito, tivemos um problema :(",
    val positiveTitle: String = "OK",
    val negativeTitle: String? = null,
)

private class GenericDialogPreviewParameterProvider : PreviewParameterProvider<GenericDialogPreviewData> {
    override val values = sequenceOf(
        // No Negative Action
        GenericDialogPreviewData(),
        // With Negative Action
        GenericDialogPreviewData(
            positiveTitle = "Tentar de novo",
            negativeTitle = "Cancelar",
        ),
    )
}

@Preview
@Composable
private fun GenericDialogPreview(
    @PreviewParameter(GenericDialogPreviewParameterProvider::class) previewData: GenericDialogPreviewData,
) {
    GenericDialog(
        isVisible = true,
        resources = DialogResources.BasicDialog(
            title = previewData.title,
            description = previewData.description,
            positiveTitle = previewData.positiveTitle,
            negativeTitle = previewData.negativeTitle,
        ),
        callbacks = DialogCallbacks.BasicDialog(
            onNegativeAction = {},
            onPositiveAction = {},
            onDismiss = {},
        ),
    )
}

@Preview
@Composable
private fun GenericDialogPartsPreview() {
    HabitTrackerTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .background(HabitTrackerTokens.surfaceContainerLow)
                .padding(24.dp),
        ) {
            Title(title = stringResource(R.string.dialog_delete_generic_title))
            Description(description = stringResource(R.string.dialog_delete_generic_description))
            Buttons(
                positiveTitle = stringResource(R.string.dialog_text_delete),
                negativeTitle = stringResource(R.string.dialog_text_cancel),
                isDestructive = true,
                onPositiveAction = {},
                onNegativeAction = {},
            )
            DialogButton(
                title = stringResource(R.string.dialog_text_ok),
                color = HabitTrackerTokens.onSurface,
                onClick = {},
            )
        }
    }
}
//endregion
