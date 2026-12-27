package com.example.skywise.feature.laundry

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.skywise.domain.model.LaundryRecommendation
import com.example.skywise.domain.model.WeatherBundle
import com.example.skywise.domain.model.WeatherSettings
import com.example.skywise.ui.components.*
import com.example.skywise.ui.theme.SkywiseTheme

@Composable
fun LaundryScreen(
    weather: WeatherBundle?,
    settings: WeatherSettings,
    loadingMessage: String?
) {
    val wide = LocalConfiguration.current.screenWidthDp >= 700
    Column(
        Modifier
            .fillMaxSize()
            .background(SkywiseTheme.extraColors.backgroundGradient)
            .padding(16.dp)
    ) {
        Text("Laundry & Drying Predictor", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        weather?.city?.displayName?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)) }
        Spacer(Modifier.height(12.dp))
        if (weather == null) {
            LoadingBox(loadingMessage ?: "Waiting for weather data...")
        } else {
            val rec = LaundryCalculator.evaluate(weather, settings)
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    Modifier.fillMaxWidth().widthIn(max = 1040.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    item {
                        if (wide) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(Modifier.weight(1f)) { StatusCard(rec) }
                                Box(Modifier.weight(1f)) {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        DryingTimeCard(rec)
                                        BestWindowCard(rec)
                                    }
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                StatusCard(rec)
                                DryingTimeCard(rec)
                                BestWindowCard(rec)
                            }
                        }
                    }
                    item { SectionHeader("Weather Factors") }
                    items(rec.reasons) { reason ->
                        SkyCard { Text("- $reason", style = MaterialTheme.typography.bodyMedium) }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusCard(rec: LaundryRecommendation) {
    SkyCard {
        Text("Today's Laundry Status", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(6.dp))
        Text(rec.status, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(progress = { rec.score / 100f }, modifier = Modifier.fillMaxWidth())
        Text("Suitability ${rec.score}%", style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun DryingTimeCard(rec: LaundryRecommendation) {
    SkyCard {
        Text("Estimated Drying Time", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(6.dp))
        Text(rec.dryingHours, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun BestWindowCard(rec: LaundryRecommendation) {
    SkyCard {
        Text("Best Drying Window", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(6.dp))
        Text(rec.bestWindow, style = MaterialTheme.typography.bodyLarge)
    }
}
