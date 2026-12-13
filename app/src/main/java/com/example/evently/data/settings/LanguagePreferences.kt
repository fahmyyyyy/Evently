package com.example.evently.data.settings

import android.content.Context
import java.util.Locale

object LanguagePreferences {

    const val ENGLISH = "en"
    const val ARABIC = "ar"

    private const val FILE = "evently_settings"
    private const val KEY_LANGUAGE = "language"

    fun current(context: Context): String {
        val saved = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, ENGLISH)
        return if (saved == ARABIC) ARABIC else ENGLISH
    }

    fun save(context: Context, language: String) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, language)
            .apply()
    }

    fun localeOf(language: String): Locale =
        if (language == ARABIC) Locale.forLanguageTag("ar-EG-u-nu-latn") else Locale.ENGLISH
}
