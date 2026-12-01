package com.cowlsly.sovereignvault.ui.providers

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
import androidx.compose.material3.TextField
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
fun ProvidersScreen(
    viewModel: ProvidersViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
    val providers by viewModel.providers.observeAsState(emptyList())
    val isLoading by viewModel.isLoading.observeAsState(false)
    val lastError by viewModel.lastError.observeAsState()

    val showConfigDialog = remember { mutableStateOf<com.cowlsly.sovereignvault.data.model.ProviderConfig?>(null) }
    val configJson = remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TopAppBar(
            title = { Text("Cloud Providers", fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back") } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = SovereignVaultTheme.colorScheme.surfaceContainer),
            actions = {
                IconButton(onClick = { viewModel.loadProviders() }) {
                    Icon(painterResource(R.drawable.ic_refresh), contentDescription = "Refresh")
                }
            }
        )

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(providers) { provider ->
                ProviderCard(
                    provider = provider,
                    onToggle = { viewModel.toggleProvider(provider) },
                    onTest = { viewModel.testProviderConnection(provider) },
                    onConfigure = { 
                        showConfigDialog.value = provider
                        configJson.value = provider.configJson?.toString() ?: "{}"
                    }
                )
            }
        }

        lastError?.let { error ->
            ErrorBanner(message = error)
        }
    }

    showConfigDialog.value?.let { provider ->
        ProviderConfigDialog(
            provider = provider,
            configJson = configJson,
            onDismiss = { showConfigDialog.value = null },
            onSave = { json ->
                viewModel.updateProviderConfig(provider, json)
                showConfigDialog.value = null
            }
        )
    }
}

@Composable
fun ProviderCard(
    provider: com.cowlsly.sovereignvault.data.model.ProviderConfig,
    onToggle: () -> Unit,
    onTest: () -> Unit,
    onConfigure: () -> Unit
) {
    val statusColor = when (provider.healthStatus) {
        "healthy" -> Color(0xFF00A86B)
        "unhealthy" -> Color(0xFFC90016)
        "degraded" -> Color(0xFFFFA500)
        else -> Color(0xFF888888)
    }
    val statusIcon = when (provider.healthStatus) {
        "healthy" -> painterResource(R.drawable.ic_check_circle)
        "unhealthy" -> painterResource(R.drawable.ic_error)
        "degraded" -> painterResource(R.drawable.ic_warning)
        else -> painterResource(R.drawable.ic_help)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SovereignVaultTheme.colorScheme.surfaceContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    getProviderIcon(provider.providerType),
                    contentDescription = null,
                    tint = if (provider.isEnabled) SovereignVaultTheme.colorScheme.primary else Color(0xFF888888),
                    modifier = Modifier.size(40.dp)
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(provider.providerType.displayName, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (provider.isEnabled) "Enabled" else "Disabled",
                        fontSize = 12.sp,
                        color = if (provider.isEnabled) Color(0xFF00A86B) else Color(0xFF888888)
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(16.dp))
                        Text(provider.healthStatus.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = statusColor)
                    }
                    if (provider.readOnly) {
                        Text("Read-Only", fontSize = 10.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.Switch(
                    checked = provider.isEnabled,
                    onCheckedChange = { onToggle() },
                    modifier = Modifier.weight(1f)
                )
                androidx.compose.material3.Text(text = if (provider.isEnabled) "Enabled" else "Disabled", fontSize = 14.sp)
                
                androidx.compose.material3.OutlinedButton(onClick = onTest, modifier = Modifier.weight(1f)) {
                    Text("Test", fontSize = 12.sp)
                }
                androidx.compose.material3.OutlinedButton(onClick = onConfigure, modifier = Modifier.weight(1f)) {
                    Text("Configure", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun ProviderConfigDialog(
    provider: com.cowlsly.sovereignvault.data.model.ProviderConfig,
    configJson: androidx.compose.runtime.MutableState<String>,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(modifier = Modifier.fillMaxWidth().padding(24.dp).height(500.dp)) {
            Column(modifier = Modifier.padding(24.dp).fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Configure ${provider.providerType.displayName}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) {
                        Icon(painterResource(R.drawable.ic_close), contentDescription = "Close")
                    }
                }
                
                androidx.compose.material3.TextField(
                    value = configJson.value,
                    onValueChange = { configJson.value = it },
                    label = { Text("Configuration JSON") },
                    modifier = Modifier.fillMaxSize(),
                    singleLine = false,
                    maxLines = 20,
                    keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions.Default.copy(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Text
                    )
                )
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onSave(configJson.value) }, modifier = Modifier.weight(1f)) {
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
fun ErrorBanner(message: String) {
    Card(modifier = Modifier.fillMaxWidth().padding(16.dp), colors = CardDefaults.cardColors(containerColor = SovereignVaultTheme.colorScheme.errorContainer)) {
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(message, color = SovereignVaultTheme.colorScheme.onErrorContainer, fontSize = 14.sp)
            Icon(painterResource(R.drawable.ic_warning), contentDescription = "Error", tint = SovereignVaultTheme.colorScheme.error)
        }
    }
}

fun getProviderIcon(providerType: com.cowlsly.sovereignvault.data.model.ProviderType): ImageVector = when (providerType) {
    com.cowlsly.sovereignvault.data.model.ProviderType.GOOGLE_CLOUD -> painterResource(R.drawable.ic_google_cloud)
    com.cowlsly.sovereignvault.data.model.ProviderType.AWS -> painterResource(R.drawable.ic_aws)
    com.cowlsly.sovereignvault.data.model.ProviderType.GITHUB -> painterResource(R.drawable.ic_github)
    com.cowlsly.sovereignvault.data.model.ProviderType.CLOUDFLARE -> painterResource(R.drawable.ic_cloudflare)
    com.cowlsly.sovereignvault.data.model.ProviderType.IONOS -> painterResource(R.drawable.ic_ionos)
    com.cowlsly.sovereignvault.data.model.ProviderType.SUPABASE -> painterResource(R.drawable.ic_supabase)
}