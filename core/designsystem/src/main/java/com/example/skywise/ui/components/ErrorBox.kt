package com.example.skywise.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ErrorBox(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    MessageBox(
        icon = Icons.Rounded.CloudOff,
        title = "Weather unavailable",
        message = message,
        modifier = modifier,
        primaryAction = MessageAction("Try again", onRetry)
    )
}
