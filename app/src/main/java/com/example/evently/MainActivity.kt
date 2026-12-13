package com.example.evently

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.evently.data.settings.LanguagePreferences
import com.example.evently.navigation.AppNavigation
import com.example.evently.ui.locale.EventlyLocale
import com.example.evently.ui.theme.EventlyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val systemInDarkTheme = isSystemInDarkTheme()
            var darkTheme by remember { mutableStateOf(systemInDarkTheme) }
            var language by remember { mutableStateOf(LanguagePreferences.current(this)) }
            EventlyLocale(language = language) {
                EventlyTheme(darkTheme = darkTheme) {
                    AppNavigation(
                        darkTheme = darkTheme,
                        onThemeChange = { darkTheme = it },
                        language = language,
                        onLanguageChange = {
                            LanguagePreferences.save(this, it)
                            language = it
                        }
                    )
                }
            }
        }
    }
}
