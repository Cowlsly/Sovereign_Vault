package com.cowlsly.sovereignvault.ui.settings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.cowlsly.sovereignvault.ui.theme.SovereignVaultTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingsActivity : ComponentActivity() {

    private val settingsViewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SovereignVaultTheme {
                SettingsScreen(viewModel = settingsViewModel, onNavigateBack = { finish() })
            }
        }
    }
}
