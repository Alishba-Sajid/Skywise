package com.example.skywise.data.mapper

import com.example.skywise.core.common.aqiCategory
import com.example.skywise.data.remote.dto.AirQualityResponse
import com.example.skywise.domain.model.AirQuality

fun AirQualityResponse.toDomain(): AirQuality {
    val c = current
    val aqi = c?.europeanAqi
    return AirQuality(
        aqi = aqi,
        pm25 = c?.pm25,
        pm10 = c?.pm10,
        ozone = c?.ozone,
        nitrogenDioxide = c?.nitrogenDioxide,
        sulphurDioxide = c?.sulphurDioxide,
        carbonMonoxide = c?.carbonMonoxide,
        category = aqiCategory(aqi)
    )
}
