package com.example.skywise.domain.repository

interface LocationRepository {
    suspend fun getCurrentLocation(): Result<Pair<Double, Double>>
}
