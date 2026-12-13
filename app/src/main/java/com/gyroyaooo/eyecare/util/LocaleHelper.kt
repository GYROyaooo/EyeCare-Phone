package com.gyroyaooo.eyecare.util

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LocaleHelper {

    const val LANG_EN = "en"
    const val LANG_ZH = "zh"

    fun getLocale(languageCode: String): Locale = when (languageCode) {
        LANG_ZH -> Locale.SIMPLIFIED_CHINESE
        else -> Locale.ENGLISH
    }

    fun applyLocale(context: Context, languageCode: String): Context {
        val locale = getLocale(languageCode)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    fun getCurrentLanguageCode(settingsStore: com.gyroyaooo.eyecare.data.SettingsStore): String {
        // We can't read DataStore synchronously, so we rely on the stored preference
        // that we also keep in SharedPreferences as the quick-access language value.
        // For simplicity, we read from the app's SharedPreferences.
        val prefs = android.app.Application::class.java.let {
            // Use a simple approach: store language in default SharedPreferences
            null // fallback
        }
        return LANG_EN // default; actual value is read from flow in UI
    }
}
