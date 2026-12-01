package com.cowlsly.sovereignvault.ui.integration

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
fun IntegrationScreen(
    viewModel: IntegrationViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
    val shizukuStatus by viewModel.shizukuStatus.observeAsState()
    val termuxStatus by viewModel.termuxStatus.observeAsState()
    val pcapdroidStatus by viewModel.pcapdroidStatus.observeAsState()
    val allVerified by viewModel.allVerified.observeAsState(false)
    val isVerifying by viewModel.isVerifying.observeAsState(false)
    val lastError by viewModel.lastError.observeAsState()

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TopAppBar(
            title = { Text("Tool Integrations", fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back") } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = SovereignVaultTheme.colorScheme.surfaceContainer),
            actions = {
                IconButton(onClick = { viewModel.verifyAll() }, enabled = !isVerifying) {
                    if (isVerifying) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = SovereignVaultTheme.colorScheme.onPrimary)
                    } else {
                        Icon(painterResource(R.drawable.ic_refresh), contentDescription = "Verify")
                    }
                }
            }
        )

        // Overall Status
        IntegrationOverallStatusCard(allVerified = allVerified, lastVerified = viewModel.verificationResult.value?.timestamp ?: 0)

        // Shizuku Card
        IntegrationCard(
            title = "Shizuku",
            subtitle = "ADB/Root shell access for privileged operations",
            icon = painterResource(R.drawable.ic_shizuku),
            status = shizukuStatus?.status ?: com.cowlsly.sovereignvault.data.model.IntegrationStatus.UNKNOWN,
            details = buildShizukuDetails(shizukuStatus),
            onLaunch = { viewModel.getShizukuLaunchIntent()?.let { startActivity(it) } },
            onSettings = { viewModel.getShizukuSettingsIntent()?.let { startActivity(it) } },
            isVerifying = isVerifying
        )

        // Termux Card
        IntegrationCard(
            title = "Termux",
            subtitle = "Linux environment for scripting and automation",
            icon = painterResource(R.drawable.ic_termux),
            status = termuxStatus?.status ?: com.cowlsly.sovereignvault.data.model.IntegrationStatus.UNKNOWN,
            details = buildTermuxDetails(termuxStatus),
            onLaunch = { viewModel.getTermuxLaunchIntent()?.let { startActivity(it) } },
            onSettings = { viewModel.getTermuxSettingsIntent()?.let { startActivity(it) } },
            isVerifying = isVerifying
        )

        // PCAPdroid Card
        IntegrationCard(
            title = "PCAPdroid",
            subtitle = "Network traffic capture and analysis",
            icon = painterResource(R.drawable.ic_pcapdroid),
            status = pcapdroidStatus?.status ?: com.cowlsly.sovereignvault.data.model.IntegrationStatus.UNKNOWN,
            details = buildPcapdroidDetails(pcapdroidStatus),
            onLaunch = { viewModel.getPcapdroidLaunchIntent()?.let { startActivity(it) } },
            onSettings = { viewModel.getPcapdroidSettingsIntent()?.let { startActivity(it) } },
            isVerifying = isVerifying
        )

        lastError?.let { error ->
            ErrorBanner(message = error)
        }
    }
}

@Composable
fun IntegrationOverallStatusCard(allVerified: Boolean, lastVerified: Long) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (allVerified) 
                Color(0xFF00A86B).copy(alpha = 0.1f) 
            else 
                Color(0xFFFFA500).copy(alpha = 0.1f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (allVerified) "All Integrations Verified" else "Some Integrations Need Attention",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (allVerified) Color(0xFF00A86B) else Color(0xFFFFA500)
                    )
                    if (lastVerified > 0) {
                        Text("Last verified: ${formatTimestamp(lastVerified)}", fontSize = 12.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun IntegrationCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    status: com.cowlsly.sovereignvault.data.model.IntegrationStatus,
    details: List<String>,
    onLaunch: () -> Unit,
    onSettings: () -> Unit,
    isVerifying: Boolean
) {
    val (statusText, statusColor, statusIcon) = when (status) {
        com.cowlsly.sovereignvault.data.model.IntegrationStatus.VERIFIED -> "Verified" to Color(0xFF00A86B) to painterResource(R.drawable.ic_check_circle)
        com.cowlsly.sovereignvault.data.model.IntegrationStatus.INSTALLED -> "Installed" to Color(0xFFFFA500) to painterResource(R.drawable.ic_info)
        com.cowlsly.sovereignvault.data.model.IntegrationStatus.NOT_INSTALLED -> "Not Installed" to SovereignVaultTheme.colorScheme.error to painterResource(R.drawable.ic_error)
        com.cowlsly.sovereignvault.data.model.IntegrationStatus.OUTDATED -> "Outdated" to Color(0xFFFFA500) to painterResource(R.drawable.ic_warning)
        com.cowlsly.sovereignvault.data.model.IntegrationStatus.PERMISSION_DENIED -> "Permission Denied" to SovereignVaultTheme.colorScheme.error to painterResource(R.drawable.ic_lock)
        com.cowlsly.sovereignvault.data.model.IntegrationStatus.NOT_RUNNING -> "Not Running" to Color(0xFF888888) to painterResource(R.drawable.ic_pause_circle)
        com.cowlsly.sovereignvault.data.model.IntegrationStatus.ERROR -> "Error" to SovereignVaultTheme.colorScheme.error to painterResource(R.drawable.ic_error)
        else -> "Unknown" to SovereignVaultTheme.colorScheme.onSurfaceVariant to painterResource(R.drawable.ic_help)
    }

    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null, tint = SovereignVaultTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(subtitle, fontSize = 12.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(16.dp))
                        Text(statusText, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = statusColor)
                    }
                }
            }

            if (details.isNotEmpty()) {
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    details.forEach { detail ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null, tint = SovereignVaultTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp).padding(end = 8.dp))
                            Text(detail, fontSize = 12.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onLaunch, modifier = Modifier.weight(1f), enabled = status != com.cowlsly.sovereignvault.data.model.IntegrationStatus.NOT_INSTALLED) {
                    Text("Launch", fontSize = 14.sp)
                }
                androidx.compose.material3.OutlinedButton(onClick = onSettings, modifier = Modifier.weight(1f)) {
                    Text("Settings", fontSize = 14.sp)
                }
            }
        }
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

private fun buildShizukuDetails(status: com.cowlsly.sovereignvault.data.model.ShizukuStatus?): List<String> {
    return buildList {
        status?.let {
            if (it.versionCode > 0) add("Version: ${it.versionName} (${it.versionCode})")
            if (it.apiLevel > 0) add("API Level: ${it.apiLevel}")
            add("Running: ${if (it.isRunning) "Yes" else "No"}")
            add("Permission: ${if (it.hasPermission) "Granted" else "Not Granted"}")
        }
    }
}

private fun buildTermuxDetails(status: com.cowlsly.sovereignvault.data.model.TermuxStatus?): List<String> {
    return buildList {
        status?.let {
            if (it.versionCode > 0) add("Version: ${it.versionName} (${it.versionCode})")
            add("Termux:API: ${if (it.hasApi) "Installed (v${it.apiVersion})" else "Not Installed"}")
            add("Termux:Boot: ${if (it.hasBoot) "Installed" else "Not Installed"}")
            add("Executable: ${if (it.canExecute) "Yes" else "No"}")
            if (it.homePath.isNotBlank()) add("Home: ${it.homePath}")
        }
    }
}

private fun buildPcapdroidDetails(status: com.cowlsly.sovereignvault.data.model.PcapdroidStatus?): List<String> {
    return buildList {
        status?.let {
            if (it.versionCode > 0) add("Version: ${it.versionName} (${it.versionCode})")
            add("VPN Prepared: ${if (it.vpnPrepared) "Yes" else "No"}")
            add("Capturing: ${if (it.isCapturing) "Yes" else "No"}")
        }
    }
}

fun formatTimestamp(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 60000 -> "${diff / 1000}s ago"
        diff < 3600000 -> "${diff / 60000}m ago"
        else -> "${diff / 3600000}h ago"
    }
}

// Helper to start activity from compose
@Composable
fun startActivity(intent: android.content.Intent) {
    androidx.compose.ui.platform.LocalContext.current.startActivity(intent)
}