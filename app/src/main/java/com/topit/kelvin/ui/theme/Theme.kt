package com.topit.kelvin.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = SkyBlue,
    onPrimary = SkyBackground,
    primaryContainer = SkyBackground,
    onPrimaryContainer = NightBlue,
    secondary = SkyBlueLight,
    onSecondary = SkyBackground,
    tertiary = SunAmber,
    background = SkyBackground,
    onBackground = NightBlue,
    surface = SurfaceLight,
    onSurface = NightBlue,
)

private val DarkColorScheme = darkColorScheme(
    primary = SkyBlueLight,
    onPrimary = NightBlue,
    primaryContainer = SkyBlueDark,
    onPrimaryContainer = SkyBackground,
    secondary = SkyBlueDarkLight,
    onSecondary = NightBlue,
    tertiary = SunAmber,
    background = NightBlue,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
)

@Composable
fun KelvinTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content,
    )
}
