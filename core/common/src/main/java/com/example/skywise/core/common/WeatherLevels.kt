package com.example.skywise.core.common

import kotlin.math.roundToInt

fun uvLevel(index: Double): String = when (index.roundToInt()) {
    in 0..2 -> "Low"
    in 3..5 -> "Moderate"
    in 6..7 -> "High"
    in 8..10 -> "Very high"
    else -> "Extreme"
}

fun humidityLevel(percent: Int): String = when {
    percent < 30 -> "Dry"
    percent <= 60 -> "Comfortable"
    else -> "Humid"
}

fun windLevel(speed: Double): String = when {
    speed < 6 -> "Calm"
    speed < 20 -> "Light breeze"
    speed < 39 -> "Windy"
    else -> "Strong wind"
}

fun rainLevel(percent: Int): String = when {
    percent < 20 -> "Unlikely"
    percent < 50 -> "Possible"
    else -> "Likely"
}
