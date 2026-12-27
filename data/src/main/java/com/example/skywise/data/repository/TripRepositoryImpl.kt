package com.example.skywise.data.repository

import com.example.skywise.core.database.dao.TripDao
import com.example.skywise.data.mapper.toDomain
import com.example.skywise.data.mapper.toEntity
import com.example.skywise.domain.model.Trip
import com.example.skywise.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TripRepositoryImpl(private val dao: TripDao) : TripRepository {

    override fun observeTrips(): Flow<List<Trip>> =
        dao.observeTrips().map { trips -> trips.map { it.toDomain() } }

    override suspend fun saveTrip(trip: Trip) = dao.upsert(trip.toEntity())

    override suspend fun deleteTrip(id: Long) = dao.delete(id)
}
