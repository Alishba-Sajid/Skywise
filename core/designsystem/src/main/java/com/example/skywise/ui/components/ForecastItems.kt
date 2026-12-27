package com.example.skywise.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.example.skywise.ui.theme.RainIcon
import com.example.skywise.ui.theme.SunIcon
import com.example.skywise.ui.theme.hasLargeText
import kotlin.math.roundToInt

@Composable
fun HourlyItem(
    time: String,
    weatherCode: Int,
    isDay: Boolean,
    temperature: String,
    rainChance: Int?,
    modifier: Modifier = Modifier,
    wind: String? = null
) {
    Column(
        modifier = modifier.widthIn(min = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(time, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        WeatherIcon(weatherCode, Modifier.size(26.dp), isDay)
        Text(temperature, style = MaterialTheme.typography.titleMedium)
        RainChance(rainChance)
        wind?.let {
            Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun DailyRow(
    day: String,
    date: String,
    weatherCode: Int,
    rainChance: Int?,
    minLabel: String,
    maxLabel: String,
    range: ClosedFloatingPointRange<Double>,
    weekRange: ClosedFloatingPointRange<Double>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(day, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
        }
        WeatherIcon(weatherCode, Modifier.size(26.dp))
        Box(Modifier.widthIn(min = 48.dp)) { RainChance(rainChance) }
        Text(
            text = minLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(min = 32.dp)
        )
        // Large text needs this space for the name of the day.
        if (!hasLargeText()) TemperatureBar(range, weekRange, Modifier.weight(0.8f))
        Text(maxLabel, style = MaterialTheme.typography.titleSmall, modifier = Modifier.widthIn(min = 32.dp))
    }
}

@Composable
private fun RainChance(percent: Int?) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        Icon(Icons.Rounded.WaterDrop, contentDescription = "Chance of rain", tint = RainIcon, modifier = Modifier.size(12.dp))
        Text(
            text = percent?.let { "$it%" } ?: "--",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TemperatureBar(
    range: ClosedFloatingPointRange<Double>,
    weekRange: ClosedFloatingPointRange<Double>,
    modifier: Modifier = Modifier
) {
    val span = (weekRange.endInclusive - weekRange.start).coerceAtLeast(1.0)
    val start = ((range.start - weekRange.start) / span).toFloat().coerceIn(0f, 1f)
    val end = ((range.endInclusive - weekRange.start) / span).toFloat().coerceIn(start, 1f)
    Box(modifier.height(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
        Box(
            Modifier
                .fillMaxHeight()
                .horizontalSlice(start, end)
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(RainIcon, SunIcon)))
        )
    }
}

private fun Modifier.horizontalSlice(start: Float, end: Float) = layout { measurable, constraints ->
    val width = ((end - start) * constraints.maxWidth).roundToInt().coerceAtLeast(constraints.maxHeight)
    val placeable = measurable.measure(Constraints.fixed(width.coerceAtMost(constraints.maxWidth), constraints.maxHeight))
    val x = (start * constraints.maxWidth).roundToInt().coerceAtMost(constraints.maxWidth - placeable.width)
    layout(constraints.maxWidth, constraints.maxHeight) { placeable.placeRelative(x, 0) }
}
