package com.example.skywise.core.network.api

import com.example.skywise.core.network.dto.AirQualityResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface AirQualityApiService {

    @GET("v1/air-quality")
    suspend fun getAirQuality(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,

        @Query("current")
        current: String = "european_aqi,pm2_5,pm10,carbon_monoxide,nitrogen_dioxide,ozone",

        @Query("timezone")
        timezone: String = "auto"
    ): AirQualityResponseDto
}
