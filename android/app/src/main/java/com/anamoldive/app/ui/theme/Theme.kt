package com.anamoldive.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Violet = Color(0xFF7C3AED)
private val VioletDark = Color(0xFFA78BFA)
private val Pink = Color(0xFFEC4899)
private val BgLight = Color(0xFFF8F7FF)
private val BgDark = Color(0xFF121118)

private val LightColors = lightColorScheme(
    primary = Violet,
    secondary = Pink,
    background = BgLight,
    surface = Color.White,
    onPrimary = Color.White,
    onBackground = Color(0xFF1F1B2E),
    onSurface = Color(0xFF1F1B2E)
)

private val DarkColors = darkColorScheme(
    primary = VioletDark,
    secondary = Pink,
    background = BgDark,
    surface = Color(0xFF1E1C27),
    onPrimary = Color(0xFF1F1B2E),
    onBackground = Color(0xFFF3F0FF),
    onSurface = Color(0xFFF3F0FF)
)

@Composable
fun AnamolDiveTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography(),
        content = content
    )
}
