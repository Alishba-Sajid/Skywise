package com.example.skywise.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.skywise.domain.model.*
import com.example.skywise.ui.components.SkyCard
import com.example.skywise.ui.theme.SkywiseTheme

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
    val wide = LocalConfiguration.current.screenWidthDp >= 700
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .background(SkywiseTheme.extraColors.backgroundGradient)
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                Modifier.fillMaxWidth().widthIn(max = 960.dp).padding(16.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (wide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(Modifier.weight(1f)) {
                            SkyCard {
                                Text("Temperature Unit", fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(8.dp))
                                SegmentedRow(TemperatureUnit.entries.map { it.label }, TemperatureUnit.entries.indexOf(settings.temperatureUnit)) { onTempUnit(TemperatureUnit.entries[it]) }
                            }
                        }
                        Box(Modifier.weight(1f)) {
                            SkyCard {
                                Text("Wind Speed Unit", fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(8.dp))
                                SegmentedRow(WindSpeedUnit.entries.map { it.label }, WindSpeedUnit.entries.indexOf(settings.windSpeedUnit)) { onWindUnit(WindSpeedUnit.entries[it]) }
                            }
                        }
                    }
                    SkyCard {
                        Text("Theme Mode", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        SegmentedRow(ThemeMode.entries.map { it.label }, ThemeMode.entries.indexOf(settings.themeMode)) { onTheme(ThemeMode.entries[it]) }
                    }
                } else {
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
                }
                SkyCard {
                    Text("Location", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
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
