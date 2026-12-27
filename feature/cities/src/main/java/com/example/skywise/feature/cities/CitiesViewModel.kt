package com.example.skywise.feature.cities

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skywise.domain.model.City
import com.example.skywise.domain.repository.CityRepository
import com.example.skywise.domain.repository.SettingsRepository
import com.example.skywise.domain.usecase.SelectCityUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CitiesUiState(
    val savedCities: List<City> = emptyList(),
    val defaultCityKey: String? = null,
    val usesCurrentLocation: Boolean = false
)

sealed interface CitiesIntent {
    data class Select(val city: City) : CitiesIntent
    data class Delete(val city: City) : CitiesIntent
    data object UseCurrentLocation : CitiesIntent
}

class CitiesViewModel(
    private val cityRepository: CityRepository,
    private val settingsRepository: SettingsRepository,
    private val selectCity: SelectCityUseCase
) : ViewModel() {

    val uiState: StateFlow<CitiesUiState> =
        combine(cityRepository.observeSavedCities(), settingsRepository.settingsFlow) { cities, settings ->
            CitiesUiState(cities, settings.defaultCity?.key, settings.autoLocation)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CitiesUiState())

    fun onIntent(intent: CitiesIntent) {
        viewModelScope.launch {
            when (intent) {
                is CitiesIntent.Select -> selectCity(intent.city)
                is CitiesIntent.Delete -> cityRepository.deleteCity(intent.city)
                CitiesIntent.UseCurrentLocation -> settingsRepository.updateAutoLocation(true)
            }
        }
    }

    suspend fun searchCities(query: String): Result<List<City>> = cityRepository.searchCities(query)
}
