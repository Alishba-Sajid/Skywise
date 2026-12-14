package com.example.skywise.domain.model

data class Trip(
    val id: Long = 0,
    val destination: City,
    val startDate: String,
    val endDate: String
)

data class TripWeatherDay(
    val date: String,
    val minTemperature: Double,
    val maxTemperature: Double,
    val rainProbability: Int,
    val weatherCode: Int,
    val outdoorSuitable: Boolean
)
