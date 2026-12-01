package com.cowlsly.sovereignvault.ui.vault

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cowlsly.sovereignvault.R
import com.cowlsly.sovereignvault.ui.theme.Theme.SovereignVaultTheme
import kotlinx.coroutines.launch

@Composable
fun VaultScreen(
    viewModel: VaultViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
    val credentials by viewModel.credentials.observeAsState(emptyList())
    val isLoading by viewModel.isLoading.observeAsState(false)
    val isEncrypting by viewModel.isEncrypting.observeAsState(false)
    val isDecrypting by viewModel.isDecrypting.observeAsState(false)
    val lastError by viewModel.lastError.observeAsState()

    val showAddDialog = remember { mutableStateOf(false) }
    val newAlias = remember { mutableStateOf("") }
    val newType = remember { mutableStateOf(com.cowlsly.sovereignvault.data.model.CredentialType.GCP_SERVICE_ACCOUNT) }
    val newProvider = remember { mutableStateOf("") }
    val newValue = remember { mutableStateOf("") }
    val newMetadata = remember { mutableStateOf("") }
    val newExpiresAt = remember { mutableStateOf<Long?>(null) }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TopAppBar(
            title = { Text("Credential Vault", fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back") } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = SovereignVaultTheme.colorScheme.surfaceContainer),
            actions = {
                IconButton(onClick = { showAddDialog.value = true }) {
                    Icon(painterResource(R.drawable.ic_add), contentDescription = "Add Credential")
                }
            }
        )

        // Stats row
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            VaultStatCard("Total", credentials.size.toString(), painterResource(R.drawable.ic_credential), SovereignVaultTheme.colorScheme.primary)
            VaultStatCard("Active", credentials.count { it.status == com.cowlsly.sovereignvault.data.model.CredentialStatus.ACTIVE }.toString(), painterResource(R.drawable.ic_check_circle), Color(0xFF00A86B))
            VaultStatCard("Expired", credentials.count { it.status == com.cowlsly.sovereignvault.data.model.CredentialStatus.EXPIRED }.toString(), painterResource(R.drawable.ic_warning), Color(0xFFFFA500))
            VaultStatCard("Revoked", credentials.count { it.status == com.cowlsly.sovereignvault.data.model.CredentialStatus.REVOKED }.toString(), painterResource(R.drawable.ic_error), SovereignVaultTheme.colorScheme.error)
        }

        // Credential list
        Card(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            if (credentials.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(painterResource(R.drawable.ic_credential_off), contentDescription = null, tint = SovereignVaultTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(64.dp))
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
                        Text("No credentials stored", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
                        Text("Add your first credential alias", fontSize = 14.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)) {
                    items(credentials) { credential ->
                        CredentialRow(
                            credential = credential,
                            onResolve = { viewModel.resolveCredential(credential.alias, "system", java.util.UUID.randomUUID().toString()) },
                            onRotate = { viewModel.rotateCredentialKey(credential.alias) },
                            onDelete = { viewModel.deleteCredential(credential.alias) }
                        )
                    }
                }
            }
        }

        lastError?.let { error ->
            ErrorBanner(message = error)
        }
    }

    // Add Credential Dialog
    if (showAddDialog.value) {
        AddCredentialDialog(
            onDismiss = { showAddDialog.value = false },
            onAdd = { alias, type, provider, value, metadata, expiresAt ->
                val encrypted = com.cowlsly.sovereignvault.security.KeyManager.init(viewModel.credentialRepository as Any).encryptCredential(alias, value)
                viewModel.addCredential(alias, type, provider.ifBlank { null }, encrypted, metadata.ifBlank { null }, expiresAt)
                showAddDialog.value = false
            },
            alias = newAlias,
            type = newType,
            provider = newProvider,
            value = newValue,
            metadata = newMetadata,
            expiresAt = newExpiresAt
        )
    }
}

@Composable
fun VaultStatCard(label: String, value: String, icon: ImageVector, color: Color) {
    Card(modifier = Modifier.fillMaxWidth().weight(1f).padding(8.dp)) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = color)
            Text(label, fontSize = 12.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun CredentialRow(
    credential: com.cowlsly.sovereignvault.data.model.CredentialAlias,
    onResolve: () -> Unit,
    onRotate: () -> Unit,
    onDelete: () -> Unit
) {
    val statusColor = when (credential.status) {
        com.cowlsly.sovereignvault.data.model.CredentialStatus.ACTIVE -> Color(0xFF00A86B)
        com.cowlsly.sovereignvault.data.model.CredentialStatus.EXPIRED -> Color(0xFFFFA500)
        com.cowlsly.sovereignvault.data.model.CredentialStatus.REVOKED -> SovereignVaultTheme.colorScheme.error
        com.cowlsly.sovereignvault.data.model.CredentialStatus.PENDING -> Color(0xFF888888)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SovereignVaultTheme.colorScheme.surfaceContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(credential.alias, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("${credential.credentialType.displayName} • ${credential.providerId ?: "No provider"}", fontSize = 12.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
                }
                Row {
                    androidx.compose.material3.Text(
                        text = credential.status.displayName,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp).background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    )
                    if (credential.expiresAt != null) {
                        Text("Expires: ${formatTimestamp(credential.expiresAt!!)}", fontSize = 10.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(end = 16.dp))
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onResolve, modifier = Modifier.weight(1f)) {
                    Text("Resolve", fontSize = 12.sp)
                }
                androidx.compose.material3.OutlinedButton(onClick = onRotate, modifier = Modifier.weight(1f)) {
                    Text("Rotate Key", fontSize = 12.sp)
                }
                androidx.compose.material3.OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f), colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = SovereignVaultTheme.colorScheme.error)) {
                    Text("Delete", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun AddCredentialDialog(
    onDismiss: () -> Unit,
    onAdd: (String, com.cowlsly.sovereignvault.data.model.CredentialType, String, String, String, Long?) -> Unit,
    alias: androidx.compose.runtime.MutableState<String>,
    type: androidx.compose.runtime.MutableState<com.cowlsly.sovereignvault.data.model.CredentialType>,
    provider: androidx.compose.runtime.MutableState<String>,
    value: androidx.compose.runtime.MutableState<String>,
    metadata: androidx.compose.runtime.MutableState<String>,
    expiresAt: androidx.compose.runtime.MutableState<Long?>
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
            Column(modifier = Modifier.padding(24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Add Credential", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                
                TextField(value = alias.value, onValueChange = { alias.value = it }, label = { Text("Alias") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                
                androidx.compose.material3.DropdownMenu(
                    expanded = false,
                    onDismissRequest = {},
                    content = {}
                )
                
                TextField(value = provider.value, onValueChange = { provider.value = it }, label = { Text("Provider ID (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                
                TextField(value = value.value, onValueChange = { value.value = it }, label = { Text("Credential Value") }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = androidx.compose.material3.PasswordVisualTransformation())
                
                TextField(value = metadata.value, onValueChange = { metadata.value = it }, label = { Text("Metadata JSON (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onAdd(alias.value, type.value, provider.value, value.value, metadata.value, expiresAt.value) }, modifier = Modifier.weight(1f)) {
                        Text("Add", fontSize = 14.sp)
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
    Card(modifier = Modifier.fillMaxWidth().padding(16.dp), colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = SovereignVaultTheme.colorScheme.errorContainer)) {
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(message, color = SovereignVaultTheme.colorScheme.onErrorContainer, fontSize = 14.sp)
            Icon(painterResource(R.drawable.ic_warning), contentDescription = "Error", tint = SovereignVaultTheme.colorScheme.error)
        }
    }
}

fun formatTimestamp(timestamp: Long): String {
    val diff = timestamp - System.currentTimeMillis()
    return when {
        diff < 86400000 -> "Today"
        diff < 604800000 -> "${diff / 86400000} days"
        else -> java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(java.util.Date(timestamp))
    }
}