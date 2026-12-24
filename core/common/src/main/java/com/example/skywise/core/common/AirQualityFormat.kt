package com.example.skywise.core.common

fun aqiCategory(aqi: Int?): String = when {
    aqi == null -> "Unavailable"
    aqi <= 20 -> "Good"
    aqi <= 40 -> "Fair"
    aqi <= 60 -> "Moderate"
    aqi <= 80 -> "Poor"
    aqi <= 100 -> "Very Poor"
    else -> "Extremely Poor"
}

fun aqiAdvice(category: String): String = when (category) {
    "Good" -> "Air quality is good. Outdoor activities are suitable."
    "Fair" -> "Air quality is acceptable for most people."
    "Moderate" -> "Sensitive people should consider limiting prolonged outdoor exertion."
    "Poor" -> "Limit outdoor exposure, especially if you are sensitive."
    "Very Poor" -> "Avoid prolonged outdoor activities. Sensitive groups should stay indoors."
    "Extremely Poor" -> "Stay indoors when possible and avoid outdoor exertion."
    else -> "Air quality data is currently unavailable."
}
