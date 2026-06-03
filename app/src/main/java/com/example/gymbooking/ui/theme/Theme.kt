package com.example.gymbooking.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Базовые цвета
val Green = Color(0xFF00E676)
val DarkGreen = Color(0xFF00C853)
val Black = Color(0xFF121212)
val White = Color(0xFFFFFFFF)
val Grey = Color(0xFFB0B0B0)
val DarkGrey = Color(0xFF1E1E1E)
val Red = Color(0xFFFF5252)

private val DarkColorScheme = darkColorScheme(
    primary = Green,
    background = White,
    surface = DarkGrey,
    onPrimary = Color.Black,
    onBackground = White,
    onSurface = White,
    error = Red
)

private val LightColorScheme = lightColorScheme(
    primary = DarkGreen,
    background = White,      // 🔥 БЕЛЫЙ ФОН
    surface = White,         // 🔥 БЕЛЫЙ ФОН
    onPrimary = White,
    onBackground = Black,    // 🔥 ЧЁРНЫЙ ТЕКСТ
    onSurface = Black,       // 🔥 ЧЁРНЫЙ ТЕКСТ
    error = Red
)

@Composable
fun GymBookingTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        content = content
    )
}