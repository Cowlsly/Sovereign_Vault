package com.cowlsly.sovereignvault.ui.defender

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cowlsly.sovereignvault.R
import com.cowlsly.sovereignvault.ui.theme.Theme.SovereignVaultTheme
import kotlinx.coroutines.launch

@Composable
fun DefenderScreen(
    viewModel: DefenderViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
    val statusReport by viewModel.statusReport.observeAsState()
    val isScanning by viewModel.isScanning.observeAsState(false)
    val activeThreats by viewModel.activeThreats.observeAsState(emptyList())
    val currentThreatLevel by viewModel.currentThreatLevel.observeAsState()
    val isMonitoring by viewModel.isMonitoring.observeAsState(false)
    val lastError by viewModel.lastError.observeAsState()

    val showPolicyDialog = remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TopAppBar(
            title = { Text("Sovereign Defender", fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back") } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = SovereignVaultTheme.colorScheme.surfaceContainer),
            actions = {
                IconButton(onClick = { viewModel.triggerScan() }, enabled = !isScanning) {
                    Icon(painterResource(R.drawable.ic_refresh), contentDescription = "Scan")
                }
                IconButton(onClick = { showPolicyDialog.value = true }) {
                    Icon(painterResource(R.drawable.ic_settings), contentDescription = "Policy")
                }
            }
        )

        // Threat Level Banner
        ThreatLevelBanner(threatLevel = currentThreatLevel ?: com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.NONE)

        // Status Overview
        StatusOverviewCard(
            status = statusReport?.status ?: com.cowlsly.sovereignvault.data.model.DefenderStatus.INITIALIZING,
            threatLevel = currentThreatLevel ?: com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.NONE,
            isMonitoring = isMonitoring,
            activeThreatCount = activeThreats.size,
            lastScan = statusReport?.lastCheck ?: 0
        )

        // Active Threats
        if (activeThreats.isNotEmpty()) {
            ActiveThreatsCard(
                threats = activeThreats,
                onAcknowledge = { threatId -> viewModel.acknowledgeThreat(threatId) }
            )
        }

        // Security Checks
        SecurityChecksCard(statusReport = statusReport)

        // Policy Settings
        PolicySummaryCard(policy = statusReport?.policy, onEdit = { showPolicyDialog.value = true })

        // Scan Button
        Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Manual Security Scan", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Run a comprehensive security check now", fontSize = 12.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(onClick = { viewModel.triggerScan() }, enabled = !isScanning) {
                        if (isScanning) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = SovereignVaultTheme.colorScheme.onPrimary)
                        } else {
                            Text("Scan Now", fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        lastError?.let { error ->
            ErrorBanner(message = error)
        }
    }

    if (showPolicyDialog.value) {
        PolicyEditorDialog(
            onDismiss = { showPolicyDialog.value = false },
            policy = statusReport?.policy ?: com.cowlsly.sovereignvault.data.model.DefenderPolicy.defaultPolicy(),
            onSave = { updatedPolicy -> viewModel.updatePolicy(updatedPolicy); showPolicyDialog.value = false }
        )
    }
}

@Composable
fun ThreatLevelBanner(threatLevel: com.cowlsly.sovereignvault.data.model.DefenderThreatLevel) {
    val (text, color, bgColor, icon) = when (threatLevel) {
        com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.NONE -> "SECURE - No threats detected" to Color(0xFF00A86B) to Color(0xFF00A86B).copy(alpha = 0.1f) to painterResource(R.drawable.ic_shield_check)
        com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.LOW -> "LOW - Minor security issues" to Color(0xFFFFA500) to Color(0xFFFFA500).copy(alpha = 0.1f) to painterResource(R.drawable.ic_shield_warning)
        com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.MEDIUM -> "MEDIUM - Potential threats detected" to Color(0xFFFFA500) to Color(0xFFFFA500).copy(alpha = 0.15f) to painterResource(R.drawable.ic_shield_warning)
        com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.HIGH -> "HIGH - Active threats present" to SovereignVaultTheme.colorScheme.error to SovereignVaultTheme.colorScheme.error.copy(alpha = 0.15f) to painterResource(R.drawable.ic_shield_alert)
        com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.CRITICAL -> "CRITICAL - Immediate action required" to Color(0xFFFF0000) to Color(0xFFFF0000).copy(alpha = 0.2f) to painterResource(R.drawable.ic_shield_critical)
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 16.dp))
            Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun StatusOverviewCard(
    status: com.cowlsly.sovereignvault.data.model.DefenderStatus,
    threatLevel: com.cowlsly.sovereignvault.data.model.DefenderThreatLevel,
    isMonitoring: Boolean,
    activeThreatCount: Int,
    lastScan: Long
) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Defender Status", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                DefenderStatItem("Status", status.name, getStatusColor(status), getStatusIcon(status))
                DefenderStatItem("Threat Level", threatLevel.name, getThreatColor(threatLevel), getThreatIcon(threatLevel))
                DefenderStatItem("Monitoring", if (isMonitoring) "Active" else "Inactive", if (isMonitoring) Color(0xFF00A86B) else Color(0xFF888888), if (isMonitoring) painterResource(R.drawable.ic_play_circle) else painterResource(R.drawable.ic_pause_circle))
                DefenderStatItem("Active Threats", activeThreatCount.toString(), if (activeThreatCount > 0) SovereignVaultTheme.colorScheme.error else Color(0xFF00A86B), painterResource(R.drawable.ic_warning))
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            Text("Last scan: ${formatTimestamp(lastScan)}", fontSize = 12.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ActiveThreatsCard(
    threats: List<com.cowlsly.sovereignvault.data.model.DefenderEvent>,
    onAcknowledge: (String) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Active Threats", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("${threats.size} threats", fontSize = 12.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(threats) { threat ->
                    ThreatRow(threat = threat, onAcknowledge = { onAcknowledge(threat.id) })
                }
            }
        }
    }
}

@Composable
fun ThreatRow(
    threat: com.cowlsly.sovereignvault.data.model.DefenderEvent,
    onAcknowledge: () -> Unit
) {
    val threatColor = when (threat.threatLevel) {
        com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.LOW -> Color(0xFFFFA500)
        com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.MEDIUM -> Color(0xFFFFA500)
        com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.HIGH -> SovereignVaultTheme.colorScheme.error
        com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.CRITICAL -> Color(0xFFFF0000)
        else -> SovereignVaultTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = threatColor.copy(alpha = 0.05f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(threat.description, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text("${threat.type.name} • ${formatTimestamp(threat.timestamp)}", fontSize = 11.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    androidx.compose.material3.Text(
                        text = threat.threatLevel.name,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = threatColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp).background(threatColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    )
                    if (!threat.acknowledged) {
                        androidx.compose.material3.OutlinedButton(onClick = onAcknowledge, modifier = Modifier.padding(start = 8.dp)) {
                            Text("Acknowledge", fontSize = 10.sp)
                        }
                    }
                }
            }

            if (threat.details.isNotEmpty()) {
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
                Text(threat.details.entries.joinToString("\n") { "${it.key}: ${it.value}" }, 
                    fontSize = 10.sp, 
                    color = SovereignVaultTheme.colorScheme.onSurfaceVariant,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun SecurityChecksCard(statusReport: com.cowlsly.sovereignvault.defender.DefenderStatusReport?) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Security Checks", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))

            val checks = listOf(
                "Debugger Detection" to statusReport?.activeThreats?.none { it.type == com.cowlsly.sovereignvault.data.model.DefenderEvent.Type.DEBUGGER_DETECTED } ?: true,
                "Root Detection" to statusReport?.activeThreats?.none { it.type == com.cowlsly.sovereignvault.data.model.DefenderEvent.Type.ROOT_DETECTED } ?: true,
                "Hooking Frameworks" to statusReport?.activeThreats?.none { it.type == com.cowlsly.sovereignvault.data.model.DefenderEvent.Type.HOOKING_FRAMEWORK } ?: true,
                "Tamper Detection" to statusReport?.activeThreats?.none { it.type == com.cowlsly.sovereignvault.data.model.DefenderEvent.Type.TAMPER_DETECTED } ?: true,
                "Emulator Detection" to statusReport?.activeThreats?.none { it.type == com.cowlsly.sovereignvault.data.model.DefenderEvent.Type.EMULATOR_DETECTED } ?: true,
                "VPN/Proxy Detection" to statusReport?.activeThreats?.none { it.type == com.cowlsly.sovereignvault.data.model.DefenderEvent.Type.VPN_PROXY_DETECTED } ?: true,
                "Screen Capture" to statusReport?.activeThreats?.none { it.type == com.cowlsly.sovereignvault.data.model.DefenderEvent.Type.SCREEN_CAPTURE_DETECTED } ?: true,
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(checks) { (name, passed) ->
                    SecurityCheckRow(name = name, passed = passed)
                }
            }
        }
    }
}

@Composable
fun SecurityCheckRow(name: String, passed: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(name, fontSize = 14.sp)
        Icon(
            painterResource(if (passed) R.drawable.ic_check_circle else R.drawable.ic_error),
            contentDescription = null,
            tint = if (passed) Color(0xFF00A86B) else SovereignVaultTheme.colorScheme.error,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun PolicySummaryCard(
    policy: com.cowlsly.sovereignvault.data.model.DefenderPolicy?,
    onEdit: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Security Policy", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                androidx.compose.material3.TextButton(onClick = onEdit) {
                    Text("Edit Policy")
                }
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))

            policy?.threatResponses?.forEach { (level, actions) ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(level.name, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = getThreatColor(level))
                    Text(actions.joinToString(", ") { it.name }, fontSize = 11.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun PolicyEditorDialog(
    onDismiss: () -> Unit,
    policy: com.cowlsly.sovereignvault.data.model.DefenderPolicy,
    onSave: (com.cowlsly.sovereignvault.data.model.DefenderPolicy) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
            Column(modifier = Modifier.padding(24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Edit Security Policy", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                
                Text("Policy editing UI would go here", fontSize = 14.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onSave(policy) }, modifier = Modifier.weight(1f)) {
                        Text("Save", fontSize = 14.sp)
                    }
                    androidx.compose.material3.OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel", fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun DefenderStatItem(label: String, value: String, color: Color, icon: ImageVector) {
    Column(modifier = Modifier.weight(1f).padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 4.dp))
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
        Text(label, fontSize = 10.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
fun ErrorBanner(message: String) {
    Card(modifier = Modifier.fillMaxWidth().padding(16.dp), colors = CardDefaults.cardColors(containerColor = SovereignVaultTheme.colorScheme.errorContainer)) {
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(message, color = SovereignVaultTheme.colorScheme.onErrorContainer, fontSize = 14.sp)
            Icon(painterResource(R.drawable.ic_warning), contentDescription = "Error", tint = SovereignVaultTheme.colorScheme.error)
        }
    }
}

fun getStatusColor(status: com.cowlsly.sovereignvault.data.model.DefenderStatus): Color = when (status) {
    com.cowlsly.sovereignvault.data.model.DefenderStatus.SECURE -> Color(0xFF00A86B)
    com.cowlsly.sovereignvault.data.model.DefenderStatus.WARNING -> Color(0xFFFFA500)
    com.cowlsly.sovereignvault.data.model.DefenderStatus.THREAT_DETECTED -> Color(0xFFFFA500)
    com.cowlsly.sovereignvault.data.model.DefenderStatus.COMPROMISED -> SovereignVaultTheme.colorScheme.error
    com.cowlsly.sovereignvault.data.model.DefenderStatus.EMERGENCY_LOCKED -> Color(0xFFFF0000)
    else -> SovereignVaultTheme.colorScheme.onSurfaceVariant
}

fun getStatusIcon(status: com.cowlsly.sovereignvault.data.model.DefenderStatus): ImageVector = when (status) {
    com.cowlsly.sovereignvault.data.model.DefenderStatus.SECURE -> painterResource(R.drawable.ic_shield_check)
    com.cowlsly.sovereignvault.data.model.DefenderStatus.WARNING -> painterResource(R.drawable.ic_shield_warning)
    com.cowlsly.sovereignvault.data.model.DefenderStatus.THREAT_DETECTED -> painterResource(R.drawable.ic_shield_warning)
    com.cowlsly.sovereignvault.data.model.DefenderStatus.COMPROMISED -> painterResource(R.drawable.ic_shield_alert)
    com.cowlsly.sovereignvault.data.model.DefenderStatus.EMERGENCY_LOCKED -> painterResource(R.drawable.ic_shield_critical)
    else -> painterResource(R.drawable.ic_shield)
}

fun getThreatColor(level: com.cowlsly.sovereignvault.data.model.DefenderThreatLevel): Color = when (level) {
    com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.NONE -> Color(0xFF00A86B)
    com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.LOW -> Color(0xFFFFA500)
    com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.MEDIUM -> Color(0xFFFFA500)
    com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.HIGH -> SovereignVaultTheme.colorScheme.error
    com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.CRITICAL -> Color(0xFFFF0000)
}

fun getThreatIcon(level: com.cowlsly.sovereignvault.data.model.DefenderThreatLevel): ImageVector = when (level) {
    com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.NONE -> painterResource(R.drawable.ic_shield_check)
    com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.LOW -> painterResource(R.drawable.ic_shield_warning)
    com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.MEDIUM -> painterResource(R.drawable.ic_shield_warning)
    com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.HIGH -> painterResource(R.drawable.ic_shield_alert)
    com.cowlsly.sovereignvault.data.model.DefenderThreatLevel.CRITICAL -> painterResource(R.drawable.ic_shield_critical)
}

fun formatTimestamp(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 60000 -> "${diff / 1000}s ago"
        diff < 3600000 -> "${diff / 60000}m ago"
        else -> "${diff / 3600000}h ago"
    }
}