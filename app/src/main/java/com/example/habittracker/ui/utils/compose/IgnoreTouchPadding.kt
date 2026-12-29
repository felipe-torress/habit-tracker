package com.example.habittracker.ui.utils.compose

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset

/**
 * Leaves out of the space the element takes the part of its touch areas that is not drawn, at each side, so that the
 * gaps around it are measured from what is seen, as in Figma. The touch areas keep their size.
 */
fun Modifier.ignoreTouchPadding(
    horizontal: Dp = 0.dp,
    vertical: Dp = 0.dp,
): Modifier =
    layout { measurable, constraints ->
        val x = horizontal.roundToPx()
        val y = vertical.roundToPx()
        val placeable = measurable.measure(constraints.offset(horizontal = 2 * x, vertical = 2 * y))
        layout((placeable.width - 2 * x).coerceAtLeast(0), (placeable.height - 2 * y).coerceAtLeast(0)) {
            placeable.place(-x, -y)
        }
    }
