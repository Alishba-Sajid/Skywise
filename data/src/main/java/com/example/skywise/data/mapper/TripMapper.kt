package com.example.skywise.data.mapper

import com.example.skywise.core.database.entity.TripEntity
import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.Trip

fun TripEntity.toDomain(): Trip = Trip(
    id = id,
    name = name,
    destination = City(
        name = destinationName,
        country = destinationCountry,
        admin1 = destinationAdmin1,
        latitude = latitude,
        longitude = longitude,
        timezone = timezone
    ),
    startDate = startDate,
    endDate = endDate,
    notes = notes
)

fun Trip.toEntity(): TripEntity = TripEntity(
    id = id,
    name = name,
    destinationName = destination.name,
    destinationCountry = destination.country,
    destinationAdmin1 = destination.admin1,
    latitude = destination.latitude,
    longitude = destination.longitude,
    timezone = destination.timezone,
    startDate = startDate,
    endDate = endDate,
    notes = notes
)
