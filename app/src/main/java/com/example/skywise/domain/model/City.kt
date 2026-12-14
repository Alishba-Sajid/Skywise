package com.example.skywise.domain.model

data class City(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val adminArea: String? = null,
    val timezone: String? = null
)
