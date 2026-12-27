package com.example.skywise.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.skywise.feature.airquality.AirQualityScreen
import com.example.skywise.feature.cities.CitiesScreen
import com.example.skywise.feature.cities.CitiesViewModel
import com.example.skywise.feature.forecast.ForecastScreen
import com.example.skywise.feature.home.HomeIntent
import com.example.skywise.feature.home.HomeScreen
import com.example.skywise.feature.home.HomeUiState
import com.example.skywise.feature.home.HomeViewModel
import com.example.skywise.feature.laundry.LaundryScreen
import com.example.skywise.feature.settings.SettingsScreen
import com.example.skywise.feature.settings.SettingsViewModel
import com.example.skywise.feature.splash.SplashScreen
import com.example.skywise.feature.trip.TripPlannerScreen
import com.example.skywise.feature.trip.TripPlannerViewModel
import com.example.skywise.feature.welcome.WelcomeScreen
import com.example.skywise.ui.theme.SkywiseTheme
import com.example.skywise.ui.theme.WindowWidth
import com.example.skywise.ui.theme.windowWidth
import org.koin.androidx.compose.koinViewModel

private object Route {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val HOME = "main"
    const val FORECAST = "forecast"
    const val AIR_QUALITY = "air_quality"
    const val LAUNDRY = "laundry"
    const val TRIPS = "trip"
    const val CITIES = "cities"
    const val SETTINGS = "settings"
}

private enum class Tab(val route: String, val label: String, val icon: ImageVector) {
    HOME(Route.HOME, "Home", Icons.Rounded.Home),
    FORECAST(Route.FORECAST, "Forecast", Icons.Rounded.CalendarMonth),
    AIR_QUALITY(Route.AIR_QUALITY, "Air", Icons.Rounded.Air),
    LAUNDRY(Route.LAUNDRY, "Laundry", Icons.Rounded.LocalLaundryService),
    TRIPS(Route.TRIPS, "Trips", Icons.Rounded.Luggage)
}

@Composable
fun SkywiseNavApp(homeViewModel: HomeViewModel) {
    val navController = rememberNavController()
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentTab = Tab.entries.find { it.route == currentEntry?.destination?.route }
    val usesRail = windowWidth() != WindowWidth.COMPACT

    Scaffold(
        modifier = Modifier.background(SkywiseTheme.extraColors.backgroundGradient),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        bottomBar = {
            if (currentTab != null && !usesRail) TabBar(currentTab, navController::navigateToTab)
        }
    ) { padding ->
        Row(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            if (currentTab != null && usesRail) TabRail(currentTab, navController::navigateToTab)
            NavHost(
                navController = navController,
                startDestination = Route.SPLASH,
                modifier = Modifier.weight(1f),
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() }
            ) {
                onboarding(navController)
                weatherScreens(navController, homeViewModel)
                composable(Route.TRIPS) { TripsDestination() }
                composable(Route.CITIES) { CitiesDestination(navController) }
                composable(Route.SETTINGS) { SettingsDestination(navController) }
            }
        }
    }
}

private fun NavGraphBuilder.onboarding(navController: NavHostController) {
    composable(Route.SPLASH) {
        SplashScreen(onFinished = { navController.replace(Route.SPLASH, Route.WELCOME) })
    }
    composable(Route.WELCOME) {
        WelcomeScreen(onGetStarted = { navController.replace(Route.WELCOME, Route.HOME) })
    }
}

/** The screens that show the weather of the current city, all fed by one [HomeViewModel]. */
private fun NavGraphBuilder.weatherScreens(navController: NavHostController, viewModel: HomeViewModel) {
    val onRetry = { viewModel.onIntent(HomeIntent.Refresh) }

    composable(Route.HOME) {
        HomeScreen(
            viewModel = viewModel,
            onOpenForecast = { navController.navigateToTab(Tab.FORECAST) },
            onOpenAirQuality = { navController.navigateToTab(Tab.AIR_QUALITY) },
            onOpenCities = { navController.navigateOnce(Route.CITIES) },
            onOpenSettings = { navController.navigateOnce(Route.SETTINGS) }
        )
    }
    composable(Route.FORECAST) {
        val state by viewModel.collectFreshState()
        ForecastScreen(state.weather, state.settings, state.isLoading, state.isOffline, state.error, onRetry)
    }
    composable(Route.AIR_QUALITY) {
        val state by viewModel.collectFreshState()
        AirQualityScreen(state.weather, state.isLoading, state.isOffline, state.error, onRetry)
    }
    composable(Route.LAUNDRY) {
        val state by viewModel.collectFreshState()
        LaundryScreen(state.weather, state.settings, state.isLoading, state.isOffline, state.error, onRetry)
    }
}

/** Also loads the weather when it is missing or old, since Home may not have been opened first. */
@Composable
private fun HomeViewModel.collectFreshState(): State<HomeUiState> {
    LaunchedEffect(this) { onIntent(HomeIntent.ScreenShown) }
    return uiState.collectAsStateWithLifecycle()
}

@Composable
private fun TripsDestination(viewModel: TripPlannerViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TripPlannerScreen(state, viewModel::onIntent, viewModel::searchCities)
}

@Composable
private fun CitiesDestination(navController: NavHostController, viewModel: CitiesViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CitiesScreen(state, viewModel::onIntent, viewModel::searchCities, onBack = { navController.popBackStack() })
}

@Composable
private fun SettingsDestination(navController: NavHostController, viewModel: SettingsViewModel = koinViewModel()) {
    val settings by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(
        settings = settings,
        onIntent = viewModel::onIntent,
        onOpenCities = { navController.navigateOnce(Route.CITIES) },
        onBack = { navController.popBackStack() }
    )
}

@Composable
private fun TabBar(currentTab: Tab, onSelect: (Tab) -> Unit) {
    NavigationBar {
        Tab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == currentTab,
                onClick = { onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(tab.label, maxLines = 1) }
            )
        }
    }
}

@Composable
private fun TabRail(currentTab: Tab, onSelect: (Tab) -> Unit) {
    NavigationRail(containerColor = Color.Transparent) {
        Tab.entries.forEach { tab ->
            NavigationRailItem(
                selected = tab == currentTab,
                onClick = { onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(tab.label, maxLines = 1) }
            )
        }
    }
}

/** Keeps only Home below the open tab, so Back returns to Home and then leaves the app. */
private fun NavHostController.navigateToTab(tab: Tab) {
    navigate(tab.route) {
        popUpTo(Route.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun NavHostController.navigateOnce(route: String) {
    navigate(route) { launchSingleTop = true }
}

private fun NavHostController.replace(current: String, next: String) {
    navigate(next) { popUpTo(current) { inclusive = true } }
}
