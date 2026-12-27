package com.example.skywise.feature.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.skywise.ui.components.SkywiseLogo

@Composable
fun WelcomeScreen(onGetStarted: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val logoSize = if (maxWidth > maxHeight) {
            minOf(maxHeight * 0.75f, 360.dp)
        } else {
            minOf(maxWidth * 0.7f, maxHeight * 0.36f)
        }
        if (maxWidth > maxHeight) {
            Row(
                modifier = Modifier.padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SkywiseLogo(Modifier.size(logoSize))
                Introduction(onGetStarted, Modifier.widthIn(max = 420.dp).verticalScroll(rememberScrollState()))
            }
        } else {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SkywiseLogo(Modifier.size(logoSize))
                Introduction(onGetStarted, Modifier.widthIn(max = 420.dp))
            }
        }
    }
}

@Composable
private fun Introduction(onGetStarted: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Skywise", style = MaterialTheme.typography.displaySmall)
        Text(
            text = "See the weather where you are, and know what it means for your day.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Feature(Icons.Rounded.CalendarMonth, "Hourly and 7-day forecasts")
        Feature(Icons.Rounded.Air, "Air quality with health guidance")
        Feature(Icons.Rounded.LocalLaundryService, "The best time to dry laundry")
        Feature(Icons.Rounded.Luggage, "Weather for your trips")
        Box(Modifier.padding(top = 12.dp)) {
            Button(onClick = onGetStarted, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) {
                Text("Get Started", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun Feature(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}
