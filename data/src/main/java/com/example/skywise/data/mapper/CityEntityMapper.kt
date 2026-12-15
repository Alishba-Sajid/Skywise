package com.example.skywise.data.mapper

import com.example.skywise.core.database.entity.CityEntity
import com.example.domain.model.City

fun CityEntity.toDomain(): City {
    return City(
        name = name,
        country = country,
        latitude = latitude,
        longitude = longitude,
        adminArea = adminArea,
        timezone = timezone
    )
}

fun City.toEntity(): CityEntity {
    return CityEntity(
        name = name,
        country = country,
        latitude = latitude,
        longitude = longitude,
        adminArea = adminArea,
        timezone = timezone
    )
}
