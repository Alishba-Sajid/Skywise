package com.example.skywise.domain.repository

import com.example.skywise.domain.model.AirQualityInfo

interface AirQualityRepository {

    suspend fun getAirQuality(
        latitude: Double,
        longitude: Double
    ): AirQualityInfo
}
