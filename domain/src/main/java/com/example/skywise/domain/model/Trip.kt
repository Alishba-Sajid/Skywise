package com.example.skywise.domain.model

data class Trip(
    val id: Long = 0,
    val name: String,
    val destination: City,
    val startDate: String,
    val endDate: String,
    val notes: String? = null
)

data class LaundryRecommendation(
    val status: String,
    val score: Int,
    val dryingHours: String,
    val bestWindow: String,
    val reasons: List<String>
)
