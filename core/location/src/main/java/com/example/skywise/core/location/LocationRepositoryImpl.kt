package com.example.skywise.core.location

import android.content.Context
import com.example.skywise.domain.repository.LocationRepository
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await

class LocationRepositoryImpl(private val context: Context) : LocationRepository {
    private val fused by lazy { LocationServices.getFusedLocationProviderClient(context) }

    @android.annotation.SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): Result<Pair<Double, Double>> = runCatching {
        val cts = CancellationTokenSource()
        val location = try {
            fused.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token).await()
        } catch (e: Exception) {
            null
        } ?: fused.lastLocation.await()
        ?: error("Unable to determine current location. Please enable location services or select a city manually.")
        location.latitude to location.longitude
    }
}
