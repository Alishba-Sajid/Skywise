package com.example.skywise.feature.forecast

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.skywise.core.common.*
import com.example.skywise.domain.model.WeatherBundle
import com.example.skywise.domain.model.WeatherSettings
import com.example.skywise.ui.components.*
import com.example.skywise.ui.theme.SkywiseTheme

@Composable
fun ForecastScreen(
    weather: WeatherBundle?,
    settings: WeatherSettings,
    isLoading: Boolean,
    error: String?,
    onRetry: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(SkywiseTheme.extraColors.backgroundGradient)
            .padding(16.dp)
    ) {
        Text("Forecast", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        weather?.city?.displayName?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)) }
        Spacer(Modifier.height(12.dp))
        when {
            isLoading && weather == null -> LoadingBox()
            weather == null -> ErrorBox(error ?: "Forecast unavailable.", onRetry)
            else -> ForecastContent(weather, settings)
        }
    }
}

@Composable
private fun ForecastContent(bundle: WeatherBundle, settings: WeatherSettings) {
    val wide = LocalConfiguration.current.screenWidthDp >= 700
    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            SectionHeader("Next 24 Hours")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(end = 8.dp)) {
                items(bundle.hourly.take(24)) { h ->
                    SkyCard(modifier = Modifier.width(110.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text(h.time.hourLabel(), style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(6.dp))
                            Text(weatherEmoji(h.weatherCode, h.isDay), style = MaterialTheme.typography.headlineMedium)
                            Spacer(Modifier.height(6.dp))
                            Text(h.temperature.formatTemp(settings.temperatureUnit), fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text("💧 ${h.precipitationProbability ?: 0}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            h.windSpeed?.let { Text(it.formatWind(settings.windSpeedUnit), style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                }
            }
        }
        item { SectionHeader("7-Day Forecast") }
        items(bundle.daily.take(7)) { d ->
            SkyCard {
                if (wide) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(d.date.dayLabel(), fontWeight = FontWeight.SemiBold)
                            Text("${d.precipitationProbability ?: 0}% rain | ${d.windSpeed?.formatWind(settings.windSpeedUnit) ?: "--"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(weatherEmoji(d.weatherCode), style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.width(16.dp))
                        Text("${d.minTemp.formatTemp(settings.temperatureUnit)} / ${d.maxTemp.formatTemp(settings.temperatureUnit)}", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(d.date.dayLabel(), fontWeight = FontWeight.SemiBold)
                            Text("${d.precipitationProbability ?: 0}% rain | ${d.windSpeed?.formatWind(settings.windSpeedUnit) ?: "--"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(weatherEmoji(d.weatherCode), style = MaterialTheme.typography.headlineMedium)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("${d.minTemp.formatTemp(settings.temperatureUnit)} / ${d.maxTemp.formatTemp(settings.temperatureUnit)}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
