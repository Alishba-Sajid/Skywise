package com.example.skywise.core.network.api

import com.example.skywise.core.network.dto.GeocodingResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface GeocodingApiService {

    @GET("v1/search")
    suspend fun searchCities(
        @Query("name") cityName: String,

        @Query("count")
        count: Int = 10,

        @Query("language")
        language: String = "en",

        @Query("format")
        format: String = "json"
    ): GeocodingResponseDto
}
