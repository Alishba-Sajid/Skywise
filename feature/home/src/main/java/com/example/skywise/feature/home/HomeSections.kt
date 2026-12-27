package com.example.skywise.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.skywise.core.common.aqiAdvice
import com.example.skywise.core.common.formatDegrees
import com.example.skywise.core.common.formatFetchedTime
import com.example.skywise.core.common.formatTemp
import com.example.skywise.core.common.formatWind
import com.example.skywise.core.common.greetingForHour
import com.example.skywise.core.common.hourLabel
import com.example.skywise.core.common.humidityLevel
import com.example.skywise.core.common.rainLevel
import com.example.skywise.core.common.shortDate
import com.example.skywise.core.common.shortDay
import com.example.skywise.core.common.timeLabel
import com.example.skywise.core.common.uvLevel
import com.example.skywise.core.common.weatherDescription
import com.example.skywise.core.common.windLevel
import com.example.skywise.domain.model.AirQuality
import com.example.skywise.domain.model.CurrentWeather
import com.example.skywise.domain.model.WeatherBundle
import com.example.skywise.domain.model.WeatherSettings
import com.example.skywise.ui.components.DailyRow
import com.example.skywise.ui.components.HourlyItem
import com.example.skywise.ui.components.Info
import com.example.skywise.ui.components.InfoGrid
import com.example.skywise.ui.components.SectionHeader
import com.example.skywise.ui.components.SkyCard
import com.example.skywise.ui.components.WeatherIllustration
import com.example.skywise.ui.theme.Dimens
import com.example.skywise.ui.theme.SkywiseTheme
import com.example.skywise.ui.theme.WindowWidth
import com.example.skywise.ui.theme.windowWidth
import kotlinx.coroutines.delay
import java.time.LocalTime
import kotlin.time.Duration.Companion.minutes

private const val HOURS_IN_PREVIEW = 12

@Composable
internal fun HomeHeader(
    state: HomeUiState,
    onChooseCity: () -> Unit,
    onOpenCities: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 4.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = currentGreeting(),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            LocationButton(state, onChooseCity)
        }
        IconButton(onClick = onOpenCities) { Icon(Icons.Rounded.BookmarkBorder, contentDescription = "Saved cities") }
        IconButton(onClick = onOpenSettings) { Icon(Icons.Rounded.Settings, contentDescription = "Settings") }
    }
}

/** Shows the city and how it was chosen. Tapping it opens the city search. */
@Composable
private fun LocationButton(state: HomeUiState, onClick: () -> Unit) {
    val isDetected = state.city?.isCurrentLocation == true
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClickLabel = "Change city", onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = if (isDetected) Icons.Rounded.MyLocation else Icons.Rounded.LocationOn,
            contentDescription = if (isDetected) "Current location" else "Chosen city",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = state.city?.shortName ?: if (state.isLoading) "Finding your location..." else "Choose a city",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        Icon(
            imageVector = Icons.Rounded.ExpandMore,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

/** Follows the device clock, so the greeting changes while the app stays open. */
@Composable
private fun currentGreeting(): String {
    val hour by produceState(LocalTime.now().hour) {
        while (true) {
            delay(1.minutes)
            value = LocalTime.now().hour
        }
    }
    return greetingForHour(hour)
}

@Composable
internal fun CurrentWeatherCard(weather: WeatherBundle, settings: WeatherSettings) {
    val current = weather.current
    val today = weather.daily.firstOrNull()
    val textColor = SkywiseTheme.extraColors.heroOnText
    val unit = settings.temperatureUnit
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(SkywiseTheme.extraColors.heroGradient)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(current.temperature.formatDegrees(unit), style = MaterialTheme.typography.displayLarge, color = textColor)
                Text(weatherDescription(current.weatherCode), style = MaterialTheme.typography.titleLarge, color = textColor)
                Text(
                    text = "Feels like ${current.apparentTemperature.formatTemp(unit)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor
                )
            }
            WeatherIllustration(current.weatherCode, current.isDay, Modifier.size(144.dp))
        }
        // Moves the update time to its own line when the text is too large for one line.
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            today?.let {
                Text(
                    text = "High ${it.maxTemp.formatDegrees(unit)}   Low ${it.minTemp.formatDegrees(unit)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = textColor
                )
            }
            Text(
                text = "Updated ${weather.fetchedAt.formatFetchedTime()}",
                style = MaterialTheme.typography.bodySmall,
                color = textColor
            )
        }
    }
}

@Composable
internal fun WeatherHighlights(current: CurrentWeather, settings: WeatherSettings) {
    Column {
        SectionHeader("Highlights")
        InfoGrid(
            items = highlights(current, settings),
            maxColumns = if (windowWidth() == WindowWidth.MEDIUM) 3 else 2
        )
    }
}

private fun highlights(current: CurrentWeather, settings: WeatherSettings): List<Info> {
    val rainChance = current.precipitationProbability
    return listOf(
        Info(
            label = "Temperature",
            value = current.temperature.formatTemp(settings.temperatureUnit),
            detail = "Feels like ${current.apparentTemperature.formatTemp(settings.temperatureUnit)}",
            icon = Icons.Rounded.Thermostat
        ),
        Info("Humidity", "${current.humidity}%", humidityLevel(current.humidity), Icons.Rounded.WaterDrop),
        Info("Wind", current.windSpeed.formatWind(settings.windSpeedUnit), windLevel(current.windSpeed), Icons.Rounded.Air),
        Info(
            label = "UV index",
            value = current.uvIndex?.let { "%.0f".format(it) } ?: "--",
            detail = current.uvIndex?.let(::uvLevel),
            icon = Icons.Rounded.WbSunny
        ),
        Info("Rain chance", rainChance?.let { "$it%" } ?: "--", rainChance?.let(::rainLevel), Icons.Rounded.Umbrella),
        Info(
            label = "Sunrise",
            value = current.sunrise?.timeLabel() ?: "--",
            detail = current.sunset?.let { "Sunset ${it.timeLabel()}" },
            icon = Icons.Rounded.WbTwilight
        )
    )
}

@Composable
internal fun HourlyPreview(weather: WeatherBundle, settings: WeatherSettings, onOpen: () -> Unit) {
    Column {
        SectionHeader("Next hours", "See forecast", onOpen)
        SkyCard {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                items(weather.hourly.take(HOURS_IN_PREVIEW), key = { it.time }) { hour ->
                    HourlyItem(
                        time = hour.time.hourLabel(),
                        weatherCode = hour.weatherCode,
                        isDay = hour.isDay,
                        temperature = hour.temperature.formatDegrees(settings.temperatureUnit),
                        rainChance = hour.precipitationProbability
                    )
                }
            }
        }
    }
}

@Composable
internal fun DailyPreview(weather: WeatherBundle, settings: WeatherSettings, onOpen: () -> Unit) {
    if (weather.daily.isEmpty()) return
    val weekRange = weather.daily.minOf { it.minTemp }..weather.daily.maxOf { it.maxTemp }
    Column {
        SectionHeader("Next 7 days", "See forecast", onOpen)
        SkyCard {
            weather.daily.forEachIndexed { index, day ->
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
            }
        }
    }
}

@Composable
internal fun AirQualityPreview(airQuality: AirQuality?, onOpen: () -> Unit) {
    Column {
        SectionHeader("Air quality", "Details", onOpen)
        SkyCard {
            if (airQuality?.aqi == null) {
                Text("Air quality is not available for this place right now.", style = MaterialTheme.typography.bodyMedium)
            } else {
                Text("${airQuality.aqi} - ${airQuality.category}", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = aqiAdvice(airQuality.category),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
