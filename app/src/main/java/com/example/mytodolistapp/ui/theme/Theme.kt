package com.example.mytodolistapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF0066CC),
    onPrimary = Color.White,
    secondary = Color(0xFF008BA3),
    onSecondary = Color.White,
    background = Color(0xFFF4F6F9),
    onBackground = Color(0xFF111111),
    surface = Color.White,
    onSurface = Color(0xFF111111),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF6BB8FF),
    onPrimary = Color.Black,
    secondary = Color(0xFF55D9E6),
    onSecondary = Color.Black,
    background = Color(0xFF0D1117),
    onBackground = Color(0xFFE9EDF4),
    surface = Color(0xFF161B22),
    onSurface = Color(0xFFE9EDF4),
)

@Composable
fun MyTodoListAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography(),
        shapes = Shapes(),
        content = content
    )
}
