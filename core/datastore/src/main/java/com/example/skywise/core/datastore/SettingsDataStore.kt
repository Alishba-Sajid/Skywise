package com.example.skywise.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.TemperatureUnit
import com.example.skywise.domain.model.ThemeMode
import com.example.skywise.domain.model.WeatherSettings
import com.example.skywise.domain.model.WindSpeedUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "skywise_settings")

class SettingsDataStore(private val context: Context) {

    val settingsFlow: Flow<WeatherSettings> = context.dataStore.data.map { preferences ->
        WeatherSettings(
            temperatureUnit = preferences.enumValue(Keys.TEMP_UNIT, TemperatureUnit.CELSIUS),
            windSpeedUnit = preferences.enumValue(Keys.WIND_UNIT, WindSpeedUnit.KMH),
            themeMode = preferences.enumValue(Keys.THEME, ThemeMode.SYSTEM),
            autoLocation = preferences[Keys.AUTO_LOCATION] ?: true,
            defaultCity = Keys.DEFAULT_CITY.read(preferences)?.takeUnless { it.isCurrentLocation },
            lastDetectedCity = Keys.DETECTED_CITY.read(preferences)
        )
    }

    suspend fun setTemperatureUnit(unit: TemperatureUnit) = edit { it[Keys.TEMP_UNIT] = unit.name }

    suspend fun setWindSpeedUnit(unit: WindSpeedUnit) = edit { it[Keys.WIND_UNIT] = unit.name }

    suspend fun setThemeMode(mode: ThemeMode) = edit { it[Keys.THEME] = mode.name }

    suspend fun setAutoLocation(enabled: Boolean) = edit { it[Keys.AUTO_LOCATION] = enabled }

    suspend fun setDefaultCity(city: City) = edit { Keys.DEFAULT_CITY.write(it, city) }

    suspend fun setLastDetectedCity(city: City) = edit { Keys.DETECTED_CITY.write(it, city) }

    private suspend fun edit(transform: (MutablePreferences) -> Unit) {
        context.dataStore.edit { transform(it) }
    }

    private inline fun <reified T : Enum<T>> Preferences.enumValue(key: Preferences.Key<String>, default: T): T =
        enumValues<T>().firstOrNull { it.name == this[key] } ?: default

    private object Keys {
        val TEMP_UNIT = stringPreferencesKey("temp_unit")
        val WIND_UNIT = stringPreferencesKey("wind_unit")
        val THEME = stringPreferencesKey("theme_mode")
        val AUTO_LOCATION = booleanPreferencesKey("auto_location")
        val DEFAULT_CITY = CityKeys("city")
        val DETECTED_CITY = CityKeys("detected_city")
    }
}

private class CityKeys(prefix: String) {
    private val name = stringPreferencesKey("${prefix}_name")
    private val country = stringPreferencesKey("${prefix}_country")
    private val admin1 = stringPreferencesKey("${prefix}_admin1")
    private val latitude = stringPreferencesKey("${prefix}_lat")
    private val longitude = stringPreferencesKey("${prefix}_lon")
    private val timezone = stringPreferencesKey("${prefix}_tz")
    private val isCurrentLocation = booleanPreferencesKey("${prefix}_is_current")

    fun read(preferences: Preferences): City? {
        return City(
            name = preferences[name] ?: return null,
            country = preferences[country].orEmpty(),
            admin1 = preferences[admin1],
            latitude = preferences[latitude]?.toDoubleOrNull() ?: return null,
            longitude = preferences[longitude]?.toDoubleOrNull() ?: return null,
            timezone = preferences[timezone],
            isCurrentLocation = preferences[isCurrentLocation] ?: false
        )
    }

    fun write(preferences: MutablePreferences, city: City) {
        preferences[name] = city.name
        preferences[country] = city.country
        preferences.setOrRemove(admin1, city.admin1)
        preferences[latitude] = city.latitude.toString()
        preferences[longitude] = city.longitude.toString()
        preferences.setOrRemove(timezone, city.timezone)
        preferences[isCurrentLocation] = city.isCurrentLocation
    }

    private fun MutablePreferences.setOrRemove(key: Preferences.Key<String>, value: String?) {
        if (value != null) this[key] = value else remove(key)
    }
}
