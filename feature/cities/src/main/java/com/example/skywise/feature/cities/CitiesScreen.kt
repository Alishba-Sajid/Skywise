package com.example.skywise.feature.cities

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.skywise.domain.model.City
import com.example.skywise.ui.components.SectionHeader
import com.example.skywise.ui.components.SkyCard
import com.example.skywise.ui.components.SkyScreen
import com.example.skywise.ui.theme.Dimens
import com.example.skywise.ui.theme.WindowWidth
import com.example.skywise.ui.theme.windowWidth

@Composable
fun CitiesScreen(
    state: CitiesUiState,
    onIntent: (CitiesIntent) -> Unit,
    onSearch: suspend (String) -> Result<List<City>>,
    onBack: () -> Unit
) {
    val onChoose: (CitiesIntent) -> Unit = {
        onIntent(it)
        onBack()
    }
    val picker = @Composable { modifier: Modifier ->
        CityPicker(
            onSearch = onSearch,
            onSelect = { onChoose(CitiesIntent.Select(it)) },
            onUseCurrentLocation = { onChoose(CitiesIntent.UseCurrentLocation) },
            modifier = modifier
        )
    }
    val savedCities = @Composable { modifier: Modifier ->
        SavedCities(
            state = state,
            onSelect = { onChoose(CitiesIntent.Select(it)) },
            onDelete = { onIntent(CitiesIntent.Delete(it)) },
            modifier = modifier
        )
    }
    val isWide = windowWidth() == WindowWidth.EXPANDED

    SkyScreen(
        title = "Cities",
        onBack = onBack,
        maxContentWidth = if (isWide) Dimens.WideWidth else Dimens.ReadableWidth
    ) {
        if (isWide) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = Dimens.ScreenPadding).imePadding(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.SectionSpacing)
            ) {
                picker(Modifier.weight(1f))
                savedCities(Modifier.weight(1f))
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = Dimens.ScreenPadding).imePadding(),
                verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing)
            ) {
                picker(Modifier)
                savedCities(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SavedCities(
    state: CitiesUiState,
    onSelect: (City) -> Unit,
    onDelete: (City) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = Dimens.SectionSpacing)
    ) {
        item { SectionHeader("Saved cities") }
        if (state.savedCities.isEmpty()) {
            item {
                Text(
                    text = "Cities you choose are saved here, so you can switch between them.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(state.savedCities, key = { it.key }) { city ->
            SavedCityCard(
                city = city,
                label = when {
                    city.key != state.defaultCityKey -> null
                    state.usesCurrentLocation -> "Default city"
                    else -> "Default city, shown now"
                },
                onSelect = { onSelect(city) },
                onDelete = { onDelete(city) }
            )
        }
    }
}

@Composable
private fun SavedCityCard(city: City, label: String?, onSelect: () -> Unit, onDelete: () -> Unit) {
    SkyCard(Modifier.clickable(onClickLabel = "Show weather for ${city.name}", onClick = onSelect)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(city.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = city.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                label?.let {
                    Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
            IconButton(onClick = onDelete) { Icon(Icons.Rounded.Delete, contentDescription = "Remove ${city.name}") }
        }
    }
}
