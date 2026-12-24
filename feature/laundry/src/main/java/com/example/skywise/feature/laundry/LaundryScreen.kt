package com.example.skywise.feature.laundry

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.skywise.core.common.*
import com.example.skywise.domain.model.LaundryRecommendation
import com.example.skywise.domain.model.WeatherBundle
import com.example.skywise.domain.model.WeatherSettings

import com.example.skywise.ui.components.*

object LaundryCalculator {
    fun evaluate(bundle: WeatherBundle, settings: WeatherSettings): LaundryRecommendation {
        val today = bundle.daily.firstOrNull()
        val hourly = bundle.hourly
        val candidates = hourly.take(12).mapIndexed { index, h ->
            val next = hourly.getOrNull(index + 2) ?: h
            val avgRain = listOfNotNull(h.precipitationProbability, next.precipitationProbability).average()
            val score = dryingScore(h.temperature, h.precipitationProbability ?: 0, h.windSpeed ?: 0.0, isDay = h.isDay)
            Triple("${h.time.hourLabel()} – ${next.time.hourLabel()}", score, avgRain)
        }
        val best = candidates.maxByOrNull { it.second }
        val current = hourly.firstOrNull()
        val rain = maxOf(current?.precipitationProbability ?: 0, today?.precipitationProbability ?: 0)
        val humidity = bundle.current.humidity
        val wind = bundle.current.windSpeed
        val temp = bundle.current.temperature
        val score = dryingScore(temp, rain, wind, bundle.current.isDay)

        val status = when {
            score >= 78 -> "Excellent time for laundry"
            score >= 60 -> "Good time for laundry"
            score >= 42 -> "Average drying conditions"
            score >= 25 -> "Poor drying conditions"
            else -> "Laundry not recommended"
        }
        val dryingHours = when {
            score >= 78 -> "1 – 2 hours"
            score >= 60 -> "2 – 3 hours"
            score >= 42 -> "3 – 5 hours"
            score >= 25 -> "5 – 8 hours"
            else -> "Over 8 hours / not suitable"
        }
        val reasons = mutableListOf<String>()
        if (rain >= 50) reasons.add("Rain probability is high ($rain%). Outdoor drying should be avoided.")
        else if (rain >= 20) reasons.add("Some chance of rain ($rain%). Keep an eye on the sky.")
        else reasons.add("Low chance of rain right now.")
        if (humidity >= 75) reasons.add("High humidity ($humidity%) will slow drying.")
        else if (humidity <= 50) reasons.add("Comfortable humidity ($humidity%) supports drying.")
        if (wind >= 12) reasons.add("Wind conditions will help drying.")
        if (temp < 12) reasons.add("Cool temperatures may slow drying.")
        if (!bundle.current.isDay) reasons.add("Limited daylight; drying is slower after sunset.")

        return LaundryRecommendation(
            status = status,
            score = score,
            dryingHours = "Approx. $dryingHours (depends on fabric and sunlight)",
            bestWindow = best?.first ?: "Late morning to early afternoon",
            reasons = reasons
        )
    }

    private fun dryingScore(temp: Double, rain: Int, wind: Double, isDay: Boolean): Int {
        var score = 50
        score += when {
            temp >= 22 -> 20
            temp >= 16 -> 12
            temp >= 10 -> 2
            else -> -10
        }
        score -= when {
            rain >= 70 -> 45
            rain >= 40 -> 28
            rain >= 15 -> 12
            else -> 0
        }
        score += when {
            wind >= 10 -> 10
            wind >= 4 -> 5
            else -> 0
        }
        if (!isDay) score -= 12
        return score.coerceIn(0, 100)
    }
}

@Composable
fun LaundryScreen(
    weather: WeatherBundle?,
    settings: WeatherSettings,
    loadingMessage: String?
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Laundry & Drying Predictor", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        weather?.city?.displayName?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        Spacer(Modifier.height(12.dp))
        if (weather == null) {
            LoadingBox(loadingMessage ?: "Waiting for weather data...")
        } else {
            val rec = LaundryCalculator.evaluate(weather, settings)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    SkyCard {
                        Text("Today's Laundry Status", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        Text(rec.status, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(progress = { rec.score / 100f }, modifier = Modifier.fillMaxWidth())
                        Text("Suitability ${rec.score}%", style = MaterialTheme.typography.labelSmall)
                    }
                }
                item {
                    SkyCard {
                        Text("Estimated Drying Time", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        Text(rec.dryingHours, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                item {
                    SkyCard {
                        Text("Best Drying Window", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        Text(rec.bestWindow, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                item { SectionHeader("Weather Factors") }
                items(rec.reasons) { reason ->
                    SkyCard { Text("• $reason", style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }
    }
}
