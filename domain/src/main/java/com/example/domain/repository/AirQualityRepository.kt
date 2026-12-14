package com.example.domain.repository

import com.example.domain.model.AirQualityInfo

interface AirQualityRepository {

    suspend fun getAirQuality(
        latitude: Double,
        longitude: Double
    ): AirQualityInfo
}
