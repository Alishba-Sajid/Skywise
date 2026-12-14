package com.example.skywise.data.mapper

import com.example.skywise.data.local.entity.TripEntity
import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.Trip

fun TripEntity.toDomain(): Trip {
    return Trip(
        id = id,
        destination = City(
            name = destinationName,
            country = country,
            latitude = latitude,
            longitude = longitude,
            adminArea = adminArea,
            timezone = timezone
        ),
        startDate = startDate,
        endDate = endDate
    )
}

fun Trip.toEntity(): TripEntity {
    return TripEntity(
        id = id,
        destinationName = destination.name,
        country = destination.country,
        latitude = destination.latitude,
        longitude = destination.longitude,
        adminArea = destination.adminArea,
        timezone = destination.timezone,
        startDate = startDate,
        endDate = endDate
    )
}
