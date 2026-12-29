package com.example.habittracker.ui.composables.topbar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarDefaults.pinnedScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.habittracker.R
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    title: String,
    hasNavigationIcon: Boolean = false,
    hasActionButton: Boolean = false,
    navigationIcon: @Composable (onClick: () -> Unit, color: Color) -> Unit = { onClick, color ->
        CollapseIcon(
            onClick = onClick,
            color = color,
        )
    },
    actionButton: @Composable RowScope.(onClick: () -> Unit) -> Unit = { onClick -> AddButton(onClick) },
    onNavigationIconClick: () -> Unit = {},
    onActionButtonClick: () -> Unit = {},
    navigationIconColor: Color = HabitTrackerTokens.onSurface,
    titleStyle: TextStyle = HabitTrackerTypography.headline4,
    expandedHeight: Dp = TopAppBarDefaults.TopAppBarExpandedHeight,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        title = { Title(title, titleStyle) },
        navigationIcon = { if (hasNavigationIcon) navigationIcon(onNavigationIconClick, navigationIconColor) },
        actions = { if (hasActionButton) actionButton(onActionButtonClick) },
        expandedHeight = expandedHeight,
        scrollBehavior = pinnedScrollBehavior(),
        colors =
            TopAppBarColors(
                containerColor = HabitTrackerTokens.surface,
                scrolledContainerColor = HabitTrackerTokens.surface,
                navigationIconContentColor = HabitTrackerTokens.primary,
                titleContentColor = HabitTrackerTokens.onSurface,
                actionIconContentColor = HabitTrackerTokens.primary,
            ),
        modifier = modifier.background(HabitTrackerTokens.surface),
    )
}

/**
 * The bar of the details. Over the gradient of the header it is transparent, with white icons and
 * title. Once the header has scrolled away, it is the surface of the theme.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradientTopBar(
    title: String,
    isOverGradient: Boolean,
    hasNavigationIcon: Boolean = false,
    hasActionButton: Boolean = false,
    navigationIcon: @Composable (onClick: () -> Unit, color: Color) -> Unit = { onClick, color ->
        CollapseIcon(
            onClick = onClick,
            color = color,
        )
    },
    actionButton: @Composable RowScope.(onClick: () -> Unit) -> Unit = { onClick -> AddButton(onClick) },
    onNavigationIconClick: () -> Unit = {},
    onActionButtonClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val contentColor = if (isOverGradient) Color.White else HabitTrackerTokens.onSurface
    val containerColor = if (isOverGradient) Color.Transparent else HabitTrackerTokens.surface

    TopAppBar(
        title = { Title(title, HabitTrackerTypography.headline4, contentColor) },
        navigationIcon = { if (hasNavigationIcon) navigationIcon(onNavigationIconClick, contentColor) },
        actions = { if (hasActionButton) actionButton(onActionButtonClick) },
        scrollBehavior = pinnedScrollBehavior(),
        colors =
            TopAppBarColors(
                containerColor = containerColor,
                scrolledContainerColor = containerColor,
                navigationIconContentColor = contentColor,
                titleContentColor = contentColor,
                actionIconContentColor = contentColor,
            ),
        modifier = modifier,
    )
}

//region --- Inner Components ---
@Composable
private fun Title(
    title: String,
    style: TextStyle,
    color: Color = HabitTrackerTokens.onSurface,
) {
    Text(
        text = title,
        style = style,
        color = color,
    )
}

@Composable
private fun CollapseIcon(
    onClick: () -> Unit,
    color: Color = HabitTrackerTokens.onSurface,
) {
    IconButton(onClick = onClick) {
        Icon(
            painter = painterResource(R.drawable.ic_minimize_24dp),
            contentDescription = stringResource(R.string.a11y_close),
            tint = color,
            modifier = Modifier.size(24.dp),
        )
    }
}

/** The arrow of the screens that go back a step. */
@Composable
fun BackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onClick, modifier = modifier.size(48.dp)) {
        Icon(
            painter = painterResource(R.drawable.ic_back_24dp),
            contentDescription = stringResource(R.string.a11y_back),
            tint = HabitTrackerTokens.onSurface,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun AddButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors =
            buttonColors(
                containerColor = HabitTrackerTokens.action,
                contentColor = HabitTrackerTokens.onAction,
            ),
        modifier = Modifier.heightIn(48.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_plus_24dp),
            contentDescription = null,
            colorFilter = ColorFilter.tint(HabitTrackerTokens.onAction),
            modifier = Modifier.size(24.dp),
        )
    }
}
//endregion

//region --- Preview - TopBar ---
private data class TopBarPreviewData(
    val title: String = "Title",
    val hasNavigationIcon: Boolean = false,
    val hasActionButton: Boolean = false,
)

private class TopBarPreviewParameterProvider : PreviewParameterProvider<TopBarPreviewData> {
    override val values = sequenceOf(
        // No Navigation Icon, No Action Button
        TopBarPreviewData(),
        // Navigation Icon, No Action Button
        TopBarPreviewData(hasNavigationIcon = true),
        // Action Button, No Navigation Icon
        TopBarPreviewData(hasActionButton = true),
        // Navigation Icon, Action Button
        TopBarPreviewData(hasNavigationIcon = true, hasActionButton = true),
    )
}

@Preview
@Composable
private fun TopBarPreview(
    @PreviewParameter(TopBarPreviewParameterProvider::class) previewData: TopBarPreviewData,
) {
    TopBar(
        title = previewData.title,
        hasNavigationIcon = previewData.hasNavigationIcon,
        hasActionButton = previewData.hasActionButton,
    )
}
//endregion

//region --- Preview - GradientTopBar ---
@Preview
@Composable
private fun GradientTopBarPreview() {
    Column {
        GradientTopBar(title = "", isOverGradient = true, hasNavigationIcon = true)
        GradientTopBar(title = "", isOverGradient = false, hasNavigationIcon = true)
    }
}

@Preview
@Composable
private fun TopBarPartsPreview() {
    HabitTrackerTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .background(HabitTrackerTokens.surface)
                .padding(16.dp),
        ) {
            Title(title = stringResource(R.string.habits_tab_title), style = HabitTrackerTypography.headline4)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CollapseIcon(onClick = {})
                BackButton(onClick = {})
                AddButton(onClick = {})
            }
        }
    }
}
//endregion
