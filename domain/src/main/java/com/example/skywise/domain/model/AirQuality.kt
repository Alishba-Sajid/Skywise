package com.example.skywise.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class AirQuality(
    val aqi: Int?,
    val pm25: Double?,
    val pm10: Double?,
    val ozone: Double?,
    val nitrogenDioxide: Double?,
    val sulphurDioxide: Double?,
    val carbonMonoxide: Double?,
    val category: String
)
