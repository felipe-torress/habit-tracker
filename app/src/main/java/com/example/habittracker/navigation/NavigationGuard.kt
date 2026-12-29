package com.example.habittracker.navigation

import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController
import androidx.navigation.NavOptions

/**
 * Opens a screen only while the screen that asks is resumed. After a navigation, the new screen is not resumed
 * until its transition ends, so a second tap that arrives meanwhile opens nothing (L-57).
 *
 * @param stateOfCurrentScreen the state of the screen on top of the stack, or null when there is none.
 */
class NavigationGuard(
    private val stateOfCurrentScreen: () -> Lifecycle.State?,
) {
    /** Runs [action] and returns true, unless the current screen is not resumed. */
    fun run(action: () -> Unit): Boolean {
        if (stateOfCurrentScreen() != Lifecycle.State.RESUMED) return false
        action()
        return true
    }
}

fun NavController.navigateOnce(
    route: Any,
    navOptions: NavOptions? = null,
) {
    guard().run { navigate(route = route, navOptions = navOptions) }
}

fun NavController.popBackStackOnce() {
    guard().run { popBackStack() }
}

private fun NavController.guard(): NavigationGuard = NavigationGuard { currentBackStackEntry?.lifecycle?.currentState }
