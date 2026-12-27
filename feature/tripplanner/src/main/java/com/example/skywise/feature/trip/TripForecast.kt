package com.example.skywise.feature.trip

import com.example.skywise.core.common.toDateOrNull
import com.example.skywise.domain.model.DailyForecast
import com.example.skywise.domain.model.Trip
import java.time.temporal.ChronoUnit

data class TripForecast(
    val days: List<DailyForecast>,
    val message: String?
)

internal object TripForecastSelector {
    fun select(trip: Trip, daily: List<DailyForecast>): TripForecast {
        val start = trip.startDate.toDateOrNull()
        val end = trip.endDate.toDateOrNull()
        if (start == null || end == null) return TripForecast(emptyList(), "This trip's dates could not be read.")

        val dated = daily.mapNotNull { day -> day.date.toDateOrNull()?.let { it to day } }.sortedBy { it.first }
        if (dated.isEmpty()) return TripForecast(emptyList(), "The forecast is not available right now.")

        val firstForecast = dated.first().first
        val lastForecast = dated.last().first
        val days = dated.filter { (date, _) -> !date.isBefore(start) && !date.isAfter(end) }.map { it.second }

        val message = when {
            end.isBefore(firstForecast) -> "This trip has already ended."
            start.isAfter(lastForecast) -> "It is too early for a forecast. Weather can only be predicted up to ${dated.size} days ahead, so check again closer to departure."
            end.isAfter(lastForecast) -> {
                val tripDays = ChronoUnit.DAYS.between(start, end) + 1
                "The forecast covers ${days.size} of your $tripDays trip days so far. Check again later for the rest."
            }
            else -> null
        }
        return TripForecast(days, message)
    }
}
