package com.example.habittracker.ui

import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import com.example.habittracker.navigation.HabitTrackerNavHost
import com.example.habittracker.navigation.TopLevelDestination
import com.example.habittracker.ui.composables.bottombar.HabitTrackerBottomBar
import com.example.habittracker.ui.theme.HabitTrackerTokens

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun HabitTrackerApp(appState: AppState = rememberAppState()) {
    // The icons of the status bar follow the theme, as set by enableEdgeToEdge in MainActivity

    Scaffold(
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        containerColor = HabitTrackerTokens.surface,
        // The top is left to each screen: its top bar adds the status bar, and the details draw under it
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(
            WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
        ),
        bottomBar = {
            if (appState.isOnMainScreen) {
                HabitTrackerBottomBar(
                    destinations = appState.topLevelDestinations,
                    currentDestination = appState.currentDestination,
                    onNavigateToDestination = appState::navigateToTopLevelDestination,
                    modifier = Modifier.testTag("HabitTrackerBottomBar"),
                )
            }
        },
    ) { paddingValues ->
        HabitTrackerNavHost(
            appState = appState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues),
        )
    }
}

fun NavDestination?.isTopLevelDestinationInHierarchy(destination: TopLevelDestination) =
    this?.hierarchy?.any {
        it.route?.contains(destination.name, true) ?: false
    } ?: false
