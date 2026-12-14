package com.example.skywise.data.mapper

import com.example.skywise.core.network.dto.CityResultDto
import com.example.skywise.core.network.dto.GeocodingResponseDto
import com.example.domain.model.City

fun CityResultDto.toDomain(): City {
    return City(
        name = name,
        country = country.orEmpty(),
        latitude = latitude,
        longitude = longitude,
        adminArea = admin1,
        timezone = timezone
    )
}

fun GeocodingResponseDto.toDomain(): List<City> {
    return results.map { city ->
        city.toDomain()
    }
}
