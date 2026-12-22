package com.example.wallpapers.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val WallpapersColorScheme = darkColorScheme(
    primary = AccentPrimary,
    secondary = AccentSecondary,
    background = BackgroundDark,
    surface = SurfaceDark,
    surfaceVariant = SurfaceElevated,
    onPrimary = TextPrimary,
    onSecondary = BackgroundDark,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    outline = OutlineSubtle
)

@Composable
fun WallpapersTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WallpapersColorScheme,
        typography = WallpapersTypography,
        content = content
    )
}
