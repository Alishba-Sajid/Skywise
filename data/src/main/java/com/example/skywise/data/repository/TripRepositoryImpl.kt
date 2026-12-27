package com.example.skywise.data.repository

import com.example.skywise.core.database.dao.TripDao
import com.example.skywise.core.database.entity.TripEntity
import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.Trip
import com.example.skywise.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TripRepositoryImpl(private val dao: TripDao) : TripRepository {
    override fun observeTrips(): Flow<List<Trip>> = dao.observeTrips().map { list ->
        list.map {
            Trip(
                id = it.id,
                name = it.name,
                destination = City(
                    name = it.destinationName,
                    country = it.destinationCountry,
                    admin1 = it.destinationAdmin1,
                    latitude = it.latitude,
                    longitude = it.longitude,
                    timezone = it.timezone
                ),
                startDate = it.startDate,
                endDate = it.endDate,
                notes = it.notes
            )
        }
    }

    override suspend fun saveTrip(trip: Trip) {
        dao.upsert(
            TripEntity(
                id = trip.id,
                name = trip.name,
                destinationName = trip.destination.name,
                destinationCountry = trip.destination.country,
                destinationAdmin1 = trip.destination.admin1,
                latitude = trip.destination.latitude,
                longitude = trip.destination.longitude,
                timezone = trip.destination.timezone,
                startDate = trip.startDate,
                endDate = trip.endDate,
                notes = trip.notes
            )
        )
    }

    override suspend fun deleteTrip(id: Long) = dao.delete(id)
}
