package com.example.skywise.core.datastore

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey

val Context.dataStore by preferencesDataStore(
    name = "skywise_preferences"
)

internal object WeatherPreferenceKeys {

    val temperatureUnit = stringPreferencesKey("temperature_unit")
    val windSpeedUnit = stringPreferencesKey("wind_speed_unit")
    val themeMode = stringPreferencesKey("theme_mode")

    val cityName = stringPreferencesKey("city_name")
    val cityCountry = stringPreferencesKey("city_country")
    val cityLatitude = doublePreferencesKey("city_latitude")
    val cityLongitude = doublePreferencesKey("city_longitude")
    val cityAdminArea = stringPreferencesKey("city_admin_area")
    val cityTimezone = stringPreferencesKey("city_timezone")
}