package com.example.skywise.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

object Dimens {
    val ScreenPadding = 16.dp
    val SectionSpacing = 20.dp
    val ItemSpacing = 12.dp

    val ReadableWidth = 640.dp
    val WideWidth = 1120.dp
}

enum class WindowWidth { COMPACT, MEDIUM, EXPANDED }

@Composable
fun windowWidth(): WindowWidth {
    val width = LocalConfiguration.current.screenWidthDp
    return when {
        width >= 840 -> WindowWidth.EXPANDED
        width >= 600 -> WindowWidth.MEDIUM
        else -> WindowWidth.COMPACT
    }
}

private const val LARGE_FONT_SCALE = 1.3f

@Composable
fun hasLargeText(): Boolean = LocalDensity.current.fontScale >= LARGE_FONT_SCALE
