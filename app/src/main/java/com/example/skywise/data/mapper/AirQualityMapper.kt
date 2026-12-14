package com.example.skywise.data.mapper

import com.example.skywise.data.remote.dto.AirQualityResponseDto
import com.example.skywise.domain.model.AirQualityInfo
import kotlin.math.roundToInt

fun AirQualityResponseDto.toDomain(): AirQualityInfo {

    val current = current

    val aqi = current.aqi.roundToInt()

    val category = when {
        aqi <= 20 -> "Good"
        aqi <= 40 -> "Fair"
        aqi <= 60 -> "Moderate"
        aqi <= 80 -> "Poor"
        aqi <= 100 -> "Very Poor"
        else -> "Extremely Poor"
    }

    return AirQualityInfo(
        aqi = aqi,
        pm2_5 = current.pm2_5,
        pm10 = current.pm10,
        carbonMonoxide = current.carbonMonoxide,
        nitrogenDioxide = current.nitrogenDioxide,
        ozone = current.ozone,
        category = category
    )
}
