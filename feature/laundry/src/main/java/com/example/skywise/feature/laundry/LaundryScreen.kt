package com.example.skywise.feature.laundry

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.skywise.core.common.formatFetchedTime
import com.example.skywise.core.common.formatTemp
import com.example.skywise.core.common.formatWind
import com.example.skywise.core.common.humidityLevel
import com.example.skywise.core.common.rainLevel
import com.example.skywise.core.common.timeLabel
import com.example.skywise.core.common.windLevel
import com.example.skywise.domain.model.LaundryRecommendation
import com.example.skywise.domain.model.WeatherBundle
import com.example.skywise.domain.model.WeatherSettings
import com.example.skywise.ui.components.ErrorBox
import com.example.skywise.ui.components.Info
import com.example.skywise.ui.components.InfoChip
import com.example.skywise.ui.components.InfoGrid
import com.example.skywise.ui.components.LoadingBox
import com.example.skywise.ui.components.SectionHeader
import com.example.skywise.ui.components.SkyCard
import com.example.skywise.ui.components.SkyScreen
import com.example.skywise.ui.components.StatusBanner
import com.example.skywise.ui.theme.Dimens
import com.example.skywise.ui.theme.WindowWidth
import com.example.skywise.ui.theme.windowWidth

@Composable
fun LaundryScreen(
    weather: WeatherBundle?,
    settings: WeatherSettings,
    isLoading: Boolean,
    isOffline: Boolean,
    error: String?,
    onRetry: () -> Unit
) {
    SkyScreen(title = "Laundry", subtitle = weather?.city?.shortName) {
        when {
            weather != null -> LaundryContent(weather, settings, isOffline)
            isLoading -> LoadingBox()
            else -> ErrorBox(error ?: "Choose a city on Home to see drying conditions.", onRetry)
        }
    }
}

@Composable
private fun LaundryContent(weather: WeatherBundle, settings: WeatherSettings, isOffline: Boolean) {
    val recommendation = remember(weather) { LaundryCalculator.evaluate(weather) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.ScreenPadding)
            .padding(bottom = Dimens.SectionSpacing),
        verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing)
    ) {
        if (isOffline) StatusBanner("Based on saved weather from ${weather.fetchedAt.formatFetchedTime()}.")
        StatusCard(recommendation)
        InfoChip(Info("Best time", recommendation.bestWindow, icon = Icons.Rounded.Schedule))
        InfoChip(
            Info(
                label = "Drying time",
                value = recommendation.dryingTime,
                detail = "An estimate. Thick fabric and shade take longer.",
                icon = Icons.Rounded.Timer
            )
        )
        SectionHeader("Weather now")
        InfoGrid(
            items = weatherFactors(weather, settings),
            maxColumns = if (windowWidth() == WindowWidth.COMPACT) 2 else 3
        )
        SectionHeader("Advice")
        SkyCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                recommendation.reasons.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
            }
        }
    }
}

@Composable
private fun StatusCard(recommendation: LaundryRecommendation) {
    SkyCard {
        Text(
            text = "Today",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(recommendation.status, style = MaterialTheme.typography.headlineSmall)
        LinearProgressIndicator(
            progress = { recommendation.score / 100f },
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
        )
        Text(
            text = "Drying score ${recommendation.score} out of 100",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun weatherFactors(weather: WeatherBundle, settings: WeatherSettings): List<Info> {
    val current = weather.current
    val rainChance = current.precipitationProbability
    val cloudCover = weather.hourly.firstOrNull()?.cloudCover
    return listOf(
        Info("Temperature", current.temperature.formatTemp(settings.temperatureUnit), icon = Icons.Rounded.Thermostat),
        Info("Humidity", "${current.humidity}%", humidityLevel(current.humidity), Icons.Rounded.WaterDrop),
        Info("Rain chance", rainChance?.let { "$it%" } ?: "--", rainChance?.let(::rainLevel), Icons.Rounded.Umbrella),
        Info("Wind", current.windSpeed.formatWind(settings.windSpeedUnit), windLevel(current.windSpeed), Icons.Rounded.Air),
        Info("Clouds", cloudCover?.let { "$it%" } ?: "--", "of the sky covered", Icons.Rounded.Cloud),
        Info(
            label = "Daylight",
            value = if (current.isDay) "Yes" else "No",
            detail = current.sunset?.let { "Sunset ${it.timeLabel()}" },
            icon = Icons.Rounded.WbTwilight
        )
    )
}
