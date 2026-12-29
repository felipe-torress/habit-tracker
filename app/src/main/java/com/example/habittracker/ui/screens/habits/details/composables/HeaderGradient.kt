package com.example.habittracker.ui.screens.habits.details.composables

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.habittracker.ui.screens.habits.model.ColorUI

// Stops of the gradient behind the header of the details, from the approved frames 6a, 6e and 6f.
// The last stop is the `surface` of the theme, the only one that changes with it. The stops are not
// in the theme file, so they stay with the only screen that uses them.
private val blueStops = listOf(
    0f to Color(0xFF1457C8),
    0.30f to Color(0xFF2E8BFF),
    0.55f to Color(0xFF6F96FF),
    0.78f to Color(0xFFB3A7FF),
)

private val greenStops = listOf(
    0f to Color(0xFF007F78),
    0.30f to Color(0xFF00A991),
    0.55f to Color(0xFF35C6C4),
    0.78f to Color(0xFF7FDBFF),
)

private val purpleStops = listOf(
    0f to Color(0xFF6C0A8C),
    0.30f to Color(0xFFA100A9),
    0.55f to Color(0xFFD63FB4),
    0.78f to Color(0xFFFF8CC8),
)

// The gradient is 430 dp tall from the top of the screen. It is drawn behind the header and reaches
// under the first section title, which starts over its end.
val GRADIENT_HEIGHT: Dp = 430.dp

// Radial, with the center above the screen: 474 dp across and 495 dp down, from (206, -65) of the frame.
private const val CENTER_Y_DP = -65f
private const val RADIUS_ACROSS_DP = 474f
private const val RADIUS_DOWN_DP = 495f

/**
 * Paints the gradient behind the modifier, with its stops of [color] and the [surface] of the theme as
 * the last one. The radius is stretched down, as in Figma, without changing its center.
 */
fun Modifier.headerGradient(
    color: ColorUI,
    surface: Color,
): Modifier =
    drawBehind {
        val stops = when (color) {
            ColorUI.BLUE -> blueStops
            ColorUI.GREEN -> greenStops
            ColorUI.PURPLE -> purpleStops
        } + (1f to surface)

        val center = Offset(size.width / 2f, CENTER_Y_DP.dp.toPx())
        val radius = RADIUS_ACROSS_DP.dp.toPx()
        val brush = Brush.radialGradient(*stops.toTypedArray(), center = center, radius = radius)

        // The scale moves the rectangle too, so it is drawn from the y that lands on 0 and ends on 430 after it
        val factor = RADIUS_DOWN_DP / RADIUS_ACROSS_DP
        val centerY = center.y
        val top = centerY - centerY / factor
        val bottom = centerY + (GRADIENT_HEIGHT.toPx() - centerY) / factor

        withTransform({
            scale(scaleX = 1f, scaleY = factor, pivot = center)
        }) {
            drawRect(brush = brush, topLeft = Offset(0f, top), size = Size(size.width, bottom - top))
        }
    }
