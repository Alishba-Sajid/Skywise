package com.example.skywise.feature.trip

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skywise.core.common.userMessage
import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.Trip
import com.example.skywise.domain.model.WeatherSettings
import com.example.skywise.domain.repository.CityRepository
import com.example.skywise.domain.repository.SettingsRepository
import com.example.skywise.domain.repository.TripRepository
import com.example.skywise.domain.repository.WeatherRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TripPlannerUiState(
    val isLoading: Boolean = true,
    val trips: List<Trip> = emptyList(),
    val settings: WeatherSettings = WeatherSettings(),
    val openTripId: Long? = null,
    val openTripWeather: TripWeather = TripWeather.Loading
)

sealed interface TripWeather {
    data object Loading : TripWeather
    data class Failed(val message: String) : TripWeather
    data class Loaded(val forecast: TripForecast) : TripWeather
}

sealed interface TripPlannerIntent {
    data class ToggleWeather(val trip: Trip) : TripPlannerIntent
    data class RetryWeather(val trip: Trip) : TripPlannerIntent
    data class Save(val trip: Trip) : TripPlannerIntent
    data class Delete(val trip: Trip) : TripPlannerIntent
}

class TripPlannerViewModel(
    private val tripRepository: TripRepository,
    private val weatherRepository: WeatherRepository,
    private val cityRepository: CityRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TripPlannerUiState())
    val uiState: StateFlow<TripPlannerUiState> = _uiState.asStateFlow()

    private var weatherJob: Job? = null

    init {
        viewModelScope.launch {
            tripRepository.observeTrips().collect { trips -> _uiState.update { it.copy(isLoading = false, trips = trips) } }
        }
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { settings -> _uiState.update { it.copy(settings = settings) } }
        }
    }

    fun onIntent(intent: TripPlannerIntent) {
        when (intent) {
            is TripPlannerIntent.ToggleWeather ->
                if (_uiState.value.openTripId == intent.trip.id) closeWeather() else openWeather(intent.trip)
            is TripPlannerIntent.RetryWeather -> openWeather(intent.trip)
            is TripPlannerIntent.Save -> save(intent.trip)
            is TripPlannerIntent.Delete -> viewModelScope.launch { tripRepository.deleteTrip(intent.trip.id) }
        }
    }

    suspend fun searchCities(query: String): Result<List<City>> = cityRepository.searchCities(query)

    private fun openWeather(trip: Trip) {
        weatherJob?.cancel()
        _uiState.update { it.copy(openTripId = trip.id, openTripWeather = TripWeather.Loading) }
        weatherJob = viewModelScope.launch {
            val weather = weatherRepository.getDailyForecast(trip.destination, FORECAST_DAYS).fold(
                onSuccess = { TripWeather.Loaded(TripForecastSelector.select(trip, it)) },
                onFailure = { TripWeather.Failed(it.userMessage()) }
            )
            _uiState.update { it.copy(openTripWeather = weather) }
        }
    }

    private fun closeWeather() {
        weatherJob?.cancel()
        _uiState.update { it.copy(openTripId = null) }
    }

    private fun save(trip: Trip) {
        // The open forecast belongs to the old dates and destination.
        if (trip.id != 0L && trip.id == _uiState.value.openTripId) closeWeather()
        viewModelScope.launch { tripRepository.saveTrip(trip) }
    }

    private companion object {
        const val FORECAST_DAYS = 16
    }
}
