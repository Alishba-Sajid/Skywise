package com.example.skywise.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class SkywiseExtraColors(
    val backgroundGradient: Brush,
    val heroGradient: Brush,
    val heroOnText: Color
)

private val DarkExtraColors = SkywiseExtraColors(
    backgroundGradient = Brush.verticalGradient(listOf(DarkBackgroundStart, DarkBackgroundEnd, DarkBackgroundStart)),
    heroGradient = Brush.linearGradient(listOf(DarkHeroGradientStart, DarkHeroGradientEnd)),
    heroOnText = DarkOnSurface
)

private val LightExtraColors = SkywiseExtraColors(
    backgroundGradient = Brush.verticalGradient(listOf(LightBackgroundStart, LightBackgroundEnd, LightBackgroundStart)),
    heroGradient = Brush.linearGradient(listOf(LightHeroGradientStart, LightHeroGradientEnd)),
    heroOnText = Color.White
)

private val LocalSkywiseExtraColors = staticCompositionLocalOf { LightExtraColors }

object SkywiseTheme {
    val extraColors: SkywiseExtraColors
        @Composable
        get() = LocalSkywiseExtraColors.current
}

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    tertiary = DarkTertiary,
    background = DarkBackgroundStart,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkSurface,
    surfaceContainerLow = DarkSurfaceContainer,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainer,
    surfaceContainerHighest = DarkSurfaceVariant,
    secondaryContainer = DarkSelected,
    onSecondaryContainer = DarkOnSurface,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
    error = Danger
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    tertiary = LightTertiary,
    background = LightBackgroundStart,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightSurfaceContainer,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainer,
    surfaceContainerHighest = LightSurfaceVariant,
    secondaryContainer = LightSelected,
    onSecondaryContainer = LightOnSurface,
    outline = LightOutline,
    outlineVariant = LightOutline,
    error = Danger
)

@Composable
fun SkywiseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors
    CompositionLocalProvider(LocalSkywiseExtraColors provides extraColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            content = content
        )
    }
}
