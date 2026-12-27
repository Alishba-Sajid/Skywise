package com.example.skywise.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

data class SkywiseExtraColors(
    val backgroundGradient: Brush,
    val heroGradient: Brush,
    val heroOnText: Color,
    val heroAccent: Color,
    val cardBackground: Color,
    val chipBackground: Color,
    val isDark: Boolean
)

val LocalSkywiseExtraColors = staticCompositionLocalOf {
    SkywiseExtraColors(
        backgroundGradient = Brush.verticalGradient(listOf(LightBackgroundStart, LightBackgroundEnd, LightBackgroundStart)),
        heroGradient = Brush.verticalGradient(listOf(LightHeroGradientStart, LightHeroGradientEnd)),
        heroOnText = Color.White,
        heroAccent = Color(0xFFFDE047),
        cardBackground = LightSurface,
        chipBackground = LightSurfaceVariant,
        isDark = false
    )
}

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
    outline = DarkOutline,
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
    outline = LightOutline,
    error = Danger
)

@Composable
fun SkywiseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val extraColors = if (darkTheme) {
        SkywiseExtraColors(
            backgroundGradient = Brush.verticalGradient(listOf(DarkBackgroundStart, DarkBackgroundEnd, DarkBackgroundStart)),
            heroGradient = Brush.verticalGradient(listOf(DarkHeroGradientStart, DarkHeroGradientEnd)),
            heroOnText = Color(0xFFF8FAFC),
            heroAccent = DarkPrimary,
            cardBackground = DarkSurface,
            chipBackground = DarkSurfaceVariant,
            isDark = true
        )
    } else {
        SkywiseExtraColors(
            backgroundGradient = Brush.verticalGradient(listOf(LightBackgroundStart, LightBackgroundEnd, LightBackgroundStart)),
            heroGradient = Brush.verticalGradient(listOf(LightHeroGradientStart, LightHeroGradientEnd)),
            heroOnText = Color.White,
            heroAccent = Color(0xFFFDE047),
            cardBackground = LightSurface,
            chipBackground = LightSurfaceVariant,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalSkywiseExtraColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
