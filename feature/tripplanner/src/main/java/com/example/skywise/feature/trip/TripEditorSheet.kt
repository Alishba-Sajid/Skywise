package com.example.skywise.feature.trip

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.skywise.core.common.format
import com.example.skywise.core.common.toDateOrNull
import com.example.skywise.domain.model.City
import com.example.skywise.domain.model.Trip
import com.example.skywise.feature.cities.CityPicker
import com.example.skywise.ui.theme.Dimens
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private const val DEFAULT_TRIP_DAYS = 3L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TripEditorSheet(
    trip: Trip?,
    onSearchCities: suspend (String) -> Result<List<City>>,
    onSave: (Trip) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(trip?.name.orEmpty()) }
    var destination by remember { mutableStateOf(trip?.destination) }
    var start by remember { mutableStateOf(trip?.startDate?.toDateOrNull() ?: LocalDate.now()) }
    var end by remember { mutableStateOf(trip?.endDate?.toDateOrNull() ?: start.plusDays(DEFAULT_TRIP_DAYS)) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing)
        ) {
            Text(if (trip == null) "New trip" else "Edit trip", style = MaterialTheme.typography.titleLarge)
            DestinationField(destination, onSearchCities, onChange = { destination = it })
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing)) {
                DateField(
                    label = "Departure",
                    date = start,
                    earliest = null,
                    onChange = {
                        start = it
                        if (end < it) end = it
                    },
                    modifier = Modifier.weight(1f)
                )
                DateField("Return", end, earliest = start, onChange = { end = it }, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Trip name (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    destination?.let { city ->
                        val base = trip ?: Trip(name = "", destination = city, startDate = "", endDate = "")
                        onSave(
                            base.copy(
                                name = name.trim().ifEmpty { city.name },
                                destination = city,
                                startDate = start.toString(),
                                endDate = end.toString()
                            )
                        )
                    }
                },
                enabled = destination != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save trip")
            }
        }
    }
}

@Composable
private fun DestinationField(
    destination: City?,
    onSearchCities: suspend (String) -> Result<List<City>>,
    onChange: (City?) -> Unit
) {
    if (destination == null) {
        Text("Where are you going?", style = MaterialTheme.typography.titleSmall)
        CityPicker(onSearch = onSearchCities, onSelect = onChange)
    } else {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Destination",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(destination.displayName, style = MaterialTheme.typography.titleMedium)
            }
            TextButton(onClick = { onChange(null) }) { Text("Change") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateField(
    label: String,
    date: LocalDate,
    earliest: LocalDate?,
    onChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var isOpen by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { isOpen = true }, shape = RoundedCornerShape(16.dp), modifier = modifier) {
        Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(date.format("d MMM yyyy"), style = MaterialTheme.typography.titleSmall)
        }
        Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
    }

    if (isOpen) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.toUtcMillis(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    earliest == null || utcTimeMillis >= earliest.toUtcMillis()
            }
        )
        DatePickerDialog(
            onDismissRequest = { isOpen = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { onChange(it.toUtcDate()) }
                        isOpen = false
                    }
                ) { Text("Choose") }
            },
            dismissButton = { TextButton(onClick = { isOpen = false }) { Text("Cancel") } }
        ) {
            DatePicker(pickerState)
        }
    }
}

private fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toUtcDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()
