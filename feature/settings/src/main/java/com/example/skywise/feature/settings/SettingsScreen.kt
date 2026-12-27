package com.example.skywise.feature.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.skywise.domain.model.TemperatureUnit
import com.example.skywise.domain.model.ThemeMode
import com.example.skywise.domain.model.WeatherSettings
import com.example.skywise.domain.model.WindSpeedUnit
import com.example.skywise.ui.components.SkyCard
import com.example.skywise.ui.components.SkyScreen
import com.example.skywise.ui.theme.Dimens

@Composable
fun SettingsScreen(
    settings: WeatherSettings?,
    onIntent: (SettingsIntent) -> Unit,
    onOpenCities: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var hasLocationPermission by remember { mutableStateOf(context.hasLocationPermission()) }
    LifecycleResumeEffect(Unit) {
        hasLocationPermission = context.hasLocationPermission()
        onPauseOrDispose { }
    }

    SkyScreen(title = "Settings", onBack = onBack) {
        if (settings != null) {
            SettingsContent(
                settings = settings,
                hasLocationPermission = hasLocationPermission,
                onIntent = onIntent,
                onOpenCities = onOpenCities,
                onOpenAppSettings = context::openAppSettings
            )
        }
    }
}

@Composable
fun SettingsContent(
    settings: WeatherSettings,
    hasLocationPermission: Boolean,
    onIntent: (SettingsIntent) -> Unit,
    onOpenCities: () -> Unit,
    onOpenAppSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.ScreenPadding)
            .padding(bottom = Dimens.SectionSpacing),
        verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing)
    ) {
        ChoiceCard("Temperature", TemperatureUnit.entries, settings.temperatureUnit, { it.label }) {
            onIntent(SettingsIntent.SetTemperatureUnit(it))
        }
        ChoiceCard("Wind speed", WindSpeedUnit.entries, settings.windSpeedUnit, { it.label }) {
            onIntent(SettingsIntent.SetWindSpeedUnit(it))
        }
        ChoiceCard("Theme", ThemeMode.entries, settings.themeMode, { it.label }) {
            onIntent(SettingsIntent.SetThemeMode(it))
        }
        SkyCard {
            Text("Location", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(settings.autoLocation, role = Role.Switch) {
                        onIntent(SettingsIntent.SetAutoLocation(it))
                    }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingText("Automatic location", "Show the weather where you are", Modifier.weight(1f))
                Switch(checked = settings.autoLocation, onCheckedChange = null)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            SettingWithButton(
                title = "Location permission",
                detail = if (hasLocationPermission) "Allowed" else "Not allowed",
                button = "Change",
                onClick = onOpenAppSettings
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            SettingWithButton(
                title = "Default city",
                detail = settings.defaultCity?.shortName ?: "Not chosen. Used when your location is off or not found.",
                button = "Choose",
                onClick = onOpenCities
            )
        }
    }
}

@Composable
private fun <T> ChoiceCard(title: String, options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    SkyCard {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = option == selected,
                    onClick = { onSelect(option) },
                    shape = SegmentedButtonDefaults.itemShape(index, options.size)
                ) {
                    Text(label(option), maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun SettingWithButton(title: String, detail: String, button: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        SettingText(title, detail, Modifier.weight(1f))
        TextButton(onClick = onClick) { Text(button) }
    }
}

@Composable
private fun SettingText(title: String, detail: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun Context.hasLocationPermission(): Boolean =
    listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        .any { checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }

private fun Context.openAppSettings() {
    startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
    )
}
