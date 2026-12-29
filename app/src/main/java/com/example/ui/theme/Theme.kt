package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = VibrantPurplePrimary,
    secondary = Color(0xFFB1D1FF),
    tertiary = VibrantBlueContainer,
    background = AppBackgroundDark,
    surface = AppSurfaceDark,
    surfaceVariant = AppSurfaceVariantDark,
    onBackground = OnSurfaceDark,
    onSurface = OnSurfaceDark,
    onPrimary = Color.White,
    onSecondary = Color(0xFF21005D),
    outlineVariant = OutlineDark
)

private val LightColorScheme = lightColorScheme(
    primary = VibrantPurplePrimary,
    secondary = VibrantBlueSecondary,
    tertiary = VibrantBlueContainer,
    background = AppBackgroundLight,
    surface = AppSurfaceLight,
    surfaceVariant = AppSurfaceVariantLight,
    onBackground = OnSurfaceLight,
    onSurface = OnSurfaceLight,
    onPrimary = Color.White,
    onSecondary = Color.White,
    outlineVariant = OutlineLight
)

@Composable
fun CatAcademyTheme(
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
