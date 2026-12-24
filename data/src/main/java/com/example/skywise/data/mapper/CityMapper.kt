package com.example.skywise.data.mapper

import com.example.skywise.data.remote.dto.GeocodingResultDto
import com.example.skywise.domain.model.City

fun GeocodingResultDto.toDomain(): City = City(
    id = id,
    name = name,
    country = country.orEmpty(),
    admin1 = admin1,
    latitude = latitude,
    longitude = longitude,
    timezone = timezone
)
