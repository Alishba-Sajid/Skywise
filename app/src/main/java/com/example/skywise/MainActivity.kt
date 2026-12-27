package com.example.skywise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.skywise.domain.model.ThemeMode
import com.example.skywise.feature.home.HomeViewModel
import com.example.skywise.ui.navigation.SkywiseNavApp
import com.example.skywise.ui.theme.SkywiseTheme
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: HomeViewModel = koinViewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()
            val dark = when (state.settings.themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            SkywiseTheme(darkTheme = dark, dynamicColor = false) {
                SkywiseNavApp(viewModel = vm)
            }
        }
    }
}
