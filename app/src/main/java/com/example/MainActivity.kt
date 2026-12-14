package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.MizaniyatiAppShell
import com.example.ui.theme.MizaniyatiTheme
import com.example.ui.viewmodel.MizaniyatiViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as MizaniyatiApplication

        setContent {
            val viewModel: MizaniyatiViewModel = viewModel(
                factory = MizaniyatiViewModel.Factory(
                    repository = app.repository,
                    preferencesRepository = app.preferencesRepository
                )
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MizaniyatiTheme(themeMode = uiState.preferences.themeMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MizaniyatiAppShell(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}
