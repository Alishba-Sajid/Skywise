package com.example.skywise.data.mapper

import com.example.skywise.core.common.aqiCategory
import com.example.skywise.data.remote.dto.*
import com.example.skywise.domain.model.*

fun GeocodingResultDto.toDomain(): City = City(
    id = id,
    name = name,
    country = country.orEmpty(),
    admin1 = admin1,
    latitude = latitude,
    longitude = longitude,
    timezone = timezone
)

fun ForecastResponse.toDomain(city: City, air: AirQuality?): WeatherBundle {
    val currentDto = current
    val startHour = runCatching {
        val ct = java.time.LocalDateTime.parse(currentDto?.time ?: hourly?.time?.firstOrNull())
        ct.withMinute(0).withSecond(0).withNano(0)
    }.getOrNull()
    val hourlyItems = hourly?.let { h ->
        h.time.indices.mapNotNull { i ->
            val t = h.time.getOrNull(i) ?: return@mapNotNull null
            if (startHour != null && runCatching { java.time.LocalDateTime.parse(t).isBefore(startHour) }.getOrDefault(false)) return@mapNotNull null
            val temp = h.temperature2m.getOrNull(i) ?: return@mapNotNull null
            HourlyForecast(
                time = t,
                temperature = temp,
                weatherCode = h.weatherCode.getOrNull(i) ?: 0,
                precipitationProbability = h.precipitationProbability.getOrNull(i),
                windSpeed = h.windSpeed10m.getOrNull(i),
                isDay = (h.isDay.getOrNull(i) ?: 1) == 1
            )
        }
    }.orEmpty()

    val dailyItems = daily?.let { d ->
        d.time.indices.mapNotNull { i ->
            val date = d.time.getOrNull(i) ?: return@mapNotNull null
            DailyForecast(
                date = date,
                minTemp = d.temperatureMin.getOrNull(i) ?: 0.0,
                maxTemp = d.temperatureMax.getOrNull(i) ?: 0.0,
                weatherCode = d.weatherCode.getOrNull(i) ?: 0,
                precipitationProbability = d.precipitationProbabilityMax.getOrNull(i),
                windSpeed = d.windSpeedMax.getOrNull(i),
                sunrise = d.sunrise.getOrNull(i),
                sunset = d.sunset.getOrNull(i),
                uvIndexMax = d.uvIndexMax.getOrNull(i)
            )
        }
    }.orEmpty()

    val currentModel = CurrentWeather(
        temperature = currentDto?.temperature2m ?: hourlyItems.firstOrNull()?.temperature ?: 0.0,
        apparentTemperature = currentDto?.apparentTemperature ?: currentDto?.temperature2m ?: 0.0,
        humidity = currentDto?.relativeHumidity2m ?: 0,
        windSpeed = currentDto?.windSpeed10m ?: 0.0,
        uvIndex = currentDto?.uvIndex ?: dailyItems.firstOrNull()?.uvIndexMax,
        weatherCode = currentDto?.weatherCode ?: dailyItems.firstOrNull()?.weatherCode ?: 0,
        isDay = (currentDto?.isDay ?: 1) == 1,
        precipitationProbability = currentDto?.precipitationProbability ?: hourlyItems.firstOrNull()?.precipitationProbability,
        sunrise = dailyItems.firstOrNull()?.sunrise,
        sunset = dailyItems.firstOrNull()?.sunset
    )

    return WeatherBundle(
        city = city.copy(timezone = timezone ?: city.timezone),
        current = currentModel,
        hourly = hourlyItems,
        daily = dailyItems,
        airQuality = air,
        fetchedAt = System.currentTimeMillis()
    )
}

fun AirQualityResponse.toDomain(): AirQuality {
    val c = current
    val aqi = c?.europeanAqi
    return AirQuality(
        aqi = aqi,
        pm25 = c?.pm25,
        pm10 = c?.pm10,
        ozone = c?.ozone,
        nitrogenDioxide = c?.nitrogenDioxide,
        sulphurDioxide = c?.sulphurDioxide,
        carbonMonoxide = c?.carbonMonoxide,
        category = aqiCategory(aqi)
    )
}
