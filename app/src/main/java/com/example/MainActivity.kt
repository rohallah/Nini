package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.BabySleepApp
import com.example.ui.MainViewModel
import com.example.ui.theme.BabySleepYaarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as BabySleepYaarApp).appContainer

        setContent {
            val mainViewModel: MainViewModel = viewModel(
                factory = MainViewModel.Factory(
                    repository = appContainer.repository,
                    playerController = appContainer.playerController,
                    downloadManager = appContainer.downloadManager
                )
            )
            val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                BabySleepYaarTheme(themeMode = uiState.settings.themeMode) {
                    BabySleepApp(
                        uiState = uiState,
                        viewModel = mainViewModel
                    )
                }
            }
        }
    }
}
