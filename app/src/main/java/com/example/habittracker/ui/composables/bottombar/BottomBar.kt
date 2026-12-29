package com.example.habittracker.ui.composables.bottombar

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.navigation.NavDestination
import com.example.habittracker.R
import com.example.habittracker.navigation.TopLevelDestination
import com.example.habittracker.ui.isTopLevelDestinationInHierarchy
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography

private val MaxTabLabelSize = 16.dp

@Composable
fun HabitTrackerBottomBar(
    destinations: List<TopLevelDestination>,
    onNavigateToDestination: (TopLevelDestination) -> Unit,
    currentDestination: NavDestination?,
    modifier: Modifier = Modifier,
) {
    HabitTrackerNavigationBar(modifier = modifier) {
        destinations.forEach { destination ->
            val selected = currentDestination.isTopLevelDestinationInHierarchy(destination)

            HabitTrackerNavigationBarItem(
                selected = selected,
                onClick = { onNavigateToDestination(destination) },
                icon = {
                    Image(
                        painter = painterResource(destination.iconResId),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(
                            if (selected) HabitTrackerTokens.onAction else HabitTrackerTokens.onSurfaceVariant,
                        ),
                        modifier = Modifier.size(24.dp),
                    )
                },
                label = {
                    Text(
                        text = stringResource(destination.titleResId),
                        style = tabLabelStyle(),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) HabitTrackerTokens.action else HabitTrackerTokens.onSurfaceVariant,
                    )
                },
            )
        }
    }
}

/** The labels of the tabs grow with the font of the phone, and stop at the size of 16 at a scale of 1. */
@Composable
private fun tabLabelStyle(): TextStyle {
    val style = HabitTrackerTypography.bodySmall
    return with(LocalDensity.current) {
        style.copy(fontSize = min(style.fontSize.toDp(), MaxTabLabelSize).toSp())
    }
}

/**
 * Habit Tracker navigation bar with content slot. Wraps Material 3 [NavigationBar].
 *
 * @param modifier Modifier to be applied to the navigation bar.
 * @param content Destinations inside the navigation bar. This should contain multiple
 * [NavigationBarItem]s.
 */
@Composable
fun HabitTrackerNavigationBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    NavigationBar(
        modifier = modifier.shadow(16.dp),
        containerColor = HabitTrackerTokens.surfaceContainerLowest,
        contentColor = HabitTrackerTokens.onSurfaceVariant,
        tonalElevation = 0.dp,
        content = content,
    )
}

/**
 * Habit Tracker navigation bar item with icon and label content slots. Wraps Material 3
 * [NavigationBarItem].
 *
 * @param selected Whether this item is selected.
 * @param onClick The callback to be invoked when this item is selected.
 * @param icon The item icon content.
 * @param modifier Modifier to be applied to this item.
 * @param selectedIcon The item icon content when selected.
 * @param enabled controls the enabled state of this item. When `false`, this item will not be
 * clickable and will appear disabled to accessibility services.
 * @param label The item text label content.
 * @param alwaysShowLabel Whether to always show the label for this item. If false, the label will
 * only be shown when this item is selected.
 */
@Composable
fun RowScope.HabitTrackerNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: @Composable (() -> Unit)? = null,
    alwaysShowLabel: Boolean = true,
) {
    NavigationBarItem(
        modifier = modifier,
        enabled = enabled,
        selected = selected,
        onClick = onClick,
        label = label,
        icon = icon,
        alwaysShowLabel = alwaysShowLabel,
        colors =
            NavigationBarItemDefaults.colors(
                selectedIconColor = HabitTrackerTokens.onAction,
                unselectedIconColor = HabitTrackerTokens.onSurfaceVariant,
                selectedTextColor = HabitTrackerTokens.action,
                unselectedTextColor = HabitTrackerTokens.onSurfaceVariant,
                indicatorColor = HabitTrackerTokens.action,
            ),
    )
}

//region --- Previews ---
@Preview
@Composable
fun HabitTrackerNavigationHomeTabSelectedPreview() {
//    val items = listOf("Home", "Profile")
//    val icons = listOf(
//        HabitTrackerIcons.AddUnselected,
//        HabitTrackerIcons.PersonUnselected
//    )
//
//    val selectedTabIndex = items.indexOf("Home")
//
//    HabitTrackerNavigationBar {
//        items.forEachIndexed { index, item ->
//            HabitTrackerNavigationBarItem(
//                icon = {
//                    Icon(
//                        imageVector = icons[index],
//                        contentDescription = item,
//                    )
//                },
//                label = { Text(item) },
//                selected = index == selectedTabIndex,
//                onClick = { },
//            )
//        }
//    }
}

@Preview
@Composable
fun HabitTrackerNavigationProfileTabSelectedPreview() {
//    val items = listOf("Home", "Profile")
//    val icons = listOf(
//        HabitTrackerIcons.AddUnselected,
//        HabitTrackerIcons.PersonUnselected
//    )
//
//    val selectedTabIndex = items.indexOf("Profile")
//
//    HabitTrackerNavigationBar {
//        items.forEachIndexed { index, item ->
//            HabitTrackerNavigationBarItem(
//                icon = {
//                    Icon(
//                        imageVector = icons[index],
//                        contentDescription = item,
//                    )
//                },
//                label = { Text(item) },
//                selected = index == selectedTabIndex,
//                onClick = { },
//            )
//        }
//    }
}

@Preview
@Composable
private fun HabitTrackerBottomBarPreview() {
    HabitTrackerTheme {
        HabitTrackerBottomBar(
            destinations = TopLevelDestination.entries,
            onNavigateToDestination = {},
            currentDestination = null,
        )
    }
}

@Preview
@Composable
private fun HabitTrackerNavigationBarPreview() {
    HabitTrackerTheme {
        HabitTrackerNavigationBar {
            HabitTrackerNavigationBarItem(
                selected = true,
                onClick = {},
                icon = { Icon(painter = painterResource(R.drawable.ic_habits_24dp), contentDescription = null) },
                label = { Text(text = stringResource(R.string.habits_tab_title)) },
            )
            HabitTrackerNavigationBarItem(
                selected = false,
                onClick = {},
                icon = { Icon(painter = painterResource(R.drawable.ic_home_24dp), contentDescription = null) },
                label = { Text(text = stringResource(R.string.home_tab_title)) },
            )
        }
    }
}
//endregion
