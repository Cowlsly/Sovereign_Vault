package com.cowlsly.sovereignvault.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.painter.Painter
import com.cowlsly.sovereignvault.integration.VerdroneCompanion
import com.cowlsly.sovereignvault.integration.VerdroneDiscovery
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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
    val identityConfig by viewModel.identityConfig.collectAsState()
    val keyManagerHealth by viewModel.keyManagerHealth.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val lastError by viewModel.lastError.collectAsState()

    val showEmergencyLockConfirm = remember { mutableStateOf(false) }
    val showWipeConfirm = remember { mutableStateOf(false) }
    val showRotateConfirm = remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TopAppBar(
            title = { Text("Settings", fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back") } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        )

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Identity Section
            item {
                SectionHeader("Identity")
            }
            item {
                IdentityCard(config = identityConfig)
            }

            // Read-only companion status; discovery never establishes trust.
            item { VerdroneCompanionCard() }

            // Security Section
            item {
                SectionHeader("Security")
            }
            item {
                SecurityCard(
                    keyManagerHealth = keyManagerHealth,
                    onEmergencyLock = { showEmergencyLockConfirm.value = true },
                    onRotateKeys = { showRotateConfirm.value = true },
                    onWipeData = { showWipeConfirm.value = true }
                )
            }

            // Biometric Section
            item {
                SectionHeader("Biometric")
            }
            item {
                BiometricCard(config = identityConfig)
            }

            // Audit Section
            item {
                SectionHeader("Audit & Logging")
            }
            item {
                AuditSettingsCard(config = identityConfig)
            }

            // Advanced Section
            item {
                SectionHeader("Advanced")
            }
            item {
                AdvancedCard(
                    onExportData = { /* TODO */ },
                    onImportData = { /* TODO */ }
                )
            }

            // About Section
            item {
                SectionHeader("About")
            }
            item {
                AboutCard()
            }

            lastError?.let { error ->
                item {
                    ErrorBanner(message = error)
                }
            }
        }
    }

    // Confirmation Dialogs
    if (showEmergencyLockConfirm.value) {
        ConfirmDialog(
            title = "Emergency Lock",
            message = "This will immediately destroy all encryption keys and lock the vault. This action cannot be undone without biometric authentication and recovery.",
            confirmText = "LOCK VAULT",
            confirmColor = Color(0xFFC90016),
            onConfirm = { viewModel.triggerEmergencyLock(); showEmergencyLockConfirm.value = false },
            onDismiss = { showEmergencyLockConfirm.value = false }
        )
    }

    if (showRotateConfirm.value) {
        ConfirmDialog(
            title = "Rotate All Keys",
            message = "This will generate new encryption keys for all active credentials and re-encrypt them. This operation cannot be undone.",
            confirmText = "ROTATE KEYS",
            confirmColor = MaterialTheme.colorScheme.tertiary,
            onConfirm = { viewModel.rotateAllCredentialKeys(); showRotateConfirm.value = false },
            onDismiss = { showRotateConfirm.value = false }
        )
    }

    if (showWipeConfirm.value) {
        ConfirmDialog(
            title = "Wipe All Data",
            message = "This will permanently delete ALL credentials, audit logs, and configurations. This action is IRREVERSIBLE.",
            confirmText = "WIPE EVERYTHING",
            confirmColor = Color(0xFFFF0000),
            onConfirm = { viewModel.wipeAllData(); showWipeConfirm.value = false },
            onDismiss = { showWipeConfirm.value = false }
        )
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
}

@Composable
fun IdentityCard(config: com.cowlsly.sovereignvault.data.model.IdentityConfig?) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(painterResource(R.drawable.ic_person), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 16.dp))
                Column {
                    Text(config?.userName ?: "Shane Cowl", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(config?.userEmail ?: "Cowlsly.Me@Gmail.Com", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(config?.organization ?: "Cowlsly Labs", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun SecurityCard(
    keyManagerHealth: SettingsViewModel.KeyManagerHealth?,
    onEmergencyLock: () -> Unit,
    onRotateKeys: () -> Unit,
    onWipeData: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Keystore Status", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                SecurityStatusItem(
                    "Hardware-Backed",
                    keyManagerHealth?.isHardwareBacked == true,
                    painterResource(R.drawable.ic_security)
                )
                SecurityStatusItem(
                    "Emergency Locked",
                    keyManagerHealth?.isEmergencyLocked == true,
                    painterResource(R.drawable.ic_lock)
                )
                SecurityStatusItem(
                    "Credential Keys",
                    (keyManagerHealth?.credentialKeyCount ?: 0) > 0,
                    painterResource(R.drawable.ic_key)
                )
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            
            Text("Key Count: ${keyManagerHealth?.credentialKeyCount ?: 0}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onRotateKeys, modifier = Modifier.weight(1f), colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)) {
                    Text("Rotate Keys", fontSize = 12.sp)
                }
                androidx.compose.material3.OutlinedButton(onClick = onEmergencyLock, modifier = Modifier.weight(1f), colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC90016))) {
                    Text("Emergency Lock", fontSize = 12.sp)
                }
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
            
            androidx.compose.material3.OutlinedButton(onClick = onWipeData, modifier = Modifier.fillMaxWidth(), colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF0000))) {
                Text("WIPE ALL DATA", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun RowScope.SecurityStatusItem(label: String, status: Boolean, icon: Painter) {
    Column(modifier = Modifier.weight(1f).padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = if (status) Color(0xFF00A86B) else Color(0xFFC90016), modifier = Modifier.size(28.dp))
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 4.dp))
        Text(if (status) "Yes" else "No", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (status) Color(0xFF00A86B) else Color(0xFFC90016))
        Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
fun BiometricCard(config: com.cowlsly.sovereignvault.data.model.IdentityConfig?) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Biometric Authentication", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Use fingerprint/face unlock for sensitive operations", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                androidx.compose.material3.Switch(
                    checked = config?.biometricEnabled ?: true,
                    onCheckedChange = { /* TODO: Update config */ }
                )
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Require Auth for Sensitive Ops", fontSize = 14.sp)
                    Text("Prompt for biometric when accessing credentials", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                androidx.compose.material3.Switch(
                    checked = config?.requireAuthForSensitive ?: true,
                    onCheckedChange = { /* TODO */ }
                )
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Auto-Lock Timeout", fontSize = 14.sp)
                    Text("Lock vault after inactivity", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("${config?.autoLockTimeoutMinutes ?: 5} min", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun AuditSettingsCard(config: com.cowlsly.sovereignvault.data.model.IdentityConfig?) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Audit Log Retention", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Days to keep audit logs before auto-cleanup", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("${config?.auditLogRetentionDays ?: 90} days", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Notifications", fontSize = 14.sp)
                    Text("Receive notifications for security events", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                androidx.compose.material3.Switch(
                    checked = config?.notificationsEnabled ?: true,
                    onCheckedChange = { /* TODO */ }
                )
            }
        }
    }
}

@Composable
fun AdvancedCard(onExportData: () -> Unit, onImportData: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Data Management", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.OutlinedButton(onClick = onExportData, modifier = Modifier.weight(1f)) {
                    Text("Export All Data", fontSize = 12.sp)
                }
                androidx.compose.material3.OutlinedButton(onClick = onImportData, modifier = Modifier.weight(1f)) {
                    Text("Import Data", fontSize = 12.sp)
                }
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            
            Text("Debug", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.OutlinedButton(onClick = { /* TODO: View logs */ }, modifier = Modifier.weight(1f)) {
                    Text("View Logs", fontSize = 12.sp)
                }
                androidx.compose.material3.OutlinedButton(onClick = { /* TODO: Debug menu */ }, modifier = Modifier.weight(1f)) {
                    Text("Debug Menu", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun AboutCard() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(painterResource(R.drawable.ic_app_icon), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(64.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))
            Text("Sovereign Vault", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Version 1.0.0", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
            Text("Cowlsly Labs", fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
            Text("Shane Cowl • Northam, Western Australia", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            Text("A sovereign credential vault with AI agent integration, local threat detection, and zero-trust architecture.", 
                fontSize = 12.sp, 
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp))
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    confirmColor: Color,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
            Column(modifier = Modifier.padding(24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = confirmColor)
                Text(message, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = confirmColor)
                    ) {
                        Text(confirmText, fontSize = 14.sp)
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
fun ErrorBanner(message: String) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(message, color = MaterialTheme.colorScheme.onErrorContainer, fontSize = 14.sp)
            Icon(painterResource(R.drawable.ic_warning), contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun VerdroneCompanionCard() {
    val context = LocalContext.current
    var availability by remember { mutableStateOf(VerdroneDiscovery.availability(context)) }
    val status = when (availability) {
        VerdroneCompanion.Availability.AVAILABLE -> "Detected (not paired or authorized)"
        VerdroneCompanion.Availability.DISABLED -> "Detected but disabled"
        VerdroneCompanion.Availability.NOT_VISIBLE -> "Not installed or not visible"
        VerdroneCompanion.Availability.UNSUPPORTED_ANDROID -> "Android 11 or later required"
        VerdroneCompanion.Availability.UNKNOWN -> "Availability unknown"
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Verdrone companion", fontWeight = FontWeight.Bold)
            Text(status)
            Text("Discovery only. No credential sharing or authenticated connection is enabled.", fontSize = 12.sp)
            androidx.compose.material3.OutlinedButton(onClick = { availability = VerdroneDiscovery.availability(context) }) {
                Text("Refresh status")
            }
        }
    }
}
