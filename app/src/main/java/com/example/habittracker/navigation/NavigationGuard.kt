package com.example.habittracker.navigation

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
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
 * Pops the screen that asked, and only while it is the one on top, so it never closes two screens. A back from
 * a screen that another one covers, such as a save that ends under the task screen, waits until that screen is
 * shown again. A screen that was already closed is never shown again, so its back pops nothing.
 */
fun NavController.popBackStackIfCurrent(asking: NavBackStackEntry) {
    popWhenCurrent(asking.lifecycle, isCurrent = { isStillCurrent(currentBackStackEntry, asking) }, pop = { popBackStack() })
}

/** Runs [pop] now when [isCurrent], and otherwise the next time [screen] is resumed. */
internal fun popWhenCurrent(
    screen: Lifecycle,
    isCurrent: () -> Boolean,
    pop: () -> Unit,
) {
    if (isCurrent()) {
        pop()
        return
    }
    screen.addObserver(
        object : LifecycleEventObserver {
            override fun onStateChanged(
                source: LifecycleOwner,
                event: Lifecycle.Event,
            ) {
                if (event != Lifecycle.Event.ON_RESUME) return
                screen.removeObserver(this)
                if (isCurrent()) pop()
            }
        },
    )
}

/** True when [asking] is the entry on top of the stack. Kept apart from NavController so the rule can be tested. */
internal fun <T> isStillCurrent(
    current: T?,
    asking: T,
): Boolean = current === asking

private fun NavController.guard(): NavigationGuard = NavigationGuard { currentBackStackEntry?.lifecycle?.currentState }
