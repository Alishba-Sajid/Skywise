package com.example.skywise.data.mapper

import com.example.skywise.data.remote.dto.CurrentDto
import com.example.skywise.data.remote.dto.ForecastResponse
import com.example.skywise.domain.model.AirQuality
import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.CurrentWeather
import com.example.skywise.domain.model.DailyForecast
import com.example.skywise.domain.model.HourlyForecast
import com.example.skywise.domain.model.WeatherBundle

fun ForecastResponse.toDomain(city: City, airQuality: AirQuality?): WeatherBundle {
    val hourly = toHourlyForecasts()
    val daily = toDailyForecasts()
    return WeatherBundle(
        city = city.copy(timezone = timezone ?: city.timezone),
        current = toCurrentWeather(current ?: CurrentDto(), hourly.firstOrNull(), daily.firstOrNull()),
        hourly = hourly,
        daily = daily,
        airQuality = airQuality,
        fetchedAt = System.currentTimeMillis()
    )
}

fun ForecastResponse.toDailyForecasts(): List<DailyForecast> {
    val dto = daily ?: return emptyList()
    return dto.time.mapIndexedNotNull { i, date ->
        DailyForecast(
            date = date,
            minTemp = dto.temperatureMin.getOrNull(i) ?: return@mapIndexedNotNull null,
            maxTemp = dto.temperatureMax.getOrNull(i) ?: return@mapIndexedNotNull null,
            weatherCode = dto.weatherCode.getOrNull(i) ?: return@mapIndexedNotNull null,
            precipitationProbability = dto.precipitationProbabilityMax.getOrNull(i),
            windSpeed = dto.windSpeedMax.getOrNull(i),
            sunrise = dto.sunrise.getOrNull(i),
            sunset = dto.sunset.getOrNull(i),
            uvIndexMax = dto.uvIndexMax.getOrNull(i)
        )
    }
}

private fun ForecastResponse.toHourlyForecasts(): List<HourlyForecast> {
    val dto = hourly ?: return emptyList()
    val currentHour = current?.time?.let { it.substringBefore(':') + ":00" }.orEmpty()
    return dto.time.mapIndexedNotNull { i, time ->
        if (time < currentHour) return@mapIndexedNotNull null
        HourlyForecast(
            time = time,
            temperature = dto.temperature2m.getOrNull(i) ?: return@mapIndexedNotNull null,
            weatherCode = dto.weatherCode.getOrNull(i) ?: return@mapIndexedNotNull null,
            precipitationProbability = dto.precipitationProbability.getOrNull(i),
            windSpeed = dto.windSpeed10m.getOrNull(i),
            isDay = dto.isDay.getOrNull(i) != 0,
            humidity = dto.relativeHumidity2m.getOrNull(i),
            cloudCover = dto.cloudCover.getOrNull(i)
        )
    }
}

private fun toCurrentWeather(dto: CurrentDto, thisHour: HourlyForecast?, today: DailyForecast?): CurrentWeather {
    val temperature = dto.temperature2m ?: thisHour?.temperature ?: 0.0
    return CurrentWeather(
        temperature = temperature,
        apparentTemperature = dto.apparentTemperature ?: temperature,
        humidity = dto.relativeHumidity2m ?: thisHour?.humidity ?: 0,
        windSpeed = dto.windSpeed10m ?: thisHour?.windSpeed ?: 0.0,
        uvIndex = dto.uvIndex ?: today?.uvIndexMax,
        weatherCode = dto.weatherCode ?: thisHour?.weatherCode ?: 0,
        isDay = dto.isDay != 0,
        precipitationProbability = dto.precipitationProbability ?: thisHour?.precipitationProbability,
        sunrise = today?.sunrise,
        sunset = today?.sunset
    )
}
