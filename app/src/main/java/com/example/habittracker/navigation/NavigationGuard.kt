package com.example.habittracker.navigation

import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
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

/**
 * Pops the screen that asked, and only while it is still the one on top. A back that arrives after another
 * screen was already closed pops nothing, so it never closes two screens. A back is never dropped for a screen
 * that is not resumed: the event waits until the screen is shown again.
 */
fun NavController.popBackStackIfCurrent(asking: NavBackStackEntry) {
    if (isStillCurrent(currentBackStackEntry, asking)) popBackStack()
}

/** True when [asking] is the entry on top of the stack. Kept apart from NavController so the rule can be tested. */
internal fun <T> isStillCurrent(
    current: T?,
    asking: T,
): Boolean = current === asking

private fun NavController.guard(): NavigationGuard = NavigationGuard { currentBackStackEntry?.lifecycle?.currentState }
