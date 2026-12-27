package com.example.skywise.feature.trip

import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.DailyForecast
import com.example.skywise.domain.model.Trip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TripForecastSelectorTest {
    private val firstDay = LocalDate.of(2026, 12, 27)
    private val daily = List(7) { day(firstDay.plusDays(it.toLong())) }

    @Test
    fun showsOnlyTheDaysOfTheTrip() {
        val forecast = select("2026-12-29", "2026-12-30")
        assertEquals(listOf("2026-12-29", "2026-12-30"), forecast.days.map { it.date })
        assertNull(forecast.message)
    }

    @Test
    fun explainsPartlyCoveredTrips() {
        val forecast = select("2027-01-01", "2027-01-05")
        assertEquals(2, forecast.days.size)
        assertTrue(forecast.message!!.contains("2 of your 5 trip days"))
    }

    @Test
    fun explainsTripsOutsideTheForecast() {
        assertTrue(select("2027-02-01", "2027-02-05").message!!.contains("too early"))
        assertEquals("This trip has already ended.", select("2026-12-20", "2026-12-26").message)
    }

    @Test
    fun suggestsWhatToPack() {
        assertEquals(listOf("Pack warm clothes."), TripAdvice.suggest(listOf(day(firstDay))))
        val storm = day(firstDay).copy(minTemp = 20.0, weatherCode = 95)
        assertTrue(TripAdvice.suggest(listOf(storm)).single().startsWith("Severe weather"))
    }

    private fun select(start: String, end: String): TripForecast {
        val destination = City("Lahore", latitude = 31.5, longitude = 74.3)
        return TripForecastSelector.select(Trip(name = "Test", destination = destination, startDate = start, endDate = end), daily)
    }

    private fun day(date: LocalDate) = DailyForecast(date.toString(), 8.0, 20.0, 0, 0, 5.0, null, null, null)
}
