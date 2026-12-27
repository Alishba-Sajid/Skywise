package com.example.skywise.feature.laundry

import com.example.skywise.core.common.format
import com.example.skywise.core.common.toDateTimeOrNull
import com.example.skywise.domain.model.HourlyForecast
import com.example.skywise.domain.model.LaundryRecommendation
import com.example.skywise.domain.model.WeatherBundle
import java.time.LocalDateTime
import kotlin.math.roundToInt

object LaundryCalculator {
    private const val WINDOW_HOURS = 3
    private const val HOURS_AHEAD = 24
    private const val POOR_SCORE = 25

    private data class Window(val start: LocalDateTime, val end: LocalDateTime, val score: Int)

    private data class Hour(val time: LocalDateTime, val forecast: HourlyForecast)

    fun evaluate(weather: WeatherBundle): LaundryRecommendation {
        val hours = weather.hourly.take(HOURS_AHEAD).mapNotNull { hour ->
            hour.time.toDateTimeOrNull()?.let { Hour(it, hour) }
        }
        val now = hours.firstOrNull()
        val today = now?.time?.toLocalDate()
        val daylight = hours.filter { it.forecast.isDay }
        val bestToday = bestWindow(daylight.filter { it.time.toLocalDate() == today })
        val best = bestWindow(daylight)
        val score = bestToday?.score ?: now?.let { dryingScore(it.forecast) } ?: 0

        return LaundryRecommendation(
            status = status(score),
            score = score,
            dryingTime = dryingTime(score),
            bestWindow = best?.takeIf { it.score >= POOR_SCORE }?.let { describe(it, isToday = it.start.toLocalDate() == today) }
                ?: "No good time for outdoor drying in the next 24 hours",
            reasons = reasons(weather, isDaylightLeft = bestToday != null)
        )
    }

    private fun bestWindow(hours: List<Hour>): Window? =
        hours.windowed(WINDOW_HOURS, partialWindows = true)
            .filter { window -> window.zipWithNext().all { (a, b) -> a.time.plusHours(1) == b.time } }
            .filter { it.size == WINDOW_HOURS || hours.size < WINDOW_HOURS }
            .map { window ->
                Window(
                    start = window.first().time,
                    end = window.last().time.plusHours(1),
                    score = window.map { dryingScore(it.forecast) }.average().roundToInt()
                )
            }
            .maxByOrNull { it.score }

    private fun describe(window: Window, isToday: Boolean): String {
        val day = if (isToday) "Today" else "Tomorrow"
        return "$day, ${window.start.format("h a")} to ${window.end.format("h a")}"
    }

    private fun status(score: Int): String = when {
        score >= 78 -> "Excellent time for laundry"
        score >= 60 -> "Good time for laundry"
        score >= 42 -> "Average drying conditions"
        score >= POOR_SCORE -> "Poor drying conditions"
        else -> "Laundry not recommended"
    }

    private fun dryingTime(score: Int): String = when {
        score >= 78 -> "About 1 to 2 hours"
        score >= 60 -> "About 2 to 3 hours"
        score >= 42 -> "About 3 to 5 hours"
        score >= POOR_SCORE -> "About 5 to 8 hours"
        else -> "More than 8 hours"
    }

    private fun dryingScore(hour: HourlyForecast): Int {
        val temperature = when {
            hour.temperature >= 28 -> 22
            hour.temperature >= 22 -> 18
            hour.temperature >= 16 -> 10
            hour.temperature >= 10 -> 0
            else -> -12
        }
        val rain = when (hour.precipitationProbability ?: 0) {
            in 70..100 -> -65
            in 40..69 -> -30
            in 20..39 -> -12
            else -> 0
        }
        val humidity = when (hour.humidity) {
            null -> 0
            in 0..45 -> 12
            in 46..60 -> 5
            in 61..75 -> -5
            else -> -15
        }
        val windSpeed = hour.windSpeed ?: 0.0
        val wind = when {
            windSpeed >= 40 -> -10
            windSpeed >= 12 -> 12
            windSpeed >= 5 -> 6
            else -> 0
        }
        val clouds = when (hour.cloudCover) {
            null -> 0
            in 0..25 -> 8
            in 26..79 -> 0
            else -> -6
        }
        val daylight = if (hour.isDay) 0 else -20
        return (50 + temperature + rain + humidity + wind + clouds + daylight).coerceIn(0, 100)
    }

    private fun reasons(weather: WeatherBundle, isDaylightLeft: Boolean): List<String> {
        val current = weather.current
        val rain = maxOf(
            current.precipitationProbability ?: 0,
            weather.daily.firstOrNull()?.precipitationProbability ?: 0
        )
        return buildList {
            add(
                when {
                    rain >= 50 -> "Rain is likely today. Avoid drying clothes outdoors."
                    rain >= 20 -> "There is some chance of rain today. Keep an eye on the sky."
                    else -> "Rain is unlikely today."
                }
            )
            if (current.humidity >= 75) add("The air is humid, so clothes will dry slowly.")
            if (current.humidity <= 50) add("The air is dry, which helps clothes dry.")
            if (current.windSpeed >= 40) add("The wind is strong. Secure clothes well or dry them indoors.")
            else if (current.windSpeed >= 12) add("The wind will help clothes dry.")
            if (current.temperature < 12) add("It is cool, so drying will take longer.")
            if (!isDaylightLeft) add("There is no daylight left today, so drying will be slow.")
        }
    }
}
