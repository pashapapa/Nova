package com.nova.android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary          = NebulaPurple,
    onPrimary        = TextPrimary,
    primaryContainer = CosmosDark,
    secondary        = StarBlue,
    onSecondary      = TextPrimary,
    background       = CosmosBlack,
    onBackground     = TextPrimary,
    surface          = CosmosCard,
    onSurface        = TextPrimary,
    surfaceVariant   = CosmosDark,
    onSurfaceVariant = TextSecondary,
    outline          = CosmosBorder,
    error            = SupernovaRed,
    tertiary         = AuroraGreen
)

private val LightColorScheme = lightColorScheme(
    primary          = NebulaPurple,
    onPrimary        = LightTextPrimary,
    primaryContainer = LightCard,
    secondary        = StarBlue,
    onSecondary      = LightTextPrimary,
    background       = LightBackground,
    onBackground     = LightTextPrimary,
    surface          = LightSurface,
    onSurface        = LightTextPrimary,
    surfaceVariant   = LightCard,
    onSurfaceVariant = LightTextSecondary,
    outline          = LightBorder,
    error            = SupernovaRed,
    tertiary         = AuroraGreen
)

@Composable
fun NovaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography  = NovaTypography,
        shapes      = NovaShapes,
        content     = content
    )
}
