package com.example.skywise.domain.usecase

import com.example.skywise.domain.model.City
import com.example.skywise.domain.repository.CityRepository
import com.example.skywise.domain.repository.SettingsRepository

class SelectCityUseCase(
    private val cityRepository: CityRepository,
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(city: City) {
        val selected = city.copy(isCurrentLocation = false)
        cityRepository.saveCity(selected)
        settingsRepository.setDefaultCity(selected)
        settingsRepository.updateAutoLocation(false)
    }
}
