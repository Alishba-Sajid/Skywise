package com.example.skywise.feature.cities

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.skywise.core.common.userMessage
import com.example.skywise.domain.model.City
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private const val MIN_QUERY_LENGTH = 2
private const val SEARCH_DELAY_MILLIS = 300L

@Composable
fun CityPicker(
    onSearch: suspend (String) -> Result<List<City>>,
    onSelect: (City) -> Unit,
    modifier: Modifier = Modifier,
    onUseCurrentLocation: (() -> Unit)? = null
) {
    var query by rememberSaveable { mutableStateOf("") }
    var results by remember { mutableStateOf(emptyList<City>()) }
    var isSearching by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(query) {
        message = null
        isSearching = query.trim().length >= MIN_QUERY_LENGTH
        if (!isSearching) {
            results = emptyList()
            return@LaunchedEffect
        }
        delay(SEARCH_DELAY_MILLIS.milliseconds)
        val result = onSearch(query)
        results = result.getOrDefault(emptyList())
        message = result.exceptionOrNull()?.userMessage()
            ?: "No cities found for \"${query.trim()}\".".takeIf { results.isEmpty() }
        isSearching = false
    }

    Column(modifier) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search for a city") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) { Icon(Icons.Rounded.Clear, contentDescription = "Clear search") }
                }
            },
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Search
            ),
            modifier = Modifier.fillMaxWidth()
        )
        if (isSearching) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp))
        message?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
        if (onUseCurrentLocation != null && query.isEmpty()) {
            CityRow(Icons.Rounded.MyLocation, "Use my current location", onClick = onUseCurrentLocation)
        }
        LazyColumn(Modifier.heightIn(max = 320.dp)) {
            items(results) { city ->
                CityRow(Icons.Rounded.LocationOn, city.name, city.displayName) { onSelect(city) }
            }
        }
    }
}

@Composable
private fun CityRow(icon: ImageVector, title: String, detail: String? = null, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = detail?.let { { Text(it) } },
        leadingContent = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick)
    )
}
