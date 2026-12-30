package com.example.habittracker.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.habittracker.R

//region --- Font Family ---
// One variable file with every weight. Each weight sets the `wght` axis, so each one looks different.
// Plus Jakarta Sans goes up to 800: the Black weight of the old design is 800 here.
@OptIn(ExperimentalTextApi::class)
private fun plusJakartaFont(weight: FontWeight) =
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = weight,
        variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
    )

val plusJakartaFonts: List<Font> = listOf(
    plusJakartaFont(FontWeight.Normal),
    plusJakartaFont(FontWeight.Medium),
    plusJakartaFont(FontWeight.SemiBold),
    plusJakartaFont(FontWeight.Bold),
    plusJakartaFont(FontWeight.ExtraBold),
)

val plusJakartaFamily = FontFamily(plusJakartaFonts)
//endregion

object HabitTrackerTypography {
    val headline4 =
        TextStyle(
            fontFamily = plusJakartaFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 32.sp,
        )

    val subtitle1 =
        TextStyle(
            fontFamily = plusJakartaFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
        )

    val button =
        TextStyle(
            fontFamily = plusJakartaFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
        )

    val bodyLarge =
        TextStyle(
            fontFamily = plusJakartaFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
        )

    val bodySmall =
        TextStyle(
            fontFamily = plusJakartaFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
        )

    val caption =
        TextStyle(
            fontFamily = plusJakartaFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
        )
}

/**
 * Material styles. Each one keeps its size and weight, and uses the font of the app, so no text of a
 * Material component falls back to the system font.
 */
val habitTrackerMaterialTypography: Typography = with(Typography()) {
    fun TextStyle.withFont() = copy(fontFamily = plusJakartaFamily)
    Typography(
        displayLarge = displayLarge.withFont(),
        displayMedium = displayMedium.withFont(),
        displaySmall = displaySmall.withFont(),
        headlineLarge = headlineLarge.withFont(),
        headlineMedium = headlineMedium.withFont(),
        headlineSmall = headlineSmall.withFont(),
        titleLarge = titleLarge.withFont(),
        titleMedium = titleMedium.withFont(),
        titleSmall = titleSmall.withFont(),
        bodyLarge = bodyLarge.withFont(),
        bodyMedium = bodyMedium.withFont(),
        bodySmall = bodySmall.withFont(),
        labelLarge = labelLarge.withFont(),
        labelMedium = labelMedium.withFont(),
        labelSmall = labelSmall.withFont(),
    )
}
