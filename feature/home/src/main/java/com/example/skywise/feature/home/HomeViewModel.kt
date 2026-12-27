package com.example.skywise.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skywise.core.common.userMessage
import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.ThemeMode
import com.example.skywise.domain.model.TemperatureUnit
import com.example.skywise.domain.model.Trip
import com.example.skywise.domain.model.WeatherBundle
import com.example.skywise.domain.model.WeatherSettings
import com.example.skywise.domain.model.WindSpeedUnit
import com.example.skywise.domain.repository.CityRepository
import com.example.skywise.domain.repository.LocationRepository
import com.example.skywise.domain.repository.SettingsRepository
import com.example.skywise.domain.repository.TripRepository
import com.example.skywise.domain.repository.WeatherRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

class HomeViewModel(
    private val weatherRepository: WeatherRepository,
    private val cityRepository: CityRepository,
    private val settingsRepository: SettingsRepository,
    private val locationRepository: LocationRepository,
    private val tripRepository: TripRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HomeUiState(isLoading = true)
    )

    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var locationJob: Job? = null
    private var weatherJob: Job? = null

    val savedCities = cityRepository.observeSavedCities()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val trips = tripRepository.observeTrips()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    init {
        observeSettings()
    }

    private fun observeSettings() {
        viewModelScope.launch {
            settingsRepository.settingsFlow.collectLatest { settings ->

                val previousState = _uiState.value

                val unitsChanged =
                    previousState.settings.temperatureUnit != settings.temperatureUnit ||
                            previousState.settings.windSpeedUnit != settings.windSpeedUnit

                _uiState.update {
                    it.copy(
                        settings = settings,
                        isSettingsLoaded = true
                    )
                }

                if (settings.autoLocation) {

                    val enteringAutoLocation =
                        !previousState.isSettingsLoaded ||
                                !previousState.settings.autoLocation

                    if (enteringAutoLocation) {
                        weatherJob?.cancel()

                        _uiState.update {
                            it.copy(
                                city = null,
                                weather = null,
                                isLoading = true,
                                isRefreshing = false,
                                error = null,
                                usingCached = false
                            )
                        }
                    }

                } else {

                    val city = settings.selectedCity

                    if (city == null) {
                        weatherJob?.cancel()

                        _uiState.update {
                            it.copy(
                                city = null,
                                weather = null,
                                isLoading = false,
                                isRefreshing = false
                            )
                        }
                    } else {
                        val cityChanged =
                            previousState.city?.key != city.key

                        if (
                            cityChanged ||
                            previousState.weather == null ||
                            unitsChanged
                        ) {
                            loadWeather(
                                city = city,
                                settings = settings,
                                force = unitsChanged
                            )
                        } else {
                            _uiState.update {
                                it.copy(city = city)
                            }
                        }
                    }
                }
            }
        }
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {

            HomeIntent.Refresh -> {
                val state = _uiState.value

                if (state.settings.autoLocation) {
                    requestLocation()
                } else {
                    val city = state.settings.selectedCity

                    if (city != null) {
                        loadWeather(
                            city = city,
                            settings = state.settings,
                            force = true
                        )
                    }
                }
            }

            HomeIntent.RequestLocation -> {
                requestLocation()
            }

            is HomeIntent.LocationPermissionResult -> {
                if (intent.granted) {
                    _uiState.update {
                        it.copy(
                            locationPermissionDenied = false,
                            error = null
                        )
                    }

                    requestLocation()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            locationPermissionDenied = true,
                            error = "Location permission denied. Search and select a city manually."
                        )
                    }
                }
            }

            is HomeIntent.LocationResolved -> {
                resolveLocation(intent.lat, intent.lon)
            }

            is HomeIntent.LocationFailed -> {
                val fallback = _uiState.value.settings.selectedCity

                if (fallback != null) {
                    loadWeather(
                        city = fallback,
                        settings = _uiState.value.settings
                    )

                    _uiState.update {
                        it.copy(statusMessage = intent.message)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = intent.message
                        )
                    }
                }
            }

            is HomeIntent.SelectCity -> {
                selectCity(intent.city)
            }

            HomeIntent.ClearMessage -> {
                _uiState.update {
                    it.copy(statusMessage = null)
                }
            }
        }
    }

    private fun requestLocation() {
        locationJob?.cancel()

        locationJob = viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isLoading = it.weather == null,
                    isRefreshing = it.weather != null,
                    error = null,
                    statusMessage = null
                )
            }

            val result = locationRepository.getCurrentLocation()

            result.fold(
                onSuccess = { (latitude, longitude) ->
                    resolveLocationAndLoad(latitude, longitude)
                },
                onFailure = { error ->

                    if (error is CancellationException) {
                        throw error
                    }

                    val savedCity = settingsRepository.settingsFlow
                        .first()
                        .selectedCity

                    if (savedCity != null) {
                        val settings = settingsRepository.settingsFlow.first()

                        _uiState.update {
                            it.copy(
                                city = savedCity,
                                statusMessage = "Unable to detect location. Showing weather for ${savedCity.displayName}."
                            )
                        }

                        loadWeather(savedCity, settings)
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                error = error.userMessage()
                            )
                        }
                    }
                }
            )
        }
    }

    private fun resolveLocation(lat: Double, lon: Double) {
        locationJob?.cancel()

        locationJob = viewModelScope.launch {
            resolveLocationAndLoad(lat, lon)
        }
    }

    private suspend fun resolveLocationAndLoad(
        lat: Double,
        lon: Double
    ) {
        _uiState.update {
            it.copy(
                isLoading = it.weather == null,
                isRefreshing = it.weather != null,
                error = null
            )
        }

        val cityResult = cityRepository.reverseGeocode(lat, lon)

        val city = cityResult.getOrElse { error ->
            if (error is CancellationException) {
                throw error
            }

            City(
                name = "Current location",
                latitude = lat,
                longitude = lon,
                isCurrentLocation = true
            )
        } ?: City(
            name = "Current location",
            latitude = lat,
            longitude = lon,
            isCurrentLocation = true
        )

        val currentCity = city.copy(isCurrentLocation = true)

        cityRepository.saveCity(currentCity)
        settingsRepository.setSelectedCity(currentCity)

        loadWeather(
            city = currentCity,
            settings = _uiState.value.settings
        )
    }

    private fun loadWeather(
        city: City,
        settings: WeatherSettings,
        force: Boolean = false
    ) {
        weatherJob?.cancel()

        weatherJob = viewModelScope.launch {
            _uiState.update { currentState ->
                val hasWeatherForSameCity = currentState.weather?.city?.key == city.key

                currentState.copy(
                    isLoading = !hasWeatherForSameCity,
                    isRefreshing = hasWeatherForSameCity,
                    error = null,
                    city = city,
                    weather = currentState.weather.takeIf { hasWeatherForSameCity },
                    usingCached = if (hasWeatherForSameCity) currentState.usingCached else false,
                    statusMessage = if (hasWeatherForSameCity) currentState.statusMessage else null
                )
            }

            val result = weatherRepository.getWeather(
                city,
                settings,
                forceRefresh = force
            )

            result.fold(
                onSuccess = { bundle ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            weather = bundle,
                            city = bundle.city,
                            error = null,
                            usingCached = false,
                            statusMessage = null
                        )
                    }
                },
                onFailure = { error ->
                    if (error is CancellationException) {
                        throw error
                    }

                    val cached = weatherRepository.getCachedWeather(city)

                    if (cached != null) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                weather = cached,
                                city = cached.city,
                                error = null,
                                usingCached = true,
                                statusMessage = "Showing cached data. ${error.userMessage()}"
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                error = error.userMessage()
                            )
                        }
                    }
                }
            )
        }
    }

    private fun selectCity(city: City) {
        locationJob?.cancel()

        viewModelScope.launch {
            val selectedCity = city.copy(isCurrentLocation = false)
            settingsRepository.setSelectedCity(selectedCity)
            cityRepository.saveCity(selectedCity)
            settingsRepository.updateAutoLocation(false)
        }
    }

    suspend fun searchCities(query: String): Result<List<City>> {
        return cityRepository.searchCities(query)
    }

    suspend fun getDestinationWeather(
        city: City
    ): Result<WeatherBundle> {
        return weatherRepository.getWeather(
            city,
            _uiState.value.settings
        )
    }

    fun saveCity(city: City) {
        viewModelScope.launch {
            cityRepository.saveCity(city)
        }
    }

    fun deleteCity(city: City) {
        viewModelScope.launch {
            cityRepository.deleteCity(city)
        }
    }

    fun setAutoLocation(enabled: Boolean) {
        if (!enabled) {
            locationJob?.cancel()
        }

        viewModelScope.launch {
            settingsRepository.updateAutoLocation(enabled)
        }
    }

    fun setTempUnit(unit: TemperatureUnit) {
        viewModelScope.launch {
            settingsRepository.updateTemperatureUnit(unit)
        }
    }

    fun setWindUnit(unit: WindSpeedUnit) {
        viewModelScope.launch {
            settingsRepository.updateWindSpeedUnit(unit)
        }
    }

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.updateThemeMode(mode)
        }
    }

    fun addTrip(trip: Trip) {
        viewModelScope.launch {
            tripRepository.saveTrip(trip)
        }
    }

    fun deleteTrip(id: Long) {
        viewModelScope.launch {
            tripRepository.deleteTrip(id)
        }
    }
}
