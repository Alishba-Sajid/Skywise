package com.example.skywise.domain.model

data class LaundryRecommendation(
    val status: String,
    val score: Int,
    val dryingTime: String,
    val bestWindow: String,
    val reasons: List<String>
)
