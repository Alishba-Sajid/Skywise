package com.example.skywise.feature.airquality

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.skywise.core.common.aqiAdvice
import com.example.skywise.core.common.formatFetchedTime
import com.example.skywise.domain.model.AirQuality
import com.example.skywise.domain.model.WeatherBundle
import com.example.skywise.ui.components.ErrorBox
import com.example.skywise.ui.components.Info
import com.example.skywise.ui.components.InfoGrid
import com.example.skywise.ui.components.LoadingBox
import com.example.skywise.ui.components.MessageAction
import com.example.skywise.ui.components.MessageBox
import com.example.skywise.ui.components.SectionHeader
import com.example.skywise.ui.components.SkyCard
import com.example.skywise.ui.components.SkyScreen
import com.example.skywise.ui.components.StatusBanner
import com.example.skywise.ui.theme.Danger
import com.example.skywise.ui.theme.Dimens
import com.example.skywise.ui.theme.Good
import com.example.skywise.ui.theme.SunIcon
import com.example.skywise.ui.theme.WindowWidth
import com.example.skywise.ui.theme.windowWidth

private const val WORST_AQI = 100f

@Composable
fun AirQualityScreen(
    weather: WeatherBundle?,
    isLoading: Boolean,
    isOffline: Boolean,
    error: String?,
    onRetry: () -> Unit
) {
    SkyScreen(title = "Air quality", subtitle = weather?.city?.shortName) {
        val airQuality = weather?.airQuality
        when {
            airQuality != null -> AirQualityContent(airQuality, weather.fetchedAt.takeIf { isOffline })
            weather != null -> MessageBox(
                icon = Icons.Rounded.Air,
                title = "No air quality data",
                message = "Air quality is not available for this place right now.",
                primaryAction = MessageAction("Try again", onRetry)
            )
            isLoading -> LoadingBox("Loading air quality...")
            else -> ErrorBox(error ?: "Choose a city on Home to see its air quality.", onRetry)
        }
    }
}

@Composable
private fun AirQualityContent(airQuality: AirQuality, savedAt: Long?) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.ScreenPadding)
            .padding(bottom = Dimens.SectionSpacing),
        verticalArrangement = Arrangement.spacedBy(Dimens.SectionSpacing)
    ) {
        savedAt?.let { StatusBanner("Showing saved air quality from ${it.formatFetchedTime()}.") }
        IndexCard(airQuality)
        Column {
            SectionHeader("Pollutants in µg/m³")
            InfoGrid(
                items = pollutants(airQuality),
                maxColumns = if (windowWidth() == WindowWidth.COMPACT) 2 else 3
            )
        }
        Text(
            text = "This is general guidance, not medical advice.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun IndexCard(airQuality: AirQuality) {
    SkyCard {
        Text(
            text = "European air quality index",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(airQuality.aqi?.toString() ?: "--", style = MaterialTheme.typography.displayLarge)
        airQuality.aqi?.let { aqi ->
            LinearProgressIndicator(
                progress = { (aqi / WORST_AQI).coerceIn(0f, 1f) },
                color = aqiColor(aqi),
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
            )
        }
        Text(airQuality.category, style = MaterialTheme.typography.titleLarge)
        Text(
            text = aqiAdvice(airQuality.category),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

private fun aqiColor(aqi: Int): Color = when {
    aqi <= 40 -> Good
    aqi <= 60 -> SunIcon
    else -> Danger
}

private fun pollutants(airQuality: AirQuality): List<Info> = listOf(
    Triple("PM2.5", "Fine particles", airQuality.pm25),
    Triple("PM10", "Coarse particles", airQuality.pm10),
    Triple("O₃", "Ozone", airQuality.ozone),
    Triple("NO₂", "Nitrogen dioxide", airQuality.nitrogenDioxide),
    Triple("SO₂", "Sulphur dioxide", airQuality.sulphurDioxide),
    Triple("CO", "Carbon monoxide", airQuality.carbonMonoxide)
).mapNotNull { (symbol, name, value) -> value?.let { Info(symbol, "%.1f".format(it), name) } }
