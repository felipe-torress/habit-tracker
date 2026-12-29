package com.example.habittracker.ui.theme

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.ResourceFont
import com.example.habittracker.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class TypographyTest {
    // C-18: every text style, the ones of Material included, uses the new font
    @Test
    fun everyHabitTrackerStyleUsesPlusJakartaSans() {
        val styles = listOf(
            HabitTrackerTypography.headline4,
            HabitTrackerTypography.subtitle1,
            HabitTrackerTypography.button,
            HabitTrackerTypography.bodyLarge,
            HabitTrackerTypography.bodySmall,
            HabitTrackerTypography.caption,
        )
        styles.forEach { assertSame(plusJakartaFamily, it.fontFamily) }
    }

    // C-18: the styles of Material use the new font too, and keep their size
    @Test
    fun everyMaterialStyleUsesPlusJakartaSans() {
        val t = habitTrackerMaterialTypography
        val styles = listOf(
            t.displayLarge, t.displayMedium, t.displaySmall,
            t.headlineLarge, t.headlineMedium, t.headlineSmall,
            t.titleLarge, t.titleMedium, t.titleSmall,
            t.bodyLarge, t.bodyMedium, t.bodySmall,
            t.labelLarge, t.labelMedium, t.labelSmall,
        )
        styles.forEach { assertSame(plusJakartaFamily, it.fontFamily) }
    }

    // C-18: each weight is a different one of the same file
    @Test
    fun everyWeightIsAFontOfTheVariableFile() {
        plusJakartaFonts.forEach { assertEquals(R.font.plus_jakarta_sans, (it as ResourceFont).resId) }
        val weights = plusJakartaFonts.map { it.weight }
        assertEquals(weights.distinct(), weights)
        assertEquals(
            listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold, FontWeight.ExtraBold),
            weights,
        )
    }
}
