package com.example.hormuzminesweeper.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WaterBlue = Color(0xFF0D47A1)
private val Foam = Color(0xFFB3E5FC)
private val Deep = Color(0xFF001F3F)

private val LightColors = lightColorScheme(
    primary = WaterBlue,
    onPrimary = Color.White,
    background = Foam,
    onBackground = Deep
)

private val DarkColors = darkColorScheme(
    primary = Foam,
    onPrimary = Deep,
    background = Deep,
    onBackground = Foam
)

@Composable
fun HormuzTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(colorScheme = colors, content = content)
}

