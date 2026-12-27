package com.example.skywise.feature.cities

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.skywise.domain.model.City
import com.example.skywise.ui.components.SkyCard
import com.example.skywise.ui.theme.SkywiseTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitiesScreen(
    savedCities: List<City>,
    selectedCityKey: String?,
    onSearch: suspend (String) -> Result<List<City>>,
    onSelect: (City) -> Unit,
    onSave: (City) -> Unit,
    onDelete: (City) -> Unit,
    onBack: () -> Unit
) {
    val wide = LocalConfiguration.current.screenWidthDp >= 700
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Saved Cities") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .background(SkywiseTheme.extraColors.backgroundGradient)
                .padding(padding)
        ) {
            if (wide) {
                Row(Modifier.fillMaxSize().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("Find a city", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        CityPicker(onSearch = onSearch, onSelect = { city -> onSave(city); onSelect(city); onBack() })
                    }
                    Column(Modifier.weight(1f)) {
                        SavedCitiesList(savedCities, selectedCityKey, onSelect, onDelete, onBack)
                    }
                }
            } else {
                Column(Modifier.fillMaxSize().padding(16.dp)) {
                    CityPicker(
                        onSearch = onSearch,
                        onSelect = { city -> onSave(city); onSelect(city); onBack() }
                    )
                    Spacer(Modifier.height(20.dp))
                    SavedCitiesList(savedCities, selectedCityKey, onSelect, onDelete, onBack)
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.SavedCitiesList(
    savedCities: List<City>,
    selectedCityKey: String?,
    onSelect: (City) -> Unit,
    onDelete: (City) -> Unit,
    onBack: () -> Unit
) {
    Text("Saved locations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(8.dp))
    if (savedCities.isEmpty()) {
        Text("No saved cities yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f, fill = false)) {
            items(savedCities) { city ->
                SkyCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(city.name, fontWeight = FontWeight.SemiBold)
                            Text(city.displayName, style = MaterialTheme.typography.bodySmall)
                            if (selectedCityKey == city.key) Text("Selected", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                        }
                        Row {
                            TextButton(onClick = { onSelect(city); onBack() }) { Text("Use") }
                            IconButton(onClick = { onDelete(city) }) { Icon(Icons.Outlined.Delete, "Delete") }
                        }
                    }
                }
            }
        }
    }
}
