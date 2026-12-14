package com.example.skywise.core.datastore.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import com.example.domain.model.City
import com.example.domain.model.TemperatureUnit
import com.example.domain.model.ThemeMode
import com.example.domain.model.WeatherSettings
import com.example.domain.model.WindSpeedUnit
import com.example.domain.repository.SettingsRepository
import com.example.skywise.core.datastore.WeatherPreferenceKeys
import com.example.skywise.core.datastore.dataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStoreSettingsRepository(
    private val context: Context
) : SettingsRepository {

    override fun getSettings(): Flow<WeatherSettings> {
        return context.dataStore.data.map { preferences ->

            val cityName = preferences[WeatherPreferenceKeys.cityName]
            val cityCountry = preferences[WeatherPreferenceKeys.cityCountry]
            val latitude = preferences[WeatherPreferenceKeys.cityLatitude]
            val longitude = preferences[WeatherPreferenceKeys.cityLongitude]

            val defaultCity = if (
                cityName != null &&
                cityCountry != null &&
                latitude != null &&
                longitude != null
            ) {
                City(
                    name = cityName,
                    country = cityCountry,
                    latitude = latitude,
                    longitude = longitude,
                    adminArea = preferences[WeatherPreferenceKeys.cityAdminArea],
                    timezone = preferences[WeatherPreferenceKeys.cityTimezone]
                )
            } else {
                null
            }

            WeatherSettings(
                temperatureUnit = preferences[WeatherPreferenceKeys.temperatureUnit]
                    ?.let { runCatching { TemperatureUnit.valueOf(it) }.getOrNull() }
                    ?: TemperatureUnit.CELSIUS,

                windSpeedUnit = preferences[WeatherPreferenceKeys.windSpeedUnit]
                    ?.let { runCatching { WindSpeedUnit.valueOf(it) }.getOrNull() }
                    ?: WindSpeedUnit.KMH,

                themeMode = preferences[WeatherPreferenceKeys.themeMode]
                    ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                    ?: ThemeMode.SYSTEM,

                defaultCity = defaultCity
            )
        }
    }

    override suspend fun updateSettings(settings: WeatherSettings) {
        context.dataStore.edit { preferences ->

            preferences[WeatherPreferenceKeys.temperatureUnit] =
                settings.temperatureUnit.name

            preferences[WeatherPreferenceKeys.windSpeedUnit] =
                settings.windSpeedUnit.name

            preferences[WeatherPreferenceKeys.themeMode] =
                settings.themeMode.name

            settings.defaultCity?.let { city ->
                preferences[WeatherPreferenceKeys.cityName] = city.name
                preferences[WeatherPreferenceKeys.cityCountry] = city.country
                preferences[WeatherPreferenceKeys.cityLatitude] = city.latitude
                preferences[WeatherPreferenceKeys.cityLongitude] = city.longitude

                city.adminArea?.let {
                    preferences[WeatherPreferenceKeys.cityAdminArea] = it
                } ?: preferences.remove(WeatherPreferenceKeys.cityAdminArea)

                city.timezone?.let {
                    preferences[WeatherPreferenceKeys.cityTimezone] = it
                } ?: preferences.remove(WeatherPreferenceKeys.cityTimezone)

            } ?: run {
                preferences.remove(WeatherPreferenceKeys.cityName)
                preferences.remove(WeatherPreferenceKeys.cityCountry)
                preferences.remove(WeatherPreferenceKeys.cityLatitude)
                preferences.remove(WeatherPreferenceKeys.cityLongitude)
                preferences.remove(WeatherPreferenceKeys.cityAdminArea)
                preferences.remove(WeatherPreferenceKeys.cityTimezone)
            }
        }
    }
}
