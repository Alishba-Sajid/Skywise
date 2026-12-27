package com.example.skywise.core.common

import com.example.skywise.domain.model.*
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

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
        this.substringAfter("T").take(5)
    } catch (_: Exception) { this }
}

fun Long.formatFetchedTime(): String = try {
    LocalDateTime.ofInstant(Instant.ofEpochMilli(this), ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
} catch (_: Exception) {
    ""
}
