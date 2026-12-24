package com.example.skywise.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Gold,
    onPrimary = Navy,
    secondary = PurpleLight,
    onSecondary = LightText,
    tertiary = Gold,
    background = Navy,
    onBackground = LightText,
    surface = CardDark,
    onSurface = LightText,
    surfaceVariant = Purple,
    onSurfaceVariant = LightText,
    outline = Muted,
    error = Danger
)

private val LightColorScheme = lightColorScheme(
    primary = Purple,
    onPrimary = CloudWhite,
    secondary = Gold,
    onSecondary = Navy,
    tertiary = PurpleLight,
    background = CloudWhite,
    onBackground = Navy,
    surface = CardLight,
    onSurface = Navy,
    surfaceVariant = Color(0xFFE8E7F5),
    onSurfaceVariant = Purple,
    outline = PurpleLight,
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
