package com.example.skywise.data.mapper

import com.example.skywise.core.common.aqiCategory
import com.example.skywise.data.remote.dto.AirQualityResponse
import com.example.skywise.domain.model.AirQuality

fun AirQualityResponse.toDomain(): AirQuality? = current?.let { dto ->
    AirQuality(
        aqi = dto.europeanAqi,
        pm25 = dto.pm25,
        pm10 = dto.pm10,
        ozone = dto.ozone,
        nitrogenDioxide = dto.nitrogenDioxide,
        sulphurDioxide = dto.sulphurDioxide,
        carbonMonoxide = dto.carbonMonoxide,
        category = aqiCategory(dto.europeanAqi)
    )
}
