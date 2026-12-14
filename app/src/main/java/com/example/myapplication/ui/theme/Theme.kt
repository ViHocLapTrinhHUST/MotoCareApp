package com.example.myapplication.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalMotoColors = staticCompositionLocalOf { LightMotoPalette }

object MotoTheme {
    val colors: MotoPalette
        @Composable
        get() = LocalMotoColors.current
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkMotoPalette else LightMotoPalette
    val m3Scheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.redline,
            onPrimary = Color.White,
            primaryContainer = palette.redlineTint,
            onPrimaryContainer = palette.inkPrimary,
            secondary = palette.steelBlue,
            onSecondary = Color.White,
            background = palette.canvas,
            onBackground = palette.inkPrimary,
            surface = palette.card,
            onSurface = palette.inkPrimary,
            surfaceVariant = palette.recessed,
            onSurfaceVariant = palette.inkSecondary,
            outline = palette.border,
            outlineVariant = palette.border
        )
    } else {
        lightColorScheme(
            primary = palette.redline,
            onPrimary = Color.White,
            primaryContainer = palette.redlineTint,
            onPrimaryContainer = palette.inkPrimary,
            secondary = palette.steelBlue,
            onSecondary = Color.White,
            background = palette.canvas,
            onBackground = palette.inkPrimary,
            surface = palette.card,
            onSurface = palette.inkPrimary,
            surfaceVariant = palette.recessed,
            onSurfaceVariant = palette.inkSecondary,
            outline = palette.border,
            outlineVariant = palette.border
        )
    }

    CompositionLocalProvider(LocalMotoColors provides palette) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = Typography,
            content = content
        )
    }
}
