package com.minwan.lyricvideo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkStudioColors = darkColorScheme(
    primary = StudioAccent,
    secondary = StudioAccentGold,
    tertiary = StudioSuccess,
    background = StudioBackground,
    surface = StudioSurface,
    surfaceVariant = StudioSurfaceElevated,
    onPrimary = StudioTextPrimary,
    onSecondary = StudioBackground,
    onBackground = StudioTextPrimary,
    onSurface = StudioTextPrimary,
    onSurfaceVariant = StudioTextSecondary,
    outline = StudioBorder
)

@Composable
fun MinwanLyricVideoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkStudioColors,
        content = content
    )
}
