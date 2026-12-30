package com.example.habittracker.ui.language

import android.content.res.Configuration
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

// C-29: the app follows the language of the phone: Portuguese on a Portuguese phone, English otherwise
class AppLanguageTest {
    @Test
    fun englishPhoneGetsEnglish() {
        assertEquals("en", appLanguageOnPhoneIn(Locale.ENGLISH))
    }

    @Test
    fun portuguesePhoneGetsPortuguese() {
        assertEquals("pt", appLanguageOnPhoneIn(Locale("pt", "BR")))
    }

    @Test
    fun spanishPhoneGetsEnglish() {
        assertEquals("en", appLanguageOnPhoneIn(Locale("es", "ES")))
    }

    private fun appLanguageOnPhoneIn(locale: Locale): String {
        val base = InstrumentationRegistry.getInstrumentation().targetContext
        val configuration = Configuration(base.resources.configuration)
        configuration.setLocale(locale)
        val context = base.createConfigurationContext(configuration)
        val id = context.resources.getIdentifier("app_language", "string", context.packageName)
        return context.getString(id)
    }
}
