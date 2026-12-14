package com.example.skywise.data.repository

import com.example.skywise.data.local.dao.TripDao
import com.example.skywise.data.mapper.toDomain
import com.example.skywise.data.mapper.toEntity
import com.example.skywise.domain.model.Trip
import com.example.skywise.domain.model.TripWeatherDay
import com.example.skywise.domain.repository.TripRepository
import com.example.skywise.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TripRepositoryImpl(
    private val tripDao: TripDao,
    private val weatherRepository: WeatherRepository
) : TripRepository {

    override fun getSavedTrips(): Flow<List<Trip>> {
        return tripDao.getSavedTrips().map { trips ->
            trips.map { trip ->
                trip.toDomain()
            }
        }
    }

    override suspend fun saveTrip(trip: Trip) {
        tripDao.insertTrip(trip.toEntity())
    }

    override suspend fun deleteTrip(trip: Trip) {
        tripDao.deleteTrip(trip.toEntity())
    }

    override suspend fun getTripWeather(
        trip: Trip
    ): List<TripWeatherDay> {

        val weather = weatherRepository.getWeather(
            latitude = trip.destination.latitude,
            longitude = trip.destination.longitude,
            cityName = trip.destination.name
        )

        return weather.dailyForecast
            .filter { day ->
                day.date >= trip.startDate &&
                        day.date <= trip.endDate
            }
            .map { day ->
                TripWeatherDay(
                    date = day.date,
                    minTemperature = day.minTemperature,
                    maxTemperature = day.maxTemperature,
                    rainProbability = day.rainProbability,
                    weatherCode = day.weatherCode,
                    outdoorSuitable = day.rainProbability < 30
                )
            }
    }
}
