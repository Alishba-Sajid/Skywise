package com.example.skywise.feature.airquality

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.skywise.core.common.aqiAdvice
import com.example.skywise.domain.model.AirQuality
import com.example.skywise.domain.model.City
import com.example.skywise.ui.components.*
import com.example.skywise.ui.theme.SkywiseTheme

@Composable
fun AirQualityScreen(
    city: City?,
    airQuality: AirQuality?,
    isLoading: Boolean
) {
    val wide = LocalConfiguration.current.screenWidthDp >= 700
    val columns = if (wide) 3 else 2
    Column(
        Modifier
            .fillMaxSize()
            .background(SkywiseTheme.extraColors.backgroundGradient)
            .padding(16.dp)
    ) {
        Text("Air Quality", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))
        city?.displayName?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)) }
        Spacer(Modifier.height(16.dp))
        when {
            isLoading && airQuality == null -> LoadingBox()
            airQuality == null -> {
                SkyCard {
                    Text("Air quality data unavailable", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text("The provider did not return air quality information for this location right now.", style = MaterialTheme.typography.bodyMedium)
                }
            }
            else -> {
                val pollutants = listOf(
                    "PM2.5" to airQuality.pm25,
                    "PM10" to airQuality.pm10,
                    "O3" to airQuality.ozone,
                    "NO2" to airQuality.nitrogenDioxide,
                    "SO2" to airQuality.sulphurDioxide,
                    "CO" to airQuality.carbonMonoxide
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item(span = { GridItemSpan(columns) }) {
                        SkyCard {
                            Text("European AQI", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(4.dp))
                            Text("${airQuality.aqi ?: "--"}", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(airQuality.category, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(12.dp))
                            Text(aqiAdvice(airQuality.category), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    item(span = { GridItemSpan(columns) }) { SectionHeader("Pollutants (ug/m3)") }
                    items(pollutants) { (label, value) ->
                        SkyCard {
                            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(4.dp))
                            Text(value?.let { "%.1f".format(it) } ?: "--", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
