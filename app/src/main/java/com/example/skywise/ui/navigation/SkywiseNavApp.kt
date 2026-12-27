package com.example.skywise.ui.navigation

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.skywise.feature.airquality.AirQualityScreen
import com.example.skywise.feature.cities.CitiesScreen
import com.example.skywise.feature.forecast.ForecastScreen
import com.example.skywise.feature.home.HomeIntent
import com.example.skywise.feature.home.HomeScreen
import com.example.skywise.feature.home.HomeViewModel
import com.example.skywise.feature.laundry.LaundryScreen
import com.example.skywise.feature.settings.SettingsScreen
import com.example.skywise.feature.splash.SplashScreen
import com.example.skywise.feature.trip.TripPlannerScreen
import com.example.skywise.feature.welcome.WelcomeScreen

sealed class Route(val route: String) {
    data object Splash : Route("splash")
    data object Welcome : Route("welcome")
    data object Main : Route("main")
    data object Forecast : Route("forecast")
    data object AirQuality : Route("air_quality")
    data object Laundry : Route("laundry")
    data object Trip : Route("trip")
    data object Cities : Route("cities")
    data object Settings : Route("settings")
}

data class BottomNavItem(val route: String, val label: String, val icon: ImageVector)

val bottomNavItems = listOf(
    BottomNavItem(Route.Main.route, "Home", Icons.Outlined.Home),
    BottomNavItem(Route.Forecast.route, "Forecast", Icons.Outlined.CalendarMonth),
    BottomNavItem(Route.AirQuality.route, "Air", Icons.Outlined.Air),
    BottomNavItem(Route.Laundry.route, "Laundry", Icons.Outlined.LocalLaundryService),
    BottomNavItem(Route.Trip.route, "Trips", Icons.Outlined.Luggage),
)

@Composable
fun SkywiseNavApp(viewModel: HomeViewModel) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val savedCities by viewModel.savedCities.collectAsStateWithLifecycle()
    val trips by viewModel.trips.collectAsStateWithLifecycle()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = currentRoute in bottomNavItems.map { it.route }
    val useRail = LocalConfiguration.current.screenWidthDp >= 840

    Scaffold(
        bottomBar = {
            if (showBottomBar && !useRail) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = backStack?.destination?.hierarchy?.any { it.route == item.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navController.navigate(item.route) { popUpTo(navController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Row(Modifier.fillMaxSize().padding(padding)) {
            if (showBottomBar && useRail) {
                NavigationRail {
                    bottomNavItems.forEach { item ->
                        val selected = backStack?.destination?.hierarchy?.any { it.route == item.route } == true
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navController.navigate(item.route) { popUpTo(navController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
            NavHost(
                navController = navController,
                startDestination = Route.Splash.route,
                modifier = Modifier.weight(1f)
            ) {
                composable(Route.Splash.route) {
                    SplashScreen(onFinished = { navController.navigate(Route.Welcome.route) { popUpTo(Route.Splash.route) { inclusive = true } } })
                }
                composable(Route.Welcome.route) {
                    WelcomeScreen(onGetStarted = { navController.navigate(Route.Main.route) { popUpTo(Route.Welcome.route) { inclusive = true } } })
                }
                composable(Route.Main.route) {
                    HomeScreen(
                        viewModel = viewModel,
                        onOpenForecast = { navController.navigate(Route.Forecast.route) },
                        onOpenAirQuality = { navController.navigate(Route.AirQuality.route) },
                        onOpenCities = { navController.navigate(Route.Cities.route) },
                        onOpenSettings = { navController.navigate(Route.Settings.route) }
                    )
                }
                composable(Route.Forecast.route) {
                    ForecastScreen(
                        weather = state.weather,
                        settings = state.settings,
                        isLoading = state.isLoading,
                        error = state.error,
                        onRetry = { viewModel.onIntent(HomeIntent.Refresh) }
                    )
                }
                composable(Route.AirQuality.route) {
                    AirQualityScreen(
                        city = state.city,
                        airQuality = state.weather?.airQuality,
                        isLoading = state.isLoading
                    )
                }
                composable(Route.Laundry.route) {
                    LaundryScreen(
                        weather = state.weather,
                        settings = state.settings,
                        loadingMessage = state.error
                    )
                }
                composable(Route.Trip.route) {
                    TripPlannerScreen(
                        trips = trips,
                        settings = state.settings,
                        onSaveTrip = viewModel::addTrip,
                        onDeleteTrip = viewModel::deleteTrip,
                        onSearchCities = viewModel::searchCities,
                        onDestinationWeather = viewModel::getDestinationWeather
                    )
                }
                composable(Route.Cities.route) {
                    CitiesScreen(
                        savedCities = savedCities,
                        selectedCityKey = state.city?.key,
                        onSearch = viewModel::searchCities,
                        onSelect = { city ->
                            viewModel.onIntent(HomeIntent.SelectCity(city))
                        },
                        onSave = viewModel::saveCity,
                        onDelete = viewModel::deleteCity,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Route.Settings.route) {
                    SettingsScreen(
                        settings = state.settings,
                        locationPermissionDenied = state.locationPermissionDenied,
                        onTempUnit = viewModel::setTempUnit,
                        onWindUnit = viewModel::setWindUnit,
                        onTheme = viewModel::setTheme,
                        onAutoLocation = viewModel::setAutoLocation,
                        onBack = { navController.popBackStack() },
                        onOpenCities = { navController.navigate(Route.Cities.route) }
                    )
                }
            }
        }
    }
}
