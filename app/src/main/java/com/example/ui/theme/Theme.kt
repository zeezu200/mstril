package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF5EA8FF),
    onPrimary = Color(0xFF082247),
    primaryContainer = Color(0xFF123663),
    onPrimaryContainer = Color(0xFFD6E8FF),
    secondary = DiwaniTeal,
    onSecondary = Color(0xFF022C1A),
    secondaryContainer = Color(0xFF064E30),
    onSecondaryContainer = Color(0xFFA7F3D0),
    tertiary = DiwaniGold,
    onTertiary = Color(0xFF271700),
    error = Color(0xFFFB7185),
    onError = Color(0xFF3F0616),
    background = Color(0xFF0A0F1A),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF111827),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF26334D),
    outlineVariant = Color(0xFF1E293B)
)

private val LightColorScheme = lightColorScheme(
    primary = HighDensityPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEAFE),
    onPrimaryContainer = HighDensityOnPrimaryContainer,
    secondary = DiwaniTeal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8F5E5),
    onSecondaryContainer = Color(0xFF065F37),
    tertiary = DiwaniGold,
    onTertiary = Color.White,
    error = DiwaniRed,
    onError = Color.White,
    background = HighDensityBg,
    onBackground = Color(0xFF0F172A),
    surface = HighDensitySurface,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = HighDensitySurfaceVariant,
    onSurfaceVariant = Color(0xFF475569),
    outline = HighDensityOutline,
    outlineVariant = Color(0xFFE2E8F0)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
