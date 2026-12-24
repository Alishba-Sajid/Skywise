package com.example.skywise.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.skywise.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "skywise_settings")

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val TEMP_UNIT = stringPreferencesKey("temp_unit")
        val WIND_UNIT = stringPreferencesKey("wind_unit")
        val THEME = stringPreferencesKey("theme_mode")
        val AUTO_LOCATION = booleanPreferencesKey("auto_location")
        val CITY_NAME = stringPreferencesKey("city_name")
        val CITY_COUNTRY = stringPreferencesKey("city_country")
        val CITY_ADMIN1 = stringPreferencesKey("city_admin1")
        val CITY_LAT = stringPreferencesKey("city_lat")
        val CITY_LON = stringPreferencesKey("city_lon")
        val CITY_TZ = stringPreferencesKey("city_tz")
        val CITY_IS_CURRENT = booleanPreferencesKey("city_is_current")
    }

    val settingsFlow: Flow<WeatherSettings> = context.dataStore.data.map { p ->
        val lat = p[Keys.CITY_LAT]?.toDoubleOrNull()
        val lon = p[Keys.CITY_LON]?.toDoubleOrNull()
        val city = if (lat != null && lon != null && p[Keys.CITY_NAME] != null) {
            City(
                name = p[Keys.CITY_NAME].orEmpty(),
                country = p[Keys.CITY_COUNTRY].orEmpty(),
                admin1 = p[Keys.CITY_ADMIN1],
                latitude = lat,
                longitude = lon,
                timezone = p[Keys.CITY_TZ],
                isCurrentLocation = p[Keys.CITY_IS_CURRENT] ?: false
            )
        } else null
        WeatherSettings(
            temperatureUnit = runCatching { TemperatureUnit.valueOf(p[Keys.TEMP_UNIT] ?: TemperatureUnit.CELSIUS.name) }.getOrDefault(TemperatureUnit.CELSIUS),
            windSpeedUnit = runCatching { WindSpeedUnit.valueOf(p[Keys.WIND_UNIT] ?: WindSpeedUnit.KMH.name) }.getOrDefault(WindSpeedUnit.KMH),
            themeMode = runCatching { ThemeMode.valueOf(p[Keys.THEME] ?: ThemeMode.SYSTEM.name) }.getOrDefault(ThemeMode.SYSTEM),
            autoLocation = p[Keys.AUTO_LOCATION] ?: true,
            selectedCity = city
        )
    }

    suspend fun setTemperatureUnit(unit: TemperatureUnit) = context.dataStore.edit { it[Keys.TEMP_UNIT] = unit.name }
    suspend fun setWindSpeedUnit(unit: WindSpeedUnit) = context.dataStore.edit { it[Keys.WIND_UNIT] = unit.name }
    suspend fun setThemeMode(mode: ThemeMode) = context.dataStore.edit { it[Keys.THEME] = mode.name }
    suspend fun setAutoLocation(enabled: Boolean) = context.dataStore.edit { it[Keys.AUTO_LOCATION] = enabled }

    suspend fun setSelectedCity(city: City?) = context.dataStore.edit { p ->
        if (city == null) {
            listOf(Keys.CITY_NAME, Keys.CITY_COUNTRY, Keys.CITY_ADMIN1, Keys.CITY_LAT, Keys.CITY_LON, Keys.CITY_TZ).forEach { p.remove(it) }
            p.remove(Keys.CITY_IS_CURRENT)
        } else {
            p[Keys.CITY_NAME] = city.name
            p[Keys.CITY_COUNTRY] = city.country
            city.admin1?.let { p[Keys.CITY_ADMIN1] = it } ?: p.remove(Keys.CITY_ADMIN1)
            p[Keys.CITY_LAT] = city.latitude.toString()
            p[Keys.CITY_LON] = city.longitude.toString()
            city.timezone?.let { p[Keys.CITY_TZ] = it } ?: p.remove(Keys.CITY_TZ)
            p[Keys.CITY_IS_CURRENT] = city.isCurrentLocation
        }
    }
}
