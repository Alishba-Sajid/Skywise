package com.example.skywise.ui.components

import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.skywise.core.common.WeatherCondition
import com.example.skywise.core.common.weatherCondition
import com.example.skywise.core.common.weatherDescription
import com.example.skywise.core.designsystem.R
import com.example.skywise.ui.theme.CloudIcon
import com.example.skywise.ui.theme.NightIcon
import com.example.skywise.ui.theme.RainIcon
import com.example.skywise.ui.theme.SunIcon

@Composable
fun WeatherIllustration(weatherCode: Int, isDay: Boolean, modifier: Modifier = Modifier) {
    val image = when (weatherCondition(weatherCode)) {
        WeatherCondition.CLEAR -> if (isDay) R.drawable.weather_sunny else R.drawable.weather_clear_night
        WeatherCondition.PARTLY_CLOUDY ->
            if (isDay) R.drawable.weather_partly_cloudy_day else R.drawable.weather_partly_cloudy_night
        WeatherCondition.CLOUDY -> R.drawable.weather_cloudy
        WeatherCondition.FOG -> R.drawable.weather_fog
        WeatherCondition.RAIN -> R.drawable.weather_rain
        WeatherCondition.SNOW -> R.drawable.weather_snow
        WeatherCondition.THUNDERSTORM -> R.drawable.weather_thunder
    }
    Image(painterResource(image), contentDescription = weatherDescription(weatherCode), modifier = modifier)
}

@Composable
fun SkywiseLogo(modifier: Modifier = Modifier) {
    Image(painterResource(R.drawable.weather_partly_cloudy_day), contentDescription = null, modifier = modifier)
}

@Composable
fun WeatherIcon(weatherCode: Int, modifier: Modifier = Modifier, isDay: Boolean = true) {
    val (icon, tint) = when (weatherCondition(weatherCode)) {
        WeatherCondition.CLEAR ->
            if (isDay) Icons.Rounded.WbSunny to SunIcon else Icons.Rounded.NightsStay to NightIcon
        WeatherCondition.PARTLY_CLOUDY ->
            if (isDay) Icons.Rounded.WbCloudy to SunIcon else Icons.Rounded.NightsStay to NightIcon
        WeatherCondition.CLOUDY -> Icons.Rounded.Cloud to CloudIcon
        WeatherCondition.FOG -> Icons.Rounded.BlurOn to CloudIcon
        WeatherCondition.RAIN -> Icons.Rounded.WaterDrop to RainIcon
        WeatherCondition.SNOW -> Icons.Rounded.AcUnit to RainIcon
        WeatherCondition.THUNDERSTORM -> Icons.Rounded.Thunderstorm to NightIcon
    }
    Icon(icon, contentDescription = weatherDescription(weatherCode), tint = tint, modifier = modifier)
}
