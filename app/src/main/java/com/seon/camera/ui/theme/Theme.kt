package com.seon.camera.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SeonDarkColorScheme = darkColorScheme(
    primary = FilmAmber,
    onPrimary = Obsidian,
    primaryContainer = FilmAmberSoft,
    onPrimaryContainer = WarmIvory,
    secondary = MintCcd,
    onSecondary = Obsidian,
    tertiary = DateStampOrange,
    onTertiary = Obsidian,
    background = Obsidian,
    onBackground = WarmIvory,
    surface = SurfaceDark,
    onSurface = WarmIvory,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = MutedSilver,
    outline = HairlineDark,
    error = DangerCoral,
    onError = Obsidian
)

@Composable
fun SeonTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SeonDarkColorScheme,
        typography = SeonTypography,
        content = content
    )
}
