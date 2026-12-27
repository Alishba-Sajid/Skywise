package com.example.skywise.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.skywise.core.common.formatFetchedTime
import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.WeatherBundle
import com.example.skywise.domain.model.WeatherSettings
import com.example.skywise.feature.cities.CityPicker
import com.example.skywise.ui.components.ErrorBox
import com.example.skywise.ui.components.LoadingBox
import com.example.skywise.ui.components.MessageAction
import com.example.skywise.ui.components.MessageBox
import com.example.skywise.ui.components.StatusBanner
import com.example.skywise.ui.theme.Dimens
import com.example.skywise.ui.theme.WindowWidth
import com.example.skywise.ui.theme.windowWidth

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenForecast: () -> Unit,
    onOpenAirQuality: () -> Unit,
    onOpenCities: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showCityPicker by rememberSaveable { mutableStateOf(false) }
    val fixLocation = rememberLocationAccess(state, viewModel::onIntent)

    HomeContent(
        state = state,
        onRefresh = { viewModel.onIntent(HomeIntent.Refresh) },
        onFixLocation = fixLocation,
        onChooseCity = { showCityPicker = true },
        onOpenForecast = onOpenForecast,
        onOpenAirQuality = onOpenAirQuality,
        onOpenCities = onOpenCities,
        onOpenSettings = onOpenSettings
    )

    if (showCityPicker) {
        CityPickerSheet(
            onSearch = viewModel::searchCities,
            onUseCurrentLocation = {
                viewModel.onIntent(HomeIntent.UseCurrentLocation)
                showCityPicker = false
            },
            onSelect = { city ->
                viewModel.onIntent(HomeIntent.SelectCity(city))
                showCityPicker = false
            },
            onDismiss = { showCityPicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    state: HomeUiState,
    onRefresh: () -> Unit,
    onFixLocation: () -> Unit,
    onChooseCity: () -> Unit,
    onOpenForecast: () -> Unit,
    onOpenAirQuality: () -> Unit,
    onOpenCities: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val isWide = windowWidth() == WindowWidth.EXPANDED
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = if (isWide) Dimens.WideWidth else Dimens.ReadableWidth).fillMaxSize()) {
            HomeHeader(state, onChooseCity, onOpenCities, onOpenSettings)

            val weather = state.weather
            when {
                weather != null -> PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = Dimens.ScreenPadding)
                            .padding(bottom = Dimens.SectionSpacing),
                        verticalArrangement = Arrangement.spacedBy(Dimens.SectionSpacing)
                    ) {
                        HomeBanners(state, weather, onFixLocation)
                        Dashboard(weather, state.settings, isWide, onOpenForecast, onOpenAirQuality)
                    }
                }
                state.isLoading -> LoadingBox()
                state.error != null -> ErrorBox(state.error, onRefresh)
                else -> NoLocationMessage(state.locationIssue, onFixLocation, onChooseCity)
            }
        }
    }
}

@Composable
private fun HomeBanners(state: HomeUiState, weather: WeatherBundle, onFixLocation: () -> Unit) {
    if (!state.isOffline && state.locationIssue == null) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (state.isOffline) {
            StatusBanner(
                message = "Could not update. Showing saved weather from ${weather.fetchedAt.formatFetchedTime()}.",
                icon = Icons.Rounded.CloudOff
            )
        }
        state.locationIssue?.let {
            StatusBanner(
                message = "Your location is not available. Showing ${weather.city.name} instead.",
                icon = Icons.Rounded.LocationOff,
                action = MessageAction("Fix", onFixLocation)
            )
        }
    }
}

@Composable
private fun Dashboard(
    weather: WeatherBundle,
    settings: WeatherSettings,
    isWide: Boolean,
    onOpenForecast: () -> Unit,
    onOpenAirQuality: () -> Unit
) {
    if (isWide) {
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SectionSpacing)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.SectionSpacing)) {
                CurrentWeatherCard(weather, settings)
                WeatherHighlights(weather.current, settings)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.SectionSpacing)) {
                HourlyPreview(weather, settings, onOpenForecast)
                DailyPreview(weather, settings, onOpenForecast)
                AirQualityPreview(weather.airQuality, onOpenAirQuality)
            }
        }
    } else {
        CurrentWeatherCard(weather, settings)
        HourlyPreview(weather, settings, onOpenForecast)
        WeatherHighlights(weather.current, settings)
        DailyPreview(weather, settings, onOpenForecast)
        AirQualityPreview(weather.airQuality, onOpenAirQuality)
    }
}

@Composable
private fun NoLocationMessage(issue: LocationIssue?, onFixLocation: () -> Unit, onChooseCity: () -> Unit) {
    val fixLabel = when (issue) {
        LocationIssue.PERMISSION_DENIED -> "Allow location"
        LocationIssue.SERVICES_DISABLED -> "Turn on location"
        LocationIssue.NOT_FOUND -> "Try again"
        null -> "Use my location"
    }
    MessageBox(
        icon = if (issue == null) Icons.Rounded.LocationOn else Icons.Rounded.LocationOff,
        title = "Where are you?",
        message = issue?.message ?: "Use your location or choose a city to see its weather.",
        primaryAction = MessageAction(fixLabel, onFixLocation),
        secondaryAction = MessageAction("Choose a city", onChooseCity)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CityPickerSheet(
    onSearch: suspend (String) -> Result<List<City>>,
    onUseCurrentLocation: () -> Unit,
    onSelect: (City) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing)
        ) {
            Text("Choose a city", style = MaterialTheme.typography.titleLarge)
            CityPicker(onSearch = onSearch, onSelect = onSelect, onUseCurrentLocation = onUseCurrentLocation)
        }
    }
}
