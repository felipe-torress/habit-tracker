package com.example.habittracker.ui.utils.compose

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.flow.collectLatest

/**
 * Scrolls the element into view while it, or something inside it, has the focus: when the keyboard opens, and when the
 * element changes its size. It goes in a part that scrolls, which has room made for the keyboard.
 *
 * @param isSettled Changes when an element that opens with an animation has finished opening, to ask again.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.keepInViewWhileFocused(isSettled: Boolean = true): Modifier {
    val requester = remember { BringIntoViewRequester() }
    var isFocused by remember { mutableStateOf(false) }
    var size by remember { mutableStateOf(IntSize.Zero) }
    val ime = WindowInsets.ime
    val density = LocalDensity.current

    LaunchedEffect(isFocused, isSettled) {
        if (!isFocused) return@LaunchedEffect
        snapshotFlow { ime.getBottom(density) to size }.collectLatest {
            // The layout with the new room comes first
            withFrameNanos {}
            requester.bringIntoView()
        }
    }

    return this
        .bringIntoViewRequester(requester)
        .onFocusChanged { isFocused = it.hasFocus }
        .onSizeChanged { size = it }
}
