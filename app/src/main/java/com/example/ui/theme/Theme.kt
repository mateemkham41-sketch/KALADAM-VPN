package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KaladamDarkColorScheme = darkColorScheme(
    primary = EmeraldNeon,
    onPrimary = ObsidianVoid,
    primaryContainer = EmeraldDarkPill,
    onPrimaryContainer = EmeraldNeon,
    secondary = AmberGold,
    onSecondary = ObsidianVoid,
    secondaryContainer = GlassCardRaised,
    onSecondaryContainer = TextBright,
    tertiary = CrimsonAccent,
    onTertiary = TextBright,
    background = ObsidianVoid,
    onBackground = TextBright,
    surface = EmeraldSurface,
    onSurface = TextBright,
    surfaceVariant = GlassCardRaised,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    outlineVariant = GlassBorderSoft,
    error = CrimsonAccent,
    onError = TextBright
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KaladamKashmirTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = KaladamDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
