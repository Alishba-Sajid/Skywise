package com.example.skywise.feature.home

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.skywise.core.common.*
import com.example.skywise.domain.model.*
import com.example.skywise.feature.cities.CityPicker
import com.example.skywise.ui.components.*
import com.example.skywise.ui.theme.SkywiseTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenForecast: () -> Unit,
    onOpenAirQuality: () -> Unit,
    onOpenCities: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current
    var showCityPicker by remember { mutableStateOf(false) }
    val wide = LocalConfiguration.current.screenWidthDp >= 700

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val fine = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarse = grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.onIntent(HomeIntent.LocationPermissionResult(fine || coarse))
    }

    LaunchedEffect(state.isSettingsLoaded, state.settings.autoLocation) {
        if (!state.isSettingsLoaded || !state.settings.autoLocation) {
            return@LaunchedEffect
        }

        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fine || coarse) {
            viewModel.onIntent(HomeIntent.RequestLocation)
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SkywiseTheme.extraColors.backgroundGradient)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = if (wide) 24.dp else 16.dp, vertical = 16.dp)
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.fillMaxWidth().widthIn(max = 1200.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = greetingForHour(java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = state.city?.displayName ?: "Select your city",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)
                        )
                    }
                    Row {
                        IconButton(onClick = { showCityPicker = true }) { Icon(Icons.Outlined.LocationOn, "Change city", tint = MaterialTheme.colorScheme.primary) }
                        IconButton(onClick = onOpenSettings) { Icon(Icons.Outlined.Settings, "Settings", tint = MaterialTheme.colorScheme.primary) }
                        IconButton(onClick = onOpenCities) { Icon(Icons.Outlined.FavoriteBorder, "Saved cities", tint = MaterialTheme.colorScheme.primary) }
                    }
                }

                if (state.usingCached) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Offline: showing cached weather (updated ${state.weather?.fetchedAt?.formatFetchedTime() ?: "earlier"})",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                state.statusMessage?.let { msg ->
                    Spacer(Modifier.height(8.dp))
                    Text(msg, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                }

                Spacer(Modifier.height(16.dp))

                when {
                    state.isLoading && state.weather == null -> {
                        Box(Modifier.fillMaxWidth().height(260.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    state.weather == null -> {
                        SkyCard {
                            Text(state.error ?: "No location available", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(8.dp))
                            Text("Enable location services or search for a city manually.", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)) }) { Text("Enable location") }
                                OutlinedButton(onClick = { showCityPicker = true }) { Text("Select city") }
                            }
                        }
                    }
                    else -> {
                        val bundle = state.weather!!
                        val settings = state.settings
                        if (wide) {
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Top) {
                                Box(Modifier.weight(0.95f)) { MainWeatherCard(bundle, settings, onRefresh = { viewModel.onIntent(HomeIntent.Refresh) }) }
                                Column(Modifier.weight(1.05f)) { WeatherHighlights(bundle, settings) }
                            }
                        } else {
                            MainWeatherCard(bundle, settings, onRefresh = { viewModel.onIntent(HomeIntent.Refresh) })
                            Spacer(Modifier.height(16.dp))
                            WeatherHighlights(bundle, settings)
                        }
                        Spacer(Modifier.height(16.dp))
                        HourlyPreview(bundle, settings, onOpenForecast)
                        Spacer(Modifier.height(16.dp))
                        DailyPreview(bundle, settings, onOpenForecast)
                        Spacer(Modifier.height(16.dp))
                        AirQualityPreview(bundle, onOpenAirQuality)
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }

    if (showCityPicker) {
        ModalBottomSheet(onDismissRequest = { showCityPicker = false }) {
            Column(Modifier.padding(20.dp).padding(bottom = 24.dp)) {
                Text("Select a city", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                CityPicker(
                    onSearch = viewModel::searchCities,
                    onSelect = { city ->
                        viewModel.onIntent(HomeIntent.SelectCity(city))
                        showCityPicker = false
                    }
                )
            }
        }
    }
}

@Composable
private fun MainWeatherCard(bundle: WeatherBundle, settings: WeatherSettings, onRefresh: () -> Unit) {
    val c = bundle.current
    val tempUnit = settings.temperatureUnit
    val heroGradient = SkywiseTheme.extraColors.heroGradient
    val heroOnText = SkywiseTheme.extraColors.heroOnText
    val heroAccent = SkywiseTheme.extraColors.heroAccent

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(heroGradient)
                .padding(24.dp)
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(weatherDescription(c.weatherCode), style = MaterialTheme.typography.titleMedium, color = heroAccent, fontWeight = FontWeight.SemiBold)
                    IconButton(onClick = onRefresh) { Icon(Icons.Outlined.Refresh, "Refresh", tint = heroAccent) }
                }
                Text(weatherEmoji(c.weatherCode, c.isDay), fontSize = 92.sp)
                Text(c.temperature.formatTemp(tempUnit), style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold, color = heroOnText)
                Text("Feels like ${c.apparentTemperature.formatTemp(tempUnit)}", color = heroOnText.copy(alpha = 0.85f))
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    Text("H: ${bundle.daily.firstOrNull()?.maxTemp?.formatTemp(tempUnit) ?: "--"}", fontWeight = FontWeight.SemiBold, color = heroOnText)
                    Text("L: ${bundle.daily.firstOrNull()?.minTemp?.formatTemp(tempUnit) ?: "--"}", fontWeight = FontWeight.SemiBold, color = heroOnText)
                }
                Spacer(Modifier.height(6.dp))
                Text("Updated ${bundle.fetchedAt.formatFetchedTime()}", style = MaterialTheme.typography.labelSmall, color = heroOnText.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
private fun WeatherHighlights(bundle: WeatherBundle, settings: WeatherSettings) {
    val c = bundle.current
    SectionHeader("Weather Highlights")
    val items = listOf<Triple<ImageVector, String, String>>(
        Triple(Icons.Outlined.Thermostat, "Feels Like", c.apparentTemperature.formatTemp(settings.temperatureUnit)),
        Triple(Icons.Outlined.WaterDrop, "Humidity", "${c.humidity}%"),
        Triple(Icons.Outlined.Air, "Wind", c.windSpeed.formatWind(settings.windSpeedUnit)),
        Triple(Icons.Outlined.WbSunny, "UV Index", c.uvIndex?.let { "%.1f".format(it) } ?: "--"),
        Triple(Icons.Outlined.Umbrella, "Rain Chance", "${c.precipitationProbability ?: 0}%"),
        Triple(Icons.Outlined.WbTwilight, "Sunrise", c.sunrise?.timeLabel() ?: "--"),
        Triple(Icons.Outlined.LightMode, "Sunset", c.sunset?.timeLabel() ?: "--")
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(end = 8.dp)) {
        items(items) { (icon, label, value) ->
            InfoChip(icon, label, value, Modifier.width(120.dp))
        }
    }
}

@Composable
private fun HourlyPreview(bundle: WeatherBundle, settings: WeatherSettings, onOpen: () -> Unit) {
    SectionHeader("Hourly Forecast", "Details", onOpen)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(end = 8.dp)) {
        items(bundle.hourly.take(12)) { h ->
            Card(
                modifier = Modifier.width(92.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(h.time.hourLabel(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    Text(weatherEmoji(h.weatherCode, h.isDay), fontSize = 26.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(h.temperature.formatTemp(settings.temperatureUnit), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("💧 ${h.precipitationProbability ?: 0}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun DailyPreview(bundle: WeatherBundle, settings: WeatherSettings, onOpen: () -> Unit) {
    SectionHeader("7-Day Forecast", "Details", onOpen)
    SkyCard {
        bundle.daily.take(7).forEach { d ->
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(d.date.shortDay(), Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                Text(weatherEmoji(d.weatherCode), fontSize = 22.sp)
                Spacer(Modifier.width(12.dp))
                Text("${d.minTemp.formatTemp(settings.temperatureUnit)} / ${d.maxTemp.formatTemp(settings.temperatureUnit)}", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun AirQualityPreview(bundle: WeatherBundle, onOpen: () -> Unit) {
    val air = bundle.airQuality
    SectionHeader("Air Quality", "Details", onOpen)
    SkyCard {
        if (air == null) {
            Text("Air quality data unavailable", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            val wide = LocalConfiguration.current.screenWidthDp >= 600
            if (wide) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("AQI ${air.aqi ?: "--"}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(air.category, style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(aqiAdvice(air.category), Modifier.weight(1f).padding(start = 16.dp), style = MaterialTheme.typography.bodySmall)
                }
            } else {
                Column {
                    Text("AQI ${air.aqi ?: "--"}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(air.category, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(aqiAdvice(air.category), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
