package com.example.skywise.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skywise.core.common.userMessage
import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.LocationPermissionException
import com.example.skywise.domain.model.LocationServicesDisabledException
import com.example.skywise.domain.model.WeatherBundle
import com.example.skywise.domain.model.WeatherSettings
import com.example.skywise.domain.repository.CityRepository
import com.example.skywise.domain.repository.LocationRepository
import com.example.skywise.domain.repository.NetworkMonitor
import com.example.skywise.domain.repository.SettingsRepository
import com.example.skywise.domain.repository.WeatherRepository
import com.example.skywise.domain.usecase.SelectCityUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.minutes

class HomeViewModel(
    private val weatherRepository: WeatherRepository,
    private val cityRepository: CityRepository,
    private val settingsRepository: SettingsRepository,
    private val locationRepository: LocationRepository,
    private val networkMonitor: NetworkMonitor,
    private val selectCity: SelectCityUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val state get() = _uiState.value

    private var loadJob: Job? = null

    private var needsLocation = false

    init {
        viewModelScope.launch { settingsRepository.settingsFlow.collect(::onSettingsChanged) }
        viewModelScope.launch { networkMonitor.isOnline.collect { online -> if (online) onBackOnline() } }
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.ScreenShown -> refreshIfNeeded()
            HomeIntent.Refresh -> refresh()
            HomeIntent.UseCurrentLocation -> useCurrentLocation()
            HomeIntent.LocationPermissionDenied -> load { onLocationUnavailable(LocationIssue.PERMISSION_DENIED) }
            is HomeIntent.SelectCity -> viewModelScope.launch { selectCity(intent.city) }
        }
    }

    suspend fun searchCities(query: String): Result<List<City>> = cityRepository.searchCities(query)

    private fun onSettingsChanged(settings: WeatherSettings) {
        val previous = state
        _uiState.update { it.copy(settings = settings, isSettingsLoaded = true) }

        val modeChanged = !previous.isSettingsLoaded || previous.settings.autoLocation != settings.autoLocation
        when {
            settings.autoLocation -> if (modeChanged) waitForLocation()
            modeChanged || previous.settings.defaultCity != settings.defaultCity -> load { loadDefaultCity() }
        }
    }

    /** The screen checks the permission first and then sends [HomeIntent.ScreenShown]. */
    private fun waitForLocation() {
        loadJob?.cancel()
        needsLocation = true
        _uiState.update {
            it.copy(isLoading = true, isRefreshing = false, city = null, weather = null, error = null, isOffline = false)
        }
    }

    private fun onBackOnline() {
        if (state.isOffline || state.error != null) refresh()
    }

    private fun refreshIfNeeded() {
        val fetchedAt = state.weather?.fetchedAt
        val isStale = fetchedAt == null || System.currentTimeMillis() - fetchedAt > MAX_WEATHER_AGE.inWholeMilliseconds
        val isBusy = loadJob?.isActive == true
        if (needsLocation || (!isBusy && (isStale || state.locationIssue != null))) refresh()
    }

    private fun refresh() {
        if (!state.isSettingsLoaded) return
        load { if (state.settings.autoLocation) loadCurrentLocation() else loadDefaultCity() }
    }

    private fun useCurrentLocation() {
        if (state.settings.autoLocation) {
            refresh()
        } else {
            viewModelScope.launch { settingsRepository.updateAutoLocation(true) }
        }
    }

    private fun load(block: suspend () -> Unit) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch { block() }
    }

    private suspend fun loadCurrentLocation() {
        needsLocation = false
        if (state.weather == null) showLastDetectedCity()
        showProgress()
        locationRepository.getCurrentLocation().fold(
            onSuccess = { (latitude, longitude) ->
                val previousCity = state.settings.lastDetectedCity
                val city = cityRepository.reverseGeocode(latitude, longitude)
                _uiState.update { it.copy(locationIssue = null) }
                settingsRepository.setLastDetectedCity(city)
                loadWeather(city, offlineFallback = previousCity)
            },
            onFailure = { error ->
                onLocationUnavailable(
                    when (error) {
                        is LocationPermissionException -> LocationIssue.PERMISSION_DENIED
                        is LocationServicesDisabledException -> LocationIssue.SERVICES_DISABLED
                        else -> LocationIssue.NOT_FOUND
                    }
                )
            }
        )
    }

    private suspend fun onLocationUnavailable(issue: LocationIssue) {
        _uiState.update { it.copy(locationIssue = issue) }
        val fallback = state.settings.run { defaultCity ?: lastDetectedCity }
        if (fallback != null) loadWeather(fallback) else showNoCity()
    }

    private suspend fun loadDefaultCity() {
        _uiState.update { it.copy(locationIssue = null) }
        val city = state.settings.defaultCity
        if (city != null) loadWeather(city) else showNoCity()
    }

    private suspend fun loadWeather(city: City, offlineFallback: City? = null) {
        showProgress()
        weatherRepository.getWeather(city).fold(
            onSuccess = { showWeather(it, isOffline = false) },
            onFailure = { error ->
                val cached = weatherRepository.getCachedWeather(city)
                    ?: offlineFallback?.let { weatherRepository.getCachedWeather(it) }
                if (cached != null) {
                    showWeather(cached, isOffline = true)
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            city = city,
                            weather = null,
                            error = error.userMessage()
                        )
                    }
                }
            }
        )
    }

    private suspend fun showLastDetectedCity() {
        val cached = state.settings.lastDetectedCity?.let { weatherRepository.getCachedWeather(it) } ?: return
        _uiState.update { it.copy(city = cached.city, weather = cached) }
    }

    private fun showProgress() {
        _uiState.update {
            it.copy(isLoading = it.weather == null, isRefreshing = it.weather != null, error = null)
        }
    }

    private fun showWeather(bundle: WeatherBundle, isOffline: Boolean) {
        _uiState.update {
            it.copy(
                isLoading = false,
                isRefreshing = false,
                city = bundle.city,
                weather = bundle,
                error = null,
                isOffline = isOffline
            )
        }
    }

    private fun showNoCity() {
        _uiState.update {
            it.copy(isLoading = false, isRefreshing = false, city = null, weather = null, error = null)
        }
    }

    private companion object {
        val MAX_WEATHER_AGE = 15.minutes
    }
}
