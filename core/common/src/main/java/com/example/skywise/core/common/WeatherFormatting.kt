package com.example.skywise.core.common

import com.example.skywise.domain.model.TemperatureUnit
import com.example.skywise.domain.model.WindSpeedUnit
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

fun Double.formatTemp(unit: TemperatureUnit): String = "${toUnit(unit).roundToInt()}${unit.symbol}"

fun Double.formatDegrees(unit: TemperatureUnit): String = "${toUnit(unit).roundToInt()}°"

fun Double.formatWind(unit: WindSpeedUnit): String {
    val speed = when (unit) {
        WindSpeedUnit.KMH -> this
        WindSpeedUnit.MPH -> this / 1.609344
        WindSpeedUnit.MS -> this / 3.6
    }
    return "${speed.roundToInt()} ${unit.symbol}"
}

private fun Double.toUnit(unit: TemperatureUnit): Double = when (unit) {
    TemperatureUnit.CELSIUS -> this
    TemperatureUnit.FAHRENHEIT -> this * 9 / 5 + 32
}

fun String.toDateOrNull(): LocalDate? = runCatching { LocalDate.parse(this) }.getOrNull()

fun String.toDateTimeOrNull(): LocalDateTime? = runCatching { LocalDateTime.parse(this) }.getOrNull()

fun LocalDate.format(pattern: String): String = format(formatter(pattern))

fun LocalDateTime.format(pattern: String): String = format(formatter(pattern))

fun String.hourLabel(): String = toDateTimeOrNull()?.format("h a") ?: this

fun String.timeLabel(): String = toDateTimeOrNull()?.format("h:mm a") ?: this

fun String.shortDay(): String = toDateOrNull()?.format("EEE") ?: this

fun String.shortDate(): String = toDateOrNull()?.format("d MMM") ?: this

fun Long.formatFetchedTime(zone: ZoneId = ZoneId.systemDefault()): String {
    val fetched = LocalDateTime.ofInstant(Instant.ofEpochMilli(this), zone)
    val isToday = fetched.toLocalDate() == LocalDate.now(zone)
    return fetched.format(if (isToday) "h:mm a" else "d MMM, h:mm a")
}

private fun formatter(pattern: String) = DateTimeFormatter.ofPattern(pattern, Locale.getDefault())
