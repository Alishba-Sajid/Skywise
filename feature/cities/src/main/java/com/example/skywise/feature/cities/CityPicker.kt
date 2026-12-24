package com.example.skywise.feature.cities

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.skywise.core.common.userMessage
import com.example.skywise.domain.model.City

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPicker(
    onSearch: suspend (String) -> Result<List<City>>,
    onSelect: (City) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<City>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(query) {
        if (query.trim().length < 2) {
            results = emptyList(); message = null; loading = false
            return@LaunchedEffect
        }
        loading = true
        kotlinx.coroutines.delay(300)
        val res = onSearch(query)
        loading = false
        res.fold(
            onSuccess = { list ->
                results = list
                message = if (list.isEmpty()) "No cities found for \"$query\"." else null
            },
            onFailure = { e -> message = e.userMessage() }
        )
    }

    Column(modifier) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search city") },
            leadingIcon = { Icon(Icons.Outlined.Search, null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp))
        message?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp)) }
        LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
            items(results) { city ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    onClick = { onSelect(city) }
                ) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(city.name, fontWeight = FontWeight.SemiBold)
                            Text(city.displayName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(onClick = { onSelect(city) }) { Text("Select") }
                    }
                }
            }
        }
    }
}
