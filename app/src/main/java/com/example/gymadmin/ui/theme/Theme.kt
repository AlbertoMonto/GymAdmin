package com.example.gymadmin.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF6B00),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF2A1500),
    onPrimaryContainer = Color(0xFFFF6B00),
    secondary = Color(0xFFFF6B00),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF3E3E3E),
    onSecondaryContainer = Color.White,
    background = Color(0xFF121212),
    onBackground = Color.White,
    surface = Color(0xFF2A2A2A),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1E1E1E),
    onSurfaceVariant = Color(0xFFAAAAAA),
    outline = Color(0xFF2E2E2E),
    outlineVariant = Color(0xFF444444),
    error = Color(0xFFFF4444),
    onError = Color.White,
    inverseSurface = Color(0xFFE8E8E8),
    inverseOnSurface = Color(0xFF121212)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFFF6B00),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE0C0),
    onPrimaryContainer = Color(0xFF4A2000),
    secondary = Color(0xFFFF6B00),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E0E0),
    onSecondaryContainer = Color(0xFF333333),
    background = Color(0xFFF4F4F4),
    onBackground = Color(0xFF111111),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFEEEEEE),
    onSurfaceVariant = Color(0xFF666666),
    outline = Color(0xFFDDDDDD),
    outlineVariant = Color(0xFFCCCCCC),
    error = Color(0xFFFF4444),
    onError = Color.White,
    inverseSurface = Color(0xFF2A2A2A),
    inverseOnSurface = Color.White
)

@Composable
fun GymAdminTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
