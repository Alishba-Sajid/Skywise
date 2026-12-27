package com.example.skywise.feature.home

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect

private val LocationPermissions = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)


@Composable
internal fun rememberLocationAccess(state: HomeUiState, onIntent: (HomeIntent) -> Unit): () -> Unit {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val isGranted = grants.values.any { it }
        onIntent(if (isGranted) HomeIntent.UseCurrentLocation else HomeIntent.LocationPermissionDenied)
    }

    LifecycleResumeEffect(state.isSettingsLoaded, state.settings.autoLocation) {
        when {
            !state.isSettingsLoaded -> Unit
            !state.settings.autoLocation || context.hasLocationPermission() -> onIntent(HomeIntent.ScreenShown)
            state.locationIssue != LocationIssue.PERMISSION_DENIED -> permissionLauncher.launch(LocationPermissions)
        }
        onPauseOrDispose { }
    }

    return {
        when {
            !context.hasLocationPermission() -> {
                val canAsk = state.locationIssue != LocationIssue.PERMISSION_DENIED ||
                    activity != null && LocationPermissions.any {
                        ActivityCompat.shouldShowRequestPermissionRationale(activity, it)
                    }
                if (canAsk) permissionLauncher.launch(LocationPermissions) else context.openAppSettings()
            }
            state.locationIssue == LocationIssue.SERVICES_DISABLED -> context.openLocationSettings()
            else -> onIntent(HomeIntent.UseCurrentLocation)
        }
    }
}

private fun Context.hasLocationPermission(): Boolean = LocationPermissions.any {
    ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
}

private fun Context.openAppSettings() {
    startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
    )
}

private fun Context.openLocationSettings() {
    startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
}
