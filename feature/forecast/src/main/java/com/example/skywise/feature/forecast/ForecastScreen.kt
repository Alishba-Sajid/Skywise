package com.example.skywise.feature.forecast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.skywise.core.common.formatDegrees
import com.example.skywise.core.common.formatFetchedTime
import com.example.skywise.core.common.formatWind
import com.example.skywise.core.common.hourLabel
import com.example.skywise.core.common.shortDate
import com.example.skywise.core.common.shortDay
import com.example.skywise.core.common.timeLabel
import com.example.skywise.core.common.uvLevel
import com.example.skywise.core.common.weatherDescription
import com.example.skywise.domain.model.DailyForecast
import com.example.skywise.domain.model.WeatherBundle
import com.example.skywise.domain.model.WeatherSettings
import com.example.skywise.ui.components.DailyRow
import com.example.skywise.ui.components.ErrorBox
import com.example.skywise.ui.components.HourlyItem
import com.example.skywise.ui.components.LoadingBox
import com.example.skywise.ui.components.SectionHeader
import com.example.skywise.ui.components.SkyCard
import com.example.skywise.ui.components.SkyScreen
import com.example.skywise.ui.components.StatusBanner
import com.example.skywise.ui.theme.Dimens

private const val HOURS_SHOWN = 24

@Composable
fun ForecastScreen(
    weather: WeatherBundle?,
    settings: WeatherSettings,
    isLoading: Boolean,
    isOffline: Boolean,
    error: String?,
    onRetry: () -> Unit
) {
    SkyScreen(title = "Forecast", subtitle = weather?.city?.shortName) {
        when {
            weather != null -> ForecastContent(weather, settings, isOffline)
            isLoading -> LoadingBox()
            else -> ErrorBox(error ?: "Choose a city on Home to see its forecast.", onRetry)
        }
    }
}

@Composable
private fun ForecastContent(weather: WeatherBundle, settings: WeatherSettings, isOffline: Boolean) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(Dimens.SectionSpacing),
        contentPadding = PaddingValues(
            start = Dimens.ScreenPadding,
            end = Dimens.ScreenPadding,
            bottom = Dimens.SectionSpacing
        )
    ) {
        if (isOffline) {
            item { StatusBanner("Showing saved weather from ${weather.fetchedAt.formatFetchedTime()}.") }
        }
        item { Insights(ForecastInsights.describe(weather.daily, settings)) }
        item { HourlyForecast(weather, settings) }
        item { DailyForecast(weather.daily, settings) }
    }
}

@Composable
private fun Insights(sentences: List<String>) {
    SkyCard {
        Text("What to expect", style = MaterialTheme.typography.titleMedium)
        sentences.forEach {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun HourlyForecast(weather: WeatherBundle, settings: WeatherSettings) {
    Column {
        SectionHeader("Next 24 hours")
        SkyCard {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                items(weather.hourly.take(HOURS_SHOWN), key = { it.time }) { hour ->
                    HourlyItem(
                        time = hour.time.hourLabel(),
                        weatherCode = hour.weatherCode,
                        isDay = hour.isDay,
                        temperature = hour.temperature.formatDegrees(settings.temperatureUnit),
                        rainChance = hour.precipitationProbability,
                        wind = hour.windSpeed?.formatWind(settings.windSpeedUnit)
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyForecast(daily: List<DailyForecast>, settings: WeatherSettings) {
    if (daily.isEmpty()) return
    val weekRange = daily.minOf { it.minTemp }..daily.maxOf { it.maxTemp }
    var openDate by rememberSaveable { mutableStateOf<String?>(null) }
    Column {
        SectionHeader("Next 7 days")
        SkyCard {
            Text(
                text = "Tap a day for details.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            daily.forEachIndexed { index, day ->
                val isOpen = openDate == day.date
                Column(
                    Modifier.clickable(onClickLabel = if (isOpen) "Hide details" else "Show details") {
                        openDate = if (isOpen) null else day.date
                    }
                ) {
                    DailyRow(
                        day = if (index == 0) "Today" else day.date.shortDay(),
                        date = day.date.shortDate(),
                        weatherCode = day.weatherCode,
                        rainChance = day.precipitationProbability,
                        minLabel = day.minTemp.formatDegrees(settings.temperatureUnit),
                        maxLabel = day.maxTemp.formatDegrees(settings.temperatureUnit),
                        range = day.minTemp..day.maxTemp,
                        weekRange = weekRange
                    )
                    AnimatedVisibility(isOpen) { DayDetails(day, settings) }
                }
            }
        }
    }
}

@Composable
private fun DayDetails(day: DailyForecast, settings: WeatherSettings) {
    Column(Modifier.padding(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        DetailRow("Conditions", weatherDescription(day.weatherCode))
        day.windSpeed?.let { DetailRow("Wind up to", it.formatWind(settings.windSpeedUnit)) }
        day.uvIndexMax?.let { DetailRow("Highest UV", "${"%.0f".format(it)}, ${uvLevel(it).lowercase()}") }
        day.sunrise?.let { DetailRow("Sunrise", it.timeLabel()) }
        day.sunset?.let { DetailRow("Sunset", it.timeLabel()) }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
