package com.example.skywise.feature.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skywise.ui.theme.CloudWhite
import com.example.skywise.ui.theme.Gold
import com.example.skywise.ui.theme.Navy
import com.example.skywise.ui.theme.Purple
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1400)
        onFinished()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Navy, Purple, Navy))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("☀️", fontSize = 72.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Skywise",
                style = MaterialTheme.typography.displaySmall,
                color = CloudWhite,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Understand the weather. Plan your day.",
                color = CloudWhite.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(32.dp))
            CircularProgressIndicator(color = Gold, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
        }
    }
}
