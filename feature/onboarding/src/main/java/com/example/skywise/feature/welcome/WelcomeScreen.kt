package com.example.skywise.feature.welcome

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skywise.ui.theme.CloudWhite
import com.example.skywise.ui.theme.Gold
import com.example.skywise.ui.theme.Navy
import com.example.skywise.ui.theme.Purple

@Composable
fun WelcomeScreen(onGetStarted: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Navy, Purple, Navy)))
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(24.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🌤️", fontSize = 96.sp)
                Spacer(Modifier.height(20.dp))
                Text(
                    text = "Skywise",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = CloudWhite
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Your smart weather companion for daily planning.",
                    style = MaterialTheme.typography.titleMedium,
                    color = CloudWhite.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FeatureLine("📍", "Automatic location-based weather")
                        FeatureLine("📅", "Hourly & 7-day forecasts")
                        FeatureLine("🌱", "Air quality and health guidance")
                        FeatureLine("🧺", "Laundry drying recommendations")
                        FeatureLine("🧳", "Weather-aware trip planning")
                    }
                }
            }

            Button(
                onClick = onGetStarted,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Navy),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Get Started", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FeatureLine(icon: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(icon, fontSize = 18.sp)
        Spacer(Modifier.width(12.dp))
        Text(text, color = CloudWhite, style = MaterialTheme.typography.bodyMedium)
    }
}
