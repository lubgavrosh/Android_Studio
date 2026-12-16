package com.example.travelmate.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF185C4B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFA8D5BA),
    onPrimaryContainer = Color(0xFF12382B),
    secondary = Color(0xFF765B32),
    secondaryContainer = Color(0xFFF2E5D3),
    onSecondaryContainer = Color(0xFF3B2A0F),
    background = Color(0xFFF7F9F5),
    onBackground = Color(0xFF20342C),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF20342C),
    onSurfaceVariant = Color(0xFF4A5E55),
    outline = Color(0xFF74877D),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F5EF),
    surfaceContainer = Color(0xFFEBF0E9),
    surfaceContainerHigh = Color(0xFFE5EBE3),
    surfaceContainerHighest = Color(0xFFDFE6DD),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA8D5BA),
    onPrimary = Color(0xFF12382B),
    primaryContainer = Color(0xFF185C4B),
    onPrimaryContainer = Color(0xFFDFF3E7),
    secondary = Color(0xFFE3A44B),
    secondaryContainer = Color(0xFF4A3A1F),
    onSecondaryContainer = Color(0xFFF2E5D3),
    background = Color(0xFF14251F),
    onBackground = Color(0xFFE5F2E9),
    surface = Color(0xFF20342C),
    onSurface = Color(0xFFE5F2E9),
    onSurfaceVariant = Color(0xFFB7CCC0),
    outline = Color(0xFF8AA196),
    surfaceContainerLowest = Color(0xFF101D18),
    surfaceContainerLow = Color(0xFF1A2C25),
    surfaceContainer = Color(0xFF20342C),
    surfaceContainerHigh = Color(0xFF263D34),
    surfaceContainerHighest = Color(0xFF2C463C),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

@Composable
fun TravelMateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) {
            DarkColors
        } else {
            LightColors
        },
        typography = Typography(),
        content = content
    )
}
