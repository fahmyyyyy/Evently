package com.example.evently.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

data class EventlyColors(
    val page: Color,
    val surface: Color,
    val inset: Color,
    val hairline: Color,
    val primary: Color,
    val deepPrimary: Color,
    val text: Color,
    val secondary: Color,
    val muted: Color,
    val body: Color,
    val destructive: Color,
    val bar: Color,
    val isDark: Boolean
)

private val Light = EventlyColors(
    page = Color(0xFFF4F7FF),
    surface = Color(0xFFFFFFFF),
    inset = Color(0xFFF4F7FF),
    hairline = Color(0xFFF0F0F0),
    primary = Color(0xFF0E3A99),
    deepPrimary = Color(0xFF00298D),
    text = Color(0xFF1C1C1C),
    secondary = Color(0xFF525355),
    muted = Color(0xFF888A8E),
    body = Color(0xFF686868),
    destructive = Color(0xFFE53935),
    bar = Color(0xFFFFFFFF),
    isDark = false
)

private val Dark = EventlyColors(
    page = Color(0xFF000F30),
    surface = Color(0xFF001440),
    inset = Color(0xFF000F30),
    hairline = Color(0xFF002D8F),
    primary = Color(0xFF457AED),
    deepPrimary = Color(0xFF457AED),
    text = Color(0xFFFFFFFF),
    secondary = Color(0xFFD6D6D6),
    muted = Color(0xFFB9B9B9),
    body = Color(0xFFD6D6D6),
    destructive = Color(0xFFE53935),
    bar = Color(0xFF000F30),
    isDark = true
)

@Composable
fun eventlyColors(): EventlyColors {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return if (dark) Dark else Light
}
