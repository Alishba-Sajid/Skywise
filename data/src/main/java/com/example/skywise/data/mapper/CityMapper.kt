package com.example.skywise.data.mapper

import com.example.skywise.core.database.entity.SavedCityEntity
import com.example.skywise.data.remote.dto.GeocodingResultDto
import com.example.skywise.domain.model.City

fun GeocodingResultDto.toDomain(): City = City(
    name = name,
    country = country.orEmpty(),
    admin1 = admin1,
    latitude = latitude,
    longitude = longitude,
    timezone = timezone
)

fun SavedCityEntity.toDomain(): City = City(
    name = name,
    country = country,
    admin1 = admin1,
    latitude = latitude,
    longitude = longitude,
    timezone = timezone,
    isCurrentLocation = isCurrentLocation
)

fun City.toEntity(): SavedCityEntity = SavedCityEntity(
    key = key,
    name = name,
    country = country,
    admin1 = admin1,
    latitude = latitude,
    longitude = longitude,
    timezone = timezone,
    isCurrentLocation = isCurrentLocation
)
