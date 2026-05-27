package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryPurple,
    onPrimary = OnPrimaryPurple,
    background = BackgroundDark,
    surface = SurfaceDark,
    onBackground = TextLightDark,
    onSurface = TextLightDark,
    surfaceVariant = SurfaceDark,
    onSurfaceVariant = TextSubtleDark,
    outline = BorderDark
)

// Using a simplified Light mode for now based on same dark palette if desired, 
// or keep light mode somewhat standard. 
// Given the request asks for "Elegant Dark" design theme, I will set dark as primary.
private val LightColorScheme = lightColorScheme(
    primary = PrimaryPurple,
    onPrimary = OnPrimaryPurple,
    background = Color(0xFFF0F0F0),
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFEFEFEF),
    onSurfaceVariant = Color(0xFF49454F),
    outline = BorderDark
)

@Composable
fun NoteSyncTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}
