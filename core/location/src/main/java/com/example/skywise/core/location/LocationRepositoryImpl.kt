package com.example.skywise.core.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.os.SystemClock
import com.example.skywise.domain.model.AppException
import com.example.skywise.domain.model.LocationPermissionException
import com.example.skywise.domain.model.LocationServicesDisabledException
import com.example.skywise.domain.repository.LocationRepository
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlin.time.Duration.Companion.minutes

class LocationRepositoryImpl(
    private val context: Context
) : LocationRepository {

    private val fusedClient by lazy { LocationServices.getFusedLocationProviderClient(context) }

    private val locationManager by lazy { context.getSystemService(LocationManager::class.java) }

    override suspend fun getCurrentLocation(): Result<Pair<Double, Double>> = try {
        if (!isLocationEnabled()) throw LocationServicesDisabledException()

        val location = requestCurrentLocation() ?: recentLastLocation()
            ?: throw AppException("Your location could not be found.")
        Result.success(location.latitude to location.longitude)
    } catch (e: CancellationException) {
        throw e
    } catch (_: SecurityException) {
        Result.failure(LocationPermissionException())
    } catch (e: AppException) {
        Result.failure(e)
    } catch (e: Exception) {
        Result.failure(AppException("Your location could not be found.", e))
    }

    private fun isLocationEnabled(): Boolean =
        locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ||
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)

    @SuppressLint("MissingPermission")
    private suspend fun requestCurrentLocation(): Location? {
        val cancellation = CancellationTokenSource()
        return try {
            fusedClient
                .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancellation.token)
                .await()
        } finally {
            cancellation.cancel()
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun recentLastLocation(): Location? =
        fusedClient.lastLocation.await()?.takeIf { it.age <= MAX_LAST_LOCATION_AGE.inWholeNanoseconds }

    private val Location.age: Long
        get() = SystemClock.elapsedRealtimeNanos() - elapsedRealtimeNanos

    private companion object {
        val MAX_LAST_LOCATION_AGE = 2.minutes
    }
}
