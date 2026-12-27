package com.example.skywise.feature.home

import com.example.skywise.domain.model.AppException
import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.CurrentWeather
import com.example.skywise.domain.model.DailyForecast
import com.example.skywise.domain.model.LocationPermissionException
import com.example.skywise.domain.model.TemperatureUnit
import com.example.skywise.domain.model.ThemeMode
import com.example.skywise.domain.model.WeatherBundle
import com.example.skywise.domain.model.WeatherSettings
import com.example.skywise.domain.model.WindSpeedUnit
import com.example.skywise.domain.repository.CityRepository
import com.example.skywise.domain.repository.LocationRepository
import com.example.skywise.domain.repository.NetworkMonitor
import com.example.skywise.domain.repository.SettingsRepository
import com.example.skywise.domain.repository.WeatherRepository
import com.example.skywise.domain.usecase.SelectCityUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val karachi = City("Karachi", "Pakistan", latitude = 24.86, longitude = 67.01)
    private val lahore = City("Lahore", "Pakistan", latitude = 31.55, longitude = 74.34)

    private val settings = FakeSettings()
    private val weather = FakeWeather()
    private val cities = FakeCities()
    private val network = MutableStateFlow(true)
    private var location: Result<Pair<Double, Double>> = Result.success(karachi.latitude to karachi.longitude)

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun detectedCityIsShownButNotSavedOrMadeDefault() {
        settings.flow.update { it.copy(defaultCity = lahore) }
        val state = createViewModel().apply { onIntent(HomeIntent.ScreenShown) }.uiState.value
        assertEquals("Karachi", state.weather?.city?.name)
        assertEquals("Karachi", settings.flow.value.lastDetectedCity?.name)
        assertEquals(lahore, settings.flow.value.defaultCity)
        assertTrue(cities.saved.value.isEmpty())
    }

    @Test
    fun returningToHomeDoesNotReloadFreshWeather() {
        val viewModel = createViewModel()
        repeat(3) { viewModel.onIntent(HomeIntent.ScreenShown) }
        assertEquals(1, weather.requests)
    }

    @Test
    fun changingUnitsNeedsNoNewRequest() {
        val viewModel = createViewModel().apply { onIntent(HomeIntent.ScreenShown) }
        settings.flow.update { it.copy(temperatureUnit = TemperatureUnit.FAHRENHEIT) }
        assertEquals(TemperatureUnit.FAHRENHEIT, viewModel.uiState.value.settings.temperatureUnit)
        assertEquals(1, weather.requests)
    }

    @Test
    fun deniedPermissionFallsBackToTheDefaultCity() {
        settings.flow.update { it.copy(defaultCity = lahore) }
        val state = createViewModel().apply { onIntent(HomeIntent.LocationPermissionDenied) }.uiState.value
        assertEquals("Lahore", state.weather?.city?.name)
        assertEquals(LocationIssue.PERMISSION_DENIED, state.locationIssue)
    }

    @Test
    fun deniedPermissionWithoutACityAsksForOne() {
        location = Result.failure(LocationPermissionException())
        val state = createViewModel().apply { onIntent(HomeIntent.ScreenShown) }.uiState.value
        assertNull(state.weather)
        assertFalse(state.isLoading)
        assertEquals(LocationIssue.PERMISSION_DENIED, state.locationIssue)
    }

    @Test
    fun selectingACitySwitchesAutomaticLocationOff() {
        val viewModel = createViewModel().apply { onIntent(HomeIntent.ScreenShown) }
        viewModel.onIntent(HomeIntent.SelectCity(lahore))
        assertEquals("Lahore", viewModel.uiState.value.weather?.city?.name)
        assertFalse(settings.flow.value.autoLocation)
        assertEquals(listOf(lahore), cities.saved.value)
    }

    @Test
    fun offlineShowsSavedWeatherAndUpdatesWhenBackOnline() {
        settings.flow.update { it.copy(autoLocation = false, defaultCity = lahore) }
        network.value = false
        weather.isDown = true
        weather.cache[lahore.key] = bundle(lahore)
        val viewModel = createViewModel()
        assertTrue(viewModel.uiState.value.isOffline)

        weather.isDown = false
        network.value = true
        assertFalse(viewModel.uiState.value.isOffline)
        assertEquals("Lahore", viewModel.uiState.value.weather?.city?.name)
    }

    @Test
    fun failureWithoutSavedWeatherShowsAnError() {
        settings.flow.update { it.copy(autoLocation = false, defaultCity = lahore) }
        weather.isDown = true
        val state = createViewModel().uiState.value
        assertEquals("Service down.", state.error)
        assertFalse(state.isLoading)
    }

    private fun createViewModel() = HomeViewModel(
        weatherRepository = weather,
        cityRepository = cities,
        settingsRepository = settings,
        locationRepository = object : LocationRepository {
            override suspend fun getCurrentLocation() = location
        },
        networkMonitor = object : NetworkMonitor {
            override val isOnline = network
        },
        selectCity = SelectCityUseCase(cities, settings)
    )

    private inner class FakeWeather : WeatherRepository {
        val cache = mutableMapOf<String, WeatherBundle>()
        var isDown = false
        var requests = 0

        override suspend fun getWeather(city: City): Result<WeatherBundle> {
            requests++
            return if (isDown) Result.failure(AppException("Service down.")) else Result.success(bundle(city))
        }

        override suspend fun getCachedWeather(city: City) = cache[city.key]

        override suspend fun getDailyForecast(city: City, days: Int) = Result.success(emptyList<DailyForecast>())
    }

    private inner class FakeCities : CityRepository {
        val saved = MutableStateFlow(emptyList<City>())

        override suspend fun searchCities(query: String) = Result.success(emptyList<City>())
        override suspend fun reverseGeocode(latitude: Double, longitude: Double) = karachi.copy(isCurrentLocation = true)
        override fun observeSavedCities() = saved
        override suspend fun saveCity(city: City) = saved.update { it + city }
        override suspend fun deleteCity(city: City) = saved.update { it - city }
    }

    private class FakeSettings : SettingsRepository {
        val flow = MutableStateFlow(WeatherSettings())
        override val settingsFlow = flow
        override suspend fun updateTemperatureUnit(unit: TemperatureUnit) = flow.update { it.copy(temperatureUnit = unit) }
        override suspend fun updateWindSpeedUnit(unit: WindSpeedUnit) = flow.update { it.copy(windSpeedUnit = unit) }
        override suspend fun updateThemeMode(mode: ThemeMode) = flow.update { it.copy(themeMode = mode) }
        override suspend fun updateAutoLocation(enabled: Boolean) = flow.update { it.copy(autoLocation = enabled) }
        override suspend fun setDefaultCity(city: City) = flow.update { it.copy(defaultCity = city) }
        override suspend fun setLastDetectedCity(city: City) = flow.update { it.copy(lastDetectedCity = city) }
    }

    private fun bundle(city: City) = WeatherBundle(
        city = city,
        current = CurrentWeather(20.0, 20.0, 50, 10.0, 3.0, 0, true, 0, null, null),
        hourly = emptyList(),
        daily = emptyList(),
        airQuality = null,
        fetchedAt = System.currentTimeMillis()
    )
}
