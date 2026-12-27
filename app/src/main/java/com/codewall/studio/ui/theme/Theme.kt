package com.codewall.studio.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ObsidianBg = Color(0xFF0B0E14)
val ObsidianSurface = Color(0xFF131824)
val ObsidianSurfaceVariant = Color(0xFF1B2233)
val ElectricViolet = Color(0xFF7C4DFF)
val ElectricCyan = Color(0xFF00E5FF)
val StudioTextPrimary = Color(0xFFF0F4FF)
val StudioTextSecondary = Color(0xFF9AA7C7)
val StudioError = Color(0xFFFF5370)
val StudioSuccess = Color(0xFF00E676)

private val DarkColorScheme = darkColorScheme(
    primary = ElectricViolet,
    onPrimary = Color.White,
    secondary = ElectricCyan,
    onSecondary = Color(0xFF001F24),
    tertiary = Color(0xFFFF4081),
    background = ObsidianBg,
    onBackground = StudioTextPrimary,
    surface = ObsidianSurface,
    onSurface = StudioTextPrimary,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = StudioTextSecondary,
    error = StudioError,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6200EA),
    onPrimary = Color.White,
    secondary = Color(0xFF00838F),
    onSecondary = Color.White,
    tertiary = Color(0xFFD81B60),
    background = Color(0xFFF6F8FC),
    onBackground = Color(0xFF111827),
    surface = Color.White,
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFE8EEF8),
    onSurfaceVariant = Color(0xFF4B5563),
    error = Color(0xFFD32F2F),
    onError = Color.White
)

@Composable
fun CodeWallTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        content = content
    )
}
