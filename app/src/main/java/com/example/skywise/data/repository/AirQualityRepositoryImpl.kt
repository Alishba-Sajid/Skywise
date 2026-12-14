package com.example.skywise.data.repository

import com.example.skywise.data.mapper.toDomain
import com.example.skywise.data.remote.api.AirQualityApiService
import com.example.skywise.domain.model.AirQualityInfo
import com.example.skywise.domain.repository.AirQualityRepository

class AirQualityRepositoryImpl(
    private val airQualityApiService: AirQualityApiService
) : AirQualityRepository {

    override suspend fun getAirQuality(
        latitude: Double,
        longitude: Double
    ): AirQualityInfo {

        val response = airQualityApiService.getAirQuality(
            latitude = latitude,
            longitude = longitude
        )

        return response.toDomain()
    }
}
