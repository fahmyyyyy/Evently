package com.example.evently.ui.locale

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.evently.data.settings.LanguagePreferences
import java.util.Locale

val LocalAppLanguage = staticCompositionLocalOf { LanguagePreferences.ENGLISH }

@Composable
fun EventlyLocale(
    language: String,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val locale = LanguagePreferences.localeOf(language)
    val configuration = remember(context, language) {
        Configuration(context.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
    }
    val localizedContext = remember(configuration) {
        context.createConfigurationContext(configuration)
    }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides configuration,
        LocalAppLanguage provides language,
        LocalLayoutDirection provides if (language == LanguagePreferences.ARABIC) {
            LayoutDirection.Rtl
        } else {
            LayoutDirection.Ltr
        }
    ) {
        content()
    }
}

@Composable
fun currentLocale(): Locale = LocalConfiguration.current.locales[0]
