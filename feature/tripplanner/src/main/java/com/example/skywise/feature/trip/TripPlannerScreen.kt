package com.example.skywise.feature.trip

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.skywise.core.common.*
import com.example.skywise.domain.model.*
import com.example.skywise.feature.cities.CityPicker
import com.example.skywise.ui.components.*
import com.example.skywise.ui.theme.SkywiseTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripPlannerScreen(
    trips: List<Trip>,
    settings: WeatherSettings,
    onSaveTrip: (Trip) -> Unit,
    onDeleteTrip: (Long) -> Unit,
    onSearchCities: suspend (String) -> Result<List<City>>,
    onDestinationWeather: suspend (City) -> Result<WeatherBundle>
) {
    var showCreate by remember { mutableStateOf(false) }
    var tripName by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf<City?>(null) }
    var startDate by remember { mutableStateOf(java.time.LocalDate.now().toString()) }
    var endDate by remember { mutableStateOf(java.time.LocalDate.now().plusDays(3).toString()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var expandedTrip by remember { mutableStateOf<Long?>(null) }
    val wide = LocalConfiguration.current.screenWidthDp >= 700

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Trip Planner") },
                actions = { TextButton(onClick = { showCreate = true }) { Text("+ New Trip") } }
            )
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .background(SkywiseTheme.extraColors.backgroundGradient)
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(Modifier.fillMaxWidth().widthIn(max = 1040.dp).padding(16.dp)) {
                if (trips.isEmpty()) {
                    SkyCard {
                        Text("No saved trips", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text("Create a trip to see destination weather and practical travel suggestions.")
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(trips) { trip ->
                            SkyCard {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(trip.name, fontWeight = FontWeight.Bold)
                                        Text(trip.destination.displayName, style = MaterialTheme.typography.bodySmall)
                                        Text("${trip.startDate} -> ${trip.endDate}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row {
                                        TextButton(onClick = { expandedTrip = if (expandedTrip == trip.id) null else trip.id }) { Text("Weather") }
                                        IconButton(onClick = { onDeleteTrip(trip.id) }) { Icon(Icons.Outlined.Delete, "Delete") }
                                    }
                                }
                                if (expandedTrip == trip.id) {
                                    Spacer(Modifier.height(10.dp))
                                    TripWeatherSection(trip, settings, onDestinationWeather)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        ModalBottomSheet(onDismissRequest = { showCreate = false }) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Column(
                    Modifier.fillMaxWidth().widthIn(max = 720.dp).padding(20.dp).padding(bottom = 24.dp).verticalScroll(rememberScrollState())
                ) {
                    Text("Create Trip", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = tripName, onValueChange = { tripName = it }, label = { Text("Trip name") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                    Text("Destination", style = MaterialTheme.typography.labelLarge)
                    CityPicker(onSearch = onSearchCities, onSelect = { destination = it })
                    destination?.let { Text("Selected: ${it.displayName}", color = MaterialTheme.colorScheme.primary) }
                    Spacer(Modifier.height(10.dp))
                    if (wide) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = startDate, onValueChange = { startDate = it }, label = { Text("Departure (YYYY-MM-DD)") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = endDate, onValueChange = { endDate = it }, label = { Text("Return (YYYY-MM-DD)") }, modifier = Modifier.weight(1f))
                        }
                    } else {
                        OutlinedTextField(value = startDate, onValueChange = { startDate = it }, label = { Text("Departure (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = endDate, onValueChange = { endDate = it }, label = { Text("Return (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                    }
                    errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val dest = destination
                            val start = runCatching { java.time.LocalDate.parse(startDate) }.getOrNull()
                            val end = runCatching { java.time.LocalDate.parse(endDate) }.getOrNull()
                            when {
                                dest == null -> errorMessage = "Please select a destination city."
                                start == null || end == null -> errorMessage = "Use YYYY-MM-DD for travel dates."
                                end.isBefore(start) -> errorMessage = "Return date cannot be before departure."
                                else -> {
                                    onSaveTrip(Trip(name = tripName.ifBlank { dest.name }, destination = dest, startDate = startDate, endDate = endDate))
                                    tripName = ""; destination = null; errorMessage = null; showCreate = false
                                }
                            }
                        }
                    ) { Text("Save Trip") }
                }
            }
        }
    }
}

@Composable
private fun TripWeatherSection(
    trip: Trip,
    settings: WeatherSettings,
    onDestinationWeather: suspend (City) -> Result<WeatherBundle>
) {
    var bundle by remember { mutableStateOf<WeatherBundle?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(trip.destination.key) {
        loading = true
        val daysAhead = java.time.temporal.ChronoUnit.DAYS.between(java.time.LocalDate.now(), runCatching { java.time.LocalDate.parse(trip.startDate) }.getOrDefault(java.time.LocalDate.now()))
        if (daysAhead > 7) {
            error = "Forecast is only available up to 7 days ahead. Your trip dates are beyond the forecast horizon."
            loading = false
        } else {
            onDestinationWeather(trip.destination).fold(
                onSuccess = { bundle = it; error = null },
                onFailure = { error = it.userMessage() }
            )
            loading = false
        }
    }

    if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
    error?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall) }
    bundle?.let { b ->
        val first = b.daily.firstOrNull()
        if (first != null) {
            Text("${weatherDescription(first.weatherCode)} | ${first.minTemp.formatTemp(settings.temperatureUnit)} / ${first.maxTemp.formatTemp(settings.temperatureUnit)}", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            val advice = buildList {
                if ((first.precipitationProbability ?: 0) >= 40) add("🌂 Carry an umbrella - rain is expected.")
                if (first.maxTemp >= 30) add("🥤 Stay hydrated and use sun protection.")
                if (first.minTemp <= 10) add("🧥 Pack warm clothing for cold conditions.")
                if ((first.windSpeed ?: 0.0) >= 25) add("💨 Strong winds expected; review outdoor plans.")
                if (isEmpty()) add("✅ Conditions look comfortable for your trip.")
            }
            advice.forEach { Text("- $it", style = MaterialTheme.typography.bodySmall) }
            Spacer(Modifier.height(6.dp))
            Text("Forecast covers the next 7 days; check again closer to departure.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
