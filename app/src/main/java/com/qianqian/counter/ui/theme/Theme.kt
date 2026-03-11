package com.qianqian.counter.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFFB55400),
    secondary = Color(0xFFD97706),
    tertiary = Color(0xFF7C2D12),
    background = Color(0xFFFFFBF6),
    surface = Color(0xFFFFFBF6),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB36B),
    secondary = Color(0xFFF59E0B),
    tertiary = Color(0xFFFBBF24),
)

@Composable
fun QianQianTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content,
    )
}
