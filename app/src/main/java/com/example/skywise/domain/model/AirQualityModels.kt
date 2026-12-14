package com.example.skywise.domain.model

data class AirQualityInfo(
    val aqi: Int,
    val pm2_5: Double,
    val pm10: Double,
    val carbonMonoxide: Double,
    val nitrogenDioxide: Double,
    val ozone: Double,
    val category: String
)
