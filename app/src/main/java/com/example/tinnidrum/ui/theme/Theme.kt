package com.example.tinnidrum.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = TealCalm,
    onPrimary = OceanDeep,
    primaryContainer = TealDark,
    onPrimaryContainer = TealLight,
    secondary = CyanAccent,
    onSecondary = OceanDeep,
    secondaryContainer = OceanSurfaceVariant,
    onSecondaryContainer = CyanLight,
    tertiary = AmberWarm,
    onTertiary = OceanDeep,
    background = OceanDeep,
    onBackground = TextPrimary,
    surface = OceanSurface,
    onSurface = TextPrimary,
    surfaceVariant = OceanSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = CardBorder
)

private val LightColorScheme = lightColorScheme(
    primary = TealDark,
    onPrimary = Color.White,
    primaryContainer = TealLight,
    onPrimaryContainer = OceanDeep,
    secondary = CyanAccent,
    onSecondary = OceanDeep,
    tertiary = AmberWarm,
    onTertiary = Color.White,
    background = Color(0xFFF1F5F9),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1)
)

@Composable
fun TinniDrumTheme(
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
