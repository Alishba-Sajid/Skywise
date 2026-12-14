package com.example.skywise.domain.model

enum class DryingSuitability {
    EXCELLENT,
    GOOD,
    POOR
}

data class LaundryRecommendation(
    val date: String,
    val suitability: DryingSuitability,
    val temperature: Double,
    val humidity: Int,
    val windSpeed: Double,
    val rainProbability: Int,
    val estimatedDryingHours: Double?,
    val advice: String
)
