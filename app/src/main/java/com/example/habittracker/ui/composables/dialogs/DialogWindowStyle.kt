package com.example.habittracker.ui.composables.dialogs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import com.example.habittracker.R

private const val SCRIM_ALPHA = 0.4f

/**
 * What the window of every dialog has: the scrim of the design, black at 40%, and a fade of 200 ms to
 * show and to hide. The system scales the fade, so with animations turned off the dialog changes at once.
 * Called inside the dialog.
 */
@Composable
internal fun DialogWindowStyle() {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window
    SideEffect {
        window?.setDimAmount(SCRIM_ALPHA)
        window?.setWindowAnimations(R.style.Animation_HabitTracker_Dialog)
    }
}
