package com.example.skywise.core.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.SystemClock
import com.example.skywise.domain.repository.LocationRepository
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.job
import kotlinx.coroutines.tasks.await

class LocationRepositoryImpl(
    private val context: Context
) : LocationRepository {

    private val fused by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): Result<Pair<Double, Double>> {
        val cancellationTokenSource = CancellationTokenSource()

        val cancellationHandle = currentCoroutineContext().job.invokeOnCompletion { cause ->
            if (cause is CancellationException) {
                cancellationTokenSource.cancel()
            }
        }

        return try {
            val currentLocation = try {
                fused.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                    cancellationTokenSource.token
                ).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }

            val location = currentLocation ?: fused.lastLocation.await()
            ?: error(
                "Unable to determine current location. " +
                        "Please enable location services or select a city manually."
            )

            if (currentLocation == null && !isRecent(location)) {
                error(
                    "Your last known location is outdated. " +
                            "Please try again or select a city manually."
                )
            }

            Result.success(location.latitude to location.longitude)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            cancellationHandle.dispose()
            cancellationTokenSource.cancel()
        }
    }

    private fun isRecent(location: Location): Boolean {
        val locationTimestamp = location.elapsedRealtimeNanos

        if (locationTimestamp <= 0L) return false

        val ageNanos = SystemClock.elapsedRealtimeNanos() - locationTimestamp

        return ageNanos in 0..MAX_LAST_LOCATION_AGE_NANOS
    }

    private companion object {
        const val MAX_LAST_LOCATION_AGE_NANOS = 2 * 60 * 1_000_000_000L
    }
}
