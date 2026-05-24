package com.example.mosquefinder.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Teal40,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = Teal90,
    onPrimaryContainer = Teal20,
    secondary = Gold40,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    secondaryContainer = Gold90,
    onSecondaryContainer = Gold20,
    background = Sand,
    onBackground = Ink,
    surface = androidx.compose.ui.graphics.Color.White,
    onSurface = Ink
)

private val DarkColors = darkColorScheme(
    primary = Teal90,
    onPrimary = Teal20,
    primaryContainer = Teal30,
    onPrimaryContainer = Teal90,
    secondary = Gold90,
    onSecondary = Gold20,
    secondaryContainer = Gold40,
    onSecondaryContainer = Gold90,
    background = SurfaceDark,
    onBackground = androidx.compose.ui.graphics.Color(0xFFE8E6DF),
    surface = SurfaceDark,
    onSurface = androidx.compose.ui.graphics.Color(0xFFE8E6DF)
)

@Composable
fun MosqueFinderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
