package com.example.skywise.feature.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.skywise.domain.model.*
import com.example.skywise.ui.components.SkyCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: WeatherSettings,
    locationPermissionDenied: Boolean,
    onTempUnit: (TemperatureUnit) -> Unit,
    onWindUnit: (WindSpeedUnit) -> Unit,
    onTheme: (ThemeMode) -> Unit,
    onAutoLocation: (Boolean) -> Unit,
    onBack: () -> Unit,
    onOpenCities: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SkyCard {
                Text("Temperature Unit", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                SegmentedRow(TemperatureUnit.entries.map { it.label }, TemperatureUnit.entries.indexOf(settings.temperatureUnit)) { onTempUnit(TemperatureUnit.entries[it]) }
            }
            SkyCard {
                Text("Wind Speed Unit", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                SegmentedRow(WindSpeedUnit.entries.map { it.label }, WindSpeedUnit.entries.indexOf(settings.windSpeedUnit)) { onWindUnit(WindSpeedUnit.entries[it]) }
            }
            SkyCard {
                Text("Theme Mode", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                SegmentedRow(ThemeMode.entries.map { it.label }, ThemeMode.entries.indexOf(settings.themeMode)) { onTheme(ThemeMode.entries[it]) }
            }
            SkyCard {
                Text("Location", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Column {
                        Text("Automatic location", style = MaterialTheme.typography.bodyMedium)
                        Text("Permission: ${if (locationPermissionDenied) "Denied" else "Not denied"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = settings.autoLocation, onCheckedChange = onAutoLocation)
                }
                Spacer(Modifier.height(8.dp))
                Text("Default city: ${settings.selectedCity?.displayName ?: "None"}", style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = onOpenCities) { Text("Choose city") }
            }
        }
    }
}

@Composable
private fun SegmentedRow(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEachIndexed { index, label ->
            FilterChip(
                selected = index == selected,
                onClick = { onSelect(index) },
                label = { Text(label, maxLines = 1) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
