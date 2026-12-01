package com.cowlsly.sovereignvault.ui.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cowlsly.sovereignvault.R
import com.cowlsly.sovereignvault.ui.dashboard.DashboardScreen
import com.cowlsly.sovereignvault.ui.dashboard.DashboardViewModel
import com.cowlsly.sovereignvault.ui.vault.VaultScreen
import com.cowlsly.sovereignvault.ui.vault.VaultViewModel
import com.cowlsly.sovereignvault.ui.agents.AgentsScreen
import com.cowlsly.sovereignvault.ui.agents.AgentsViewModel
import com.cowlsly.sovereignvault.ui.defender.DefenderScreen
import com.cowlsly.sovereignvault.ui.defender.DefenderViewModel
import com.cowlsly.sovereignvault.ui.integration.IntegrationScreen
import com.cowlsly.sovereignvault.ui.integration.IntegrationViewModel
import com.cowlsly.sovereignvault.ui.providers.ProvidersScreen
import com.cowlsly.sovereignvault.ui.providers.ProvidersViewModel
import com.cowlsly.sovereignvault.ui.audit.AuditScreen
import com.cowlsly.sovereignvault.ui.audit.AuditViewModel
import com.cowlsly.sovereignvault.ui.settings.SettingsScreen
import com.cowlsly.sovereignvault.ui.settings.SettingsViewModel
import com.cowlsly.sovereignvault.ui.theme.Theme.SovereignVaultTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val dashboardViewModel: DashboardViewModel by viewModels()
    private val vaultViewModel: VaultViewModel by viewModels()
    private val agentsViewModel: AgentsViewModel by viewModels()
    private val defenderViewModel: DefenderViewModel by viewModels()
    private val integrationViewModel: IntegrationViewModel by viewModels()
    private val providersViewModel: ProvidersViewModel by viewModels()
    private val auditViewModel: AuditViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SovereignVaultTheme {
                val navController = rememberNavController()
                NavHost(navController, startDestination = "dashboard") {
                    composable("dashboard") {
                        DashboardScreen(
                            viewModel = dashboardViewModel,
                            onNavigateToVault = { navController.navigate("vault") },
                            onNavigateToAgents = { navController.navigate("agents") },
                            onNavigateToDefender = { navController.navigate("defender") },
                            onNavigateToIntegration = { navController.navigate("integration") },
                            onNavigateToProviders = { navController.navigate("providers") },
                            onNavigateToAudit = { navController.navigate("audit") },
                            onNavigateToSettings = { navController.navigate("settings") }
                        )
                    }
                    composable("vault") {
                        VaultScreen(
                            viewModel = vaultViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                    composable("agents") {
                        AgentsScreen(
                            viewModel = agentsViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                    composable("defender") {
                        DefenderScreen(
                            viewModel = defenderViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                    composable("integration") {
                        IntegrationScreen(
                            viewModel = integrationViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                    composable("providers") {
                        ProvidersScreen(
                            viewModel = providersViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                    composable("audit") {
                        AuditScreen(
                            viewModel = auditViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            viewModel = settingsViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}