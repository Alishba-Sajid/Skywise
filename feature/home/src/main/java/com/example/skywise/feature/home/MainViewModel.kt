package com.example.skywise.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skywise.core.common.userMessage
import com.example.skywise.domain.model.*
import com.example.skywise.domain.repository.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val settings: WeatherSettings = WeatherSettings(),
    val city: City? = null,
    val weather: WeatherBundle? = null,
    val error: String? = null,
    val locationPermissionDenied: Boolean = false,
    val usingCached: Boolean = false,
    val statusMessage: String? = null
)

sealed interface HomeIntent {
    data object Refresh : HomeIntent
    data object RequestLocation : HomeIntent
    data class LocationPermissionResult(val granted: Boolean) : HomeIntent
    data class LocationResolved(val lat: Double, val lon: Double) : HomeIntent
    data class LocationFailed(val message: String) : HomeIntent
    data class SelectCity(val city: City) : HomeIntent
    data object ClearMessage : HomeIntent
}

class MainViewModel(
    private val weatherRepository: WeatherRepository,
    private val cityRepository: CityRepository,
    private val settingsRepository: SettingsRepository,
    private val locationRepository: LocationRepository,
    private val tripRepository: TripRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val savedCities = cityRepository.observeSavedCities().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val trips = tripRepository.observeTrips().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        observeSettings()
    }

    private fun observeSettings() {
        viewModelScope.launch {
            settingsRepository.settingsFlow.collectLatest { settings ->
                val prev = _uiState.value
                _uiState.update { it.copy(settings = settings) }
                val city = settings.selectedCity
                when {
                    city != null -> {
                        val unitsChanged = prev.settings.temperatureUnit != settings.temperatureUnit || prev.settings.windSpeedUnit != settings.windSpeedUnit
                        val cityChanged = prev.city?.key != city.key
                        if (cityChanged || prev.weather == null || unitsChanged) {
                            loadWeather(city, settings, force = unitsChanged)
                        } else {
                            _uiState.update { it.copy(city = city) }
                        }
                    }
                    settings.autoLocation -> _uiState.update { it.copy(isLoading = false, city = null) }
                    else -> _uiState.update { it.copy(isLoading = false, city = null) }
                }
            }
        }
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.Refresh -> {
                val s = _uiState.value
                val city = s.city ?: s.settings.selectedCity
                if (city != null) loadWeather(city, s.settings, force = true) else requestLocation()
            }
            HomeIntent.RequestLocation -> requestLocation()
            is HomeIntent.LocationPermissionResult -> {
                if (intent.granted) {
                    _uiState.update { it.copy(locationPermissionDenied = false) }
                    requestLocation()
                } else {
                    _uiState.update { it.copy(isLoading = false, locationPermissionDenied = true, error = "Location permission denied. Search and select a city manually.") }
                }
            }
            is HomeIntent.LocationResolved -> resolveLocation(intent.lat, intent.lon)
            is HomeIntent.LocationFailed -> {
                val fallback = _uiState.value.settings.selectedCity
                if (fallback != null) {
                    loadWeather(fallback, _uiState.value.settings)
                    _uiState.update { it.copy(statusMessage = intent.message) }
                } else {
                    _uiState.update { it.copy(isLoading = false, error = intent.message) }
                }
            }
            is HomeIntent.SelectCity -> selectCity(intent.city)
            HomeIntent.ClearMessage -> _uiState.update { it.copy(statusMessage = null) }
        }
    }

    private fun requestLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.weather == null, error = null) }
            val result = locationRepository.getCurrentLocation()
            result.fold(
                onSuccess = { (lat, lon) -> resolveLocation(lat, lon) },
                onFailure = { e -> _uiState.update { it.copy(isLoading = false, error = e.userMessage()) } }
            )
        }
    }

    private fun resolveLocation(lat: Double, lon: Double) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.weather == null, error = null) }
            val city = cityRepository.reverseGeocode(lat, lon).getOrElse {
                City(name = "Current location", latitude = lat, longitude = lon, isCurrentLocation = true)
            } ?: City(name = "Current location", latitude = lat, longitude = lon, isCurrentLocation = true)
            val fixed = city.copy(isCurrentLocation = true)
            settingsRepository.setSelectedCity(fixed)
            cityRepository.saveCity(fixed)
            loadWeather(fixed, _uiState.value.settings)
        }
    }

    private fun loadWeather(city: City, settings: WeatherSettings, force: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.weather == null, isRefreshing = it.weather != null, error = null, city = city) }
            val result = weatherRepository.getWeather(city, settings, forceRefresh = force)
            result.fold(
                onSuccess = { bundle ->
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, weather = bundle, city = bundle.city, error = null, usingCached = false)
                    }
                },
                onFailure = { e ->
                    val cached = weatherRepository.getCachedWeather(city)
                    if (cached != null) {
                        _uiState.update {
                            it.copy(isLoading = false, isRefreshing = false, weather = cached, city = cached.city, error = null, usingCached = true, statusMessage = "Showing cached data. ${e.userMessage()}")
                        }
                    } else {
                        _uiState.update { it.copy(isLoading = false, isRefreshing = false, error = e.userMessage()) }
                    }
                }
            )
        }
    }

    fun selectCity(city: City) {
        viewModelScope.launch {
            val c = city.copy(isCurrentLocation = false)
            settingsRepository.updateAutoLocation(false)
            settingsRepository.setSelectedCity(c)
            cityRepository.saveCity(c)
        }
    }

    suspend fun searchCities(query: String): Result<List<City>> = cityRepository.searchCities(query)

    suspend fun getDestinationWeather(city: City): Result<WeatherBundle> =
        weatherRepository.getWeather(city, _uiState.value.settings)

    fun saveCity(city: City) { viewModelScope.launch { cityRepository.saveCity(city) } }
    fun deleteCity(city: City) { viewModelScope.launch { cityRepository.deleteCity(city) } }
    fun setAutoLocation(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateAutoLocation(enabled)
            if (enabled) requestLocation()
        }
    }
    fun setTempUnit(unit: TemperatureUnit) { viewModelScope.launch { settingsRepository.updateTemperatureUnit(unit) } }
    fun setWindUnit(unit: WindSpeedUnit) { viewModelScope.launch { settingsRepository.updateWindSpeedUnit(unit) } }
    fun setTheme(mode: ThemeMode) { viewModelScope.launch { settingsRepository.updateThemeMode(mode) } }

    fun addTrip(trip: Trip) { viewModelScope.launch { tripRepository.saveTrip(trip) } }
    fun deleteTrip(id: Long) { viewModelScope.launch { tripRepository.deleteTrip(id) } }
}
