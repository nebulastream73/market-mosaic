package com.gapsone0.lutgut.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val MarketColorScheme = lightColorScheme(
    primary = Terracotta,
    onPrimary = TextOnPrimary,
    primaryContainer = TerracottaLight,
    onPrimaryContainer = TextPrimary,
    secondary = Sage,
    onSecondary = TextOnPrimary,
    secondaryContainer = SurfaceSand,
    onSecondaryContainer = TextSecondary,
    tertiary = SunGold,
    onTertiary = TextPrimary,
    background = CreamBase,
    onBackground = TextPrimary,
    surface = CreamBase,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceSand,
    onSurfaceVariant = TextSecondary,
    outline = BorderSand,
    outlineVariant = BorderSand,
    error = Terracotta,
    onError = TextOnPrimary,
    scrim = DuskDeep
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MarketColorScheme,
        typography = AppTypography,
        content = content
    )
}
