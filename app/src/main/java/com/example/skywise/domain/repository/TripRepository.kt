package com.example.skywise.domain.repository

import com.example.skywise.domain.model.Trip
import com.example.skywise.domain.model.TripWeatherDay
import kotlinx.coroutines.flow.Flow

interface TripRepository {

    fun getSavedTrips(): Flow<List<Trip>>

    suspend fun saveTrip(trip: Trip)

    suspend fun deleteTrip(trip: Trip)

    suspend fun getTripWeather(
        trip: Trip
    ): List<TripWeatherDay>
}
