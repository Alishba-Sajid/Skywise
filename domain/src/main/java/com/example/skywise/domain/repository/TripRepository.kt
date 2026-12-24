package com.example.skywise.domain.repository

import com.example.skywise.domain.model.Trip
import kotlinx.coroutines.flow.Flow

interface TripRepository {
    fun observeTrips(): Flow<List<Trip>>
    suspend fun saveTrip(trip: Trip)
    suspend fun deleteTrip(id: Long)
}
