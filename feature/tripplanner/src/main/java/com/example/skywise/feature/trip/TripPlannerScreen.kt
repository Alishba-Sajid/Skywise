package com.example.skywise.feature.trip

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.skywise.core.common.formatDegrees
import com.example.skywise.core.common.formatWind
import com.example.skywise.core.common.shortDate
import com.example.skywise.core.common.shortDay
import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.DailyForecast
import com.example.skywise.domain.model.Trip
import com.example.skywise.domain.model.WeatherSettings
import com.example.skywise.ui.components.DailyRow
import com.example.skywise.ui.components.LoadingBox
import com.example.skywise.ui.components.MessageAction
import com.example.skywise.ui.components.MessageBox
import com.example.skywise.ui.components.SkyCard
import com.example.skywise.ui.components.SkyScreen
import com.example.skywise.ui.theme.Dimens

private const val NEW_TRIP_ID = 0L

@Composable
fun TripPlannerScreen(
    state: TripPlannerUiState,
    onIntent: (TripPlannerIntent) -> Unit,
    onSearchCities: suspend (String) -> Result<List<City>>
) {
    var editedTripId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletedTripId by rememberSaveable { mutableStateOf<Long?>(null) }

    SkyScreen(
        title = "Trips",
        actions = {
            FilledTonalButton(onClick = { editedTripId = NEW_TRIP_ID }) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Text("New trip", Modifier.padding(start = 6.dp))
            }
        }
    ) {
        when {
            state.isLoading -> LoadingBox("Loading trips...")
            state.trips.isEmpty() -> MessageBox(
                icon = Icons.Rounded.Luggage,
                title = "No trips yet",
                message = "Add a trip to see the weather at your destination and what to pack.",
                primaryAction = MessageAction("Plan a trip") { editedTripId = NEW_TRIP_ID }
            )
            else -> TripList(
                state = state,
                onIntent = onIntent,
                onEdit = { editedTripId = it.id },
                onDelete = { deletedTripId = it.id }
            )
        }
    }

    editedTripId?.let { id ->
        TripEditorSheet(
            trip = state.trips.find { it.id == id },
            onSearchCities = onSearchCities,
            onSave = {
                onIntent(TripPlannerIntent.Save(it))
                editedTripId = null
            },
            onDismiss = { editedTripId = null }
        )
    }

    state.trips.find { it.id == deletedTripId }?.let { trip ->
        DeleteTripDialog(
            trip = trip,
            onConfirm = {
                onIntent(TripPlannerIntent.Delete(trip))
                deletedTripId = null
            },
            onDismiss = { deletedTripId = null }
        )
    }
}

@Composable
private fun TripList(
    state: TripPlannerUiState,
    onIntent: (TripPlannerIntent) -> Unit,
    onEdit: (Trip) -> Unit,
    onDelete: (Trip) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing),
        contentPadding = PaddingValues(
            start = Dimens.ScreenPadding,
            end = Dimens.ScreenPadding,
            bottom = Dimens.SectionSpacing
        )
    ) {
        items(state.trips, key = { it.id }) { trip ->
            val isOpen = trip.id == state.openTripId
            SkyCard {
                TripHeader(trip, onEdit = { onEdit(trip) }, onDelete = { onDelete(trip) })
                TextButton(
                    onClick = { onIntent(TripPlannerIntent.ToggleWeather(trip)) },
                    contentPadding = PaddingValues(horizontal = 0.dp)
                ) {
                    Text(if (isOpen) "Hide weather" else "Show weather")
                }
                if (isOpen) {
                    TripWeatherSection(
                        weather = state.openTripWeather,
                        settings = state.settings,
                        onRetry = { onIntent(TripPlannerIntent.RetryWeather(trip)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TripHeader(trip: Trip, onEdit: () -> Unit, onDelete: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(trip.name, style = MaterialTheme.typography.titleMedium)
            Text(
                text = trip.destination.displayName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${trip.startDate.shortDate()} to ${trip.endDate.shortDate()}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        IconButton(onClick = onEdit) { Icon(Icons.Rounded.Edit, contentDescription = "Edit ${trip.name}") }
        IconButton(onClick = onDelete) { Icon(Icons.Rounded.Delete, contentDescription = "Delete ${trip.name}") }
    }
}

@Composable
private fun TripWeatherSection(weather: TripWeather, settings: WeatherSettings, onRetry: () -> Unit) {
    when (weather) {
        TripWeather.Loading -> Box(Modifier.padding(vertical = 12.dp)) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        is TripWeather.Failed -> Row(verticalAlignment = Alignment.CenterVertically) {
            Text(weather.message, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            TextButton(onClick = onRetry) { Text("Try again") }
        }
        is TripWeather.Loaded -> Column {
            TripDays(weather.forecast.days, settings)
            TripAdvice.suggest(weather.forecast.days).forEach {
                Text(it, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))
            }
            weather.forecast.message?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun TripDays(days: List<DailyForecast>, settings: WeatherSettings) {
    if (days.isEmpty()) return
    val tripRange = days.minOf { it.minTemp }..days.maxOf { it.maxTemp }
    days.forEach { day ->
        DailyRow(
            day = "${day.date.shortDay()} ${day.date.shortDate()}",
            date = day.windSpeed?.let { "Wind ${it.formatWind(settings.windSpeedUnit)}" }.orEmpty(),
            weatherCode = day.weatherCode,
            rainChance = day.precipitationProbability,
            minLabel = day.minTemp.formatDegrees(settings.temperatureUnit),
            maxLabel = day.maxTemp.formatDegrees(settings.temperatureUnit),
            range = day.minTemp..day.maxTemp,
            weekRange = tripRange
        )
    }
}

@Composable
private fun DeleteTripDialog(trip: Trip, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete ${trip.name}?") },
        text = { Text("The trip will be removed from this device.") },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Delete") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Keep") } }
    )
}
