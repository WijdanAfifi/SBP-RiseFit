package com.risefit.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = RiseFitEmeraldDark,
    onPrimary = RiseFitSurface,
    primaryContainer = RiseFitEmeraldLight,
    onPrimaryContainer = RiseFitEmeraldDark,
    secondary = RiseFitCoral,
    onSecondary = RiseFitSurface,
    secondaryContainer = RiseFitCoralLight,
    onSecondaryContainer = RiseFitCoral,
    background = RiseFitBackground,
    onBackground = RiseFitTextPrimary,
    surface = RiseFitSurface,
    onSurface = RiseFitTextPrimary,
    surfaceVariant = RiseFitBackground,
    onSurfaceVariant = RiseFitTextSecondary,
    outline = RiseFitCardBorder
)

@Composable
fun RiseFitTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = RiseFitTypography,
        content = content
    )
}
