package com.example.skywise.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AirQualityResponseDto(
    val current: AirQualityCurrentDto
)

@Serializable
data class AirQualityCurrentDto(
    val time: String,

    @SerialName("european_aqi")
    val aqi: Double,

    @SerialName("pm2_5")
    val pm2_5: Double,

    val pm10: Double,

    @SerialName("carbon_monoxide")
    val carbonMonoxide: Double,

    @SerialName("nitrogen_dioxide")
    val nitrogenDioxide: Double,

    val ozone: Double
)
