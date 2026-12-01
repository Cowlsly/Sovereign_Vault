package com.cowlsly.sovereignvault.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cowlsly.sovereignvault.R
import com.cowlsly.sovereignvault.ui.theme.Theme.SovereignVaultTheme
import com.cowlsly.sovereignvault.ui.theme.Type
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = viewModel(),
    onNavigateToVault: () -> Unit,
    onNavigateToAgents: () -> Unit,
    onNavigateToDefender: () -> Unit,
    onNavigateToIntegration: () -> Unit,
    onNavigateToProviders: () -> Unit,
    onNavigateToAudit: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val stats by viewModel.stats.observeAsState(DashboardStats())
    val defenderStatus by viewModel.defenderStatus.observeAsState()
    val integrationHealth by viewModel.integrationHealth.observeAsState()
    val keyManagerHealth by viewModel.keyManagerHealth.observeAsState()
    val recentActivity by viewModel.recentActivity.observeAsState(emptyList())
    val isLoading by viewModel.isLoading.observeAsState(false)
    val lastError by viewModel.lastError.observeAsState()

    // Show loading state
    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top App Bar
        TopAppBar(
            title = { Text("Sovereign Vault", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = SovereignVaultTheme.colorScheme.surfaceContainer
            ),
            actions = {
                IconButton(onClick = { viewModel.refresh() }) {
                    Icon(painterResource(R.drawable.ic_refresh), contentDescription = "Refresh")
                }
                IconButton(onClick = onNavigateToSettings) {
                    Icon(painterResource(R.drawable.ic_settings), contentDescription = "Settings")
                }
            }
        )

        // Health Status Card
        HealthStatusCard(
            stats = stats,
            defenderStatus = defenderStatus,
            integrationHealth = integrationHealth,
            keyManagerHealth = keyManagerHealth,
            onEmergencyLock = { viewModel.triggerEmergencyLock() }
        )

        // Quick Stats Grid
        QuickStatsGrid(stats = stats)

        // Quick Actions
        QuickActionsCard(
            onVaultClick = onNavigateToVault,
            onAgentsClick = onNavigateToAgents,
            onDefenderClick = onNavigateToDefender,
            onIntegrationClick = onNavigateToIntegration,
            onProvidersClick = onNavigateToProviders,
            onAuditClick = onNavigateToAudit
        )

        // Recent Activity
        RecentActivityCard(activity = recentActivity)

        // Error banner
        lastError?.let { error ->
            ErrorBanner(message = error)
        }
    }
}

@Composable
fun HealthStatusCard(
    stats: DashboardStats,
    defenderStatus: com.cowlsly.sovereignvault.defender.DefenderStatusReport?,
    integrationHealth: com.cowlsly.sovereignvault.integration.IntegrationHealth?,
    keyManagerHealth: KeyManagerHealth?,
    onEmergencyLock: () -> Unit
) {
    val defenderThreat = defenderStatus?.threatLevel ?: com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.NONE
    val integrationOk = integrationHealth?.allVerified ?: false
    val keystoreHealthy = keyManagerHealth?.isHardwareBacked ?: false
    val emergencyLocked = keyManagerHealth?.isEmergencyLocked ?: false

    val overallHealthy = defenderThreat == com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.NONE &&
                        integrationOk &&
                        keystoreHealthy &&
                        !emergencyLocked

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (overallHealthy) 
                SovereignVaultTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) 
            else 
                SovereignVaultTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (overallHealthy) "System Secure" else "Attention Required",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (overallHealthy) 
                            SovereignVaultTheme.colorScheme.onPrimaryContainer 
                        else 
                            SovereignVaultTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = if (overallHealthy) "All systems operational" else "One or more components need attention",
                        fontSize = 14.sp,
                        color = if (overallHealthy) 
                            SovereignVaultTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        else 
                            SovereignVaultTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                    )
                }
                if (emergencyLocked) {
                    Button(
                        onClick = onEmergencyLock,
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = SovereignVaultTheme.colorScheme.error
                        )
                    ) {
                        Text("EMERGENCY LOCK ACTIVE", color = SovereignVaultTheme.colorScheme.onError)
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                HealthIndicator(
                    label = "Defender",
                    status = when (defenderThreat) {
                        com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.NONE -> HealthStatus.HEALTHY
                        com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.LOW -> HealthStatus.WARNING
                        else -> HealthStatus.UNHEALTHY
                    }
                )
                HealthIndicator(
                    label = "Integrations",
                    status = if (integrationOk) HealthStatus.HEALTHY else HealthStatus.UNHEALTHY
                )
                HealthIndicator(
                    label = "Keystore",
                    status = if (keystoreHealthy) HealthStatus.HEALTHY else HealthStatus.WARNING
                )
                HealthIndicator(
                    label = "Vault",
                    status = if (emergencyLocked) HealthStatus.UNHEALTHY else HealthStatus.HEALTHY
                )
            }
        }
    }
}

@Composable
fun QuickStatsGrid(stats: DashboardStats) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard("Credentials", "${stats.activeCredentials}/${stats.totalCredentials}", 
            icon = painterResource(R.drawable.ic_credential), 
            color = SovereignVaultTheme.colorScheme.primary)
        StatCard("Agents", "${stats.activeAgents}/${stats.totalAgents}", 
            icon = painterResource(R.drawable.ic_agent), 
            color = SovereignVaultTheme.colorScheme.secondary)
        StatCard("Providers", "${stats.enabledProviders}/${stats.totalProviders}", 
            icon = painterResource(R.drawable.ic_provider), 
            color = SovereignVaultTheme.colorScheme.tertiary)
        StatCard("Audit (24h)", "${stats.successfulOperations}/${stats.totalAuditLogs}", 
            icon = painterResource(R.drawable.ic_audit), 
            color = SovereignVaultTheme.colorScheme.outline)
    }
}

@Composable
fun StatCard(title: String, value: String, icon: ImageVector, color: Color) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 4.dp))
            Text(title, fontSize = 12.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun QuickActionsCard(
    onVaultClick: () -> Unit,
    onAgentsClick: () -> Unit,
    onDefenderClick: () -> Unit,
    onIntegrationClick: () -> Unit,
    onProvidersClick: () -> Unit,
    onAuditClick: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Quick Actions", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton("Vault", painterResource(R.drawable.ic_credential), onVaultClick)
                ActionButton("Agents", painterResource(R.drawable.ic_agent), onAgentsClick)
                ActionButton("Defender", painterResource(R.drawable.ic_defender), onDefenderClick)
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton("Integrations", painterResource(R.drawable.ic_integration), onIntegrationClick)
                ActionButton("Providers", painterResource(R.drawable.ic_provider), onProvidersClick)
                ActionButton("Audit", painterResource(R.drawable.ic_audit), onAuditClick)
            }
        }
    }
}

@Composable
fun ActionButton(label: String, icon: ImageVector, onClick: () -> Unit) {
    androidx.compose.material3.OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().weight(1f).padding(vertical = 12.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 4.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun RecentActivityCard(activity: List<ActivityItem>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Recent Activity", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Last hour", fontSize = 12.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))

            if (activity.isEmpty()) {
                Text("No recent activity", 
                    fontSize = 14.sp, 
                    color = SovereignVaultTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    textAlign = TextAlign.Center
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(activity) { item ->
                        ActivityItemRow(item = item)
                    }
                }
            }
        }
    }
}

@Composable
fun ActivityItemRow(item: ActivityItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(item.operation, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text("${item.agent} • ${formatTimestamp(item.timestamp)}", 
                fontSize = 12.sp, 
                color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
        }
        StatusChip(status = item.status)
    }
}

@Composable
fun StatusChip(status: com.cowlsly.sovereignvault.data.model.OperationStatus) {
    val (text, color) = when (status) {
        com.cowlsly.sovereignvault.data.model.OperationStatus.SUCCESS -> "Success" to SovereignVaultTheme.colorScheme.primary
        com.cowlsly.sovereignvault.data.model.OperationStatus.WARNING -> "Warning" to Color(0xFFFFA500)
        com.cowlsly.sovereignvault.data.model.OperationStatus.FAILED -> "Failed" to SovereignVaultTheme.colorScheme.error
        com.cowlsly.sovereignvault.data.model.OperationStatus.BLOCKED -> "Blocked" to Color(0xFFFF0000)
        com.cowlsly.sovereignvault.data.model.OperationStatus.PARTIAL -> "Partial" to SovereignVaultTheme.colorScheme.tertiary
    }

    androidx.compose.material3.Text(
        text = text,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = Modifier
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
    )
}

@Composable
fun HealthIndicator(label: String, status: HealthStatus) {
    val (color, icon) = when (status) {
        HealthStatus.HEALTHY -> SovereignVaultTheme.colorScheme.primary to painterResource(R.drawable.ic_check_circle)
        HealthStatus.WARNING -> Color(0xFFFFA500) to painterResource(R.drawable.ic_warning)
        HealthStatus.UNHEALTHY -> SovereignVaultTheme.colorScheme.error to painterResource(R.drawable.ic_error)
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 4.dp))
        Text(label, fontSize = 12.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ErrorBanner(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SovereignVaultTheme.colorScheme.errorContainer)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(message, color = SovereignVaultTheme.colorScheme.onErrorContainer, fontSize = 14.sp)
            Icon(painterResource(R.drawable.ic_warning), contentDescription = "Error", tint = SovereignVaultTheme.colorScheme.error)
        }
    }
}

enum class HealthStatus { HEALTHY, WARNING, UNHEALTHY }

fun formatTimestamp(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 60000 -> "${diff / 1000}s ago"
        diff < 3600000 -> "${diff / 60000}m ago"
        else -> "${diff / 3600000}h ago"
    }
}