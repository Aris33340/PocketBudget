package com.example.pocketbudget.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color.White,
    background = PurpleBackground,
    surface = GlassWhite
)

private val LightColorScheme = lightColorScheme(
    primary = PurpleBackground,
    background = Color.White,
    surface = Color.White
)

@Composable
fun PocketBudgetTheme(
    content: @Composable () -> Unit
) {
    // Kita buat simpel agar fokus pada background gradasi di MainActivity
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}