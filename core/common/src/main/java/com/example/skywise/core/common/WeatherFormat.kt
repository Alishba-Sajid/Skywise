package com.example.skywise.core.common

import com.example.skywise.domain.model.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

fun weatherDescription(code: Int): String = when (code) {
    0 -> "Clear sky"
    1 -> "Mainly clear"
    2 -> "Partly cloudy"
    3 -> "Overcast"
    45, 48 -> "Foggy"
    51, 53, 55 -> "Drizzle"
    56, 57 -> "Freezing drizzle"
    61 -> "Slight rain"
    63 -> "Rain"
    65 -> "Heavy rain"
    66, 67 -> "Freezing rain"
    71 -> "Slight snow"
    73 -> "Snow"
    75 -> "Heavy snow"
    77 -> "Snow grains"
    80, 81, 82 -> "Rain showers"
    85, 86 -> "Snow showers"
    95 -> "Thunderstorm"
    96, 99 -> "Thunderstorm with hail"
    else -> "Unknown"
}

fun weatherEmoji(code: Int, isDay: Boolean = true): String = when (code) {
    0 -> if (isDay) "☀️" else "🌙"
    1, 2 -> if (isDay) "⛅" else "☁️"
    3 -> "☁️"
    45, 48 -> "🌫️"
    51, 53, 55, 56, 57 -> "🌦️"
    61, 63, 65, 66, 67, 80, 81, 82 -> "🌧️"
    71, 73, 75, 77, 85, 86 -> "❄️"
    95, 96, 99 -> "⛈️"
    else -> "🌤️"
}

fun Double.formatTemp(unit: TemperatureUnit): String = "${this.roundToInt()}${unit.symbol}"
fun Double.formatWind(unit: WindSpeedUnit): String = "${this.roundToInt()} ${unit.symbol}"

fun String.hourLabel(): String = try {
    LocalDateTime.parse(this).format(DateTimeFormatter.ofPattern("ha", Locale.getDefault()))
} catch (_: Exception) {
    try { this.takeLast(5) } catch (_: Exception) { this }
}

fun String.dayLabel(): String = try {
    LocalDate.parse(this).format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
} catch (_: Exception) { this }

fun String.shortDay(): String = try {
    LocalDate.parse(this).format(DateTimeFormatter.ofPattern("EEE", Locale.getDefault()))
} catch (_: Exception) { this }

fun String.timeLabel(): String = try {
    LocalDateTime.parse(this).format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
} catch (_: Exception) {
    try {
        // sometimes ISO time only
        this.substringAfter("T").take(5)
    } catch (_: Exception) { this }
}

fun greetingForHour(hour: Int): String = when (hour) {
    in 5..11 -> "Good Morning"
    in 12..16 -> "Good Afternoon"
    in 17..20 -> "Good Evening"
    else -> "Good Night"
}

fun aqiCategory(aqi: Int?): String = when {
    aqi == null -> "Unavailable"
    aqi <= 20 -> "Good"
    aqi <= 40 -> "Fair"
    aqi <= 60 -> "Moderate"
    aqi <= 80 -> "Poor"
    aqi <= 100 -> "Very Poor"
    else -> "Extremely Poor"
}

fun aqiAdvice(category: String): String = when (category) {
    "Good" -> "Air quality is good. Outdoor activities are suitable."
    "Fair" -> "Air quality is acceptable for most people."
    "Moderate" -> "Sensitive people should consider limiting prolonged outdoor exertion."
    "Poor" -> "Limit outdoor exposure, especially if you are sensitive."
    "Very Poor" -> "Avoid prolonged outdoor activities. Sensitive groups should stay indoors."
    "Extremely Poor" -> "Stay indoors when possible and avoid outdoor exertion."
    else -> "Air quality data is currently unavailable."
}
