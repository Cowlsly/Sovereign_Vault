package com.cowlsly.sovereignvault.ui.vault

import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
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
import androidx.compose.ui.input.keyboard.KeyboardType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cowlsly.sovereignvault.R
import com.cowlsly.sovereignvault.data.model.AgentIdentity
import com.cowlsly.sovereignvault.data.model.CredentialAlias
import com.cowlsly.sovereignvault.data.model.CredentialStatus
import com.cowlsly.sovereignvault.data.model.CredentialType
import com.cowlsly.sovereignvault.ui.theme.Theme.SovereignVaultTheme
import kotlinx.coroutines.launch

@Composable
fun VaultScreen(
    viewModel: VaultViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
    val credentials by viewModel.credentials.observeAsState(emptyList())
    val agents by viewModel.agents.observeAsState(emptyList())
    val isLoading by viewModel.isLoading.observeAsState(false)
    val isEncrypting by viewModel.isEncrypting.observeAsState(false)
    val isDecrypting by viewModel.isDecrypting.observeAsState(false)
    val lastError by viewModel.lastError.observeAsState()

    val showAddDialog = remember { mutableStateOf(false) }
    val showRevealDialog = remember { mutableStateOf(false) }
    val revealCredentialId = remember { mutableStateOf<String?>(null) }
    val newAlias = remember { mutableStateOf("") }
    val newType = remember { mutableStateOf(CredentialType.API_KEY) }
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

    // Only show the 6 standard Cowlsly agents (the ones you named)
    val standardAgents = agents.filter { it.agentId in listOf(
        "vaelor-ai", "marla-ai", "ussylia-ai", "summer-ai", "sascha-ai", "keryvik-ai"
    ) }.sortedBy { it.agentId }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TopAppBar(
            title = { Text("Sovereign Vault", fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back") } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = SovereignVaultTheme.colorScheme.surfaceContainer),
            actions = {
                IconButton(onClick = { showAddDialog.value = true }) {
                    Icon(painterResource(R.drawable.ic_add), contentDescription = "Add Secret")
                }
            }
        )

        // Stats row
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            VaultStatCard("Total", credentials.size.toString(), painterResource(R.drawable.ic_credential), SovereignVaultTheme.colorScheme.primary)
            VaultStatCard("Active", credentials.count { it.status == CredentialStatus.ACTIVE }.toString(), painterResource(R.drawable.ic_check_circle), Color(0xFF00A86B))
            VaultStatCard("Expired", credentials.count { it.status == CredentialStatus.EXPIRED }.toString(), painterResource(R.drawable.ic_warning), Color(0xFFFFA500))
            VaultStatCard("Revoked", credentials.count { it.status == CredentialStatus.REVOKED }.toString(), painterResource(R.drawable.ic_error), SovereignVaultTheme.colorScheme.error)
        }

        // Legend row for agent columns
        AgentLegendRow(agents = standardAgents)

        // Credential list with access matrix
        Card(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            if (credentials.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(painterResource(R.drawable.ic_credential_off), contentDescription = null, tint = SovereignVaultTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(64.dp))
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
                        Text("No secrets stored", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
                        Text("Add your first secret (API key, password, token, etc.)", fontSize = 14.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 8.dp)
                ) {
                    items(credentials) { credential ->
                        CredentialMatrixRow(
                            credential = credential,
                            agents = standardAgents,
                            onToggle = { agentId, enabled ->
                                viewModel.toggleAgentAccess(credential.id.toString(), agentId, enabled)
                            },
                            onReveal = { revealCredentialId.value = credential.id.toString(); showRevealDialog.value = true },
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

    // Add Secret Dialog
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

    // Reveal Secret Dialog
    if (showRevealDialog.value && revealCredentialId.value != null) {
        val credential = credentials.find { it.id.toString() == revealCredentialId.value }
        RevealCredentialDialog(
            onDismiss = { showRevealDialog.value = false; revealCredentialId.value = null },
            credential = credential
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

/**
 * The horizontal legend row showing agent avatars/names as column headers.
 */
@Composable
fun AgentLegendRow(agents: List<AgentIdentity>) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = SovereignVaultTheme.colorScheme.surfaceContainerHighest)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // First column: "Secret / Variable" label
            Text(
                "Secret / Variable",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SovereignVaultTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().weight(1f)
            )
            // One column per agent
            agents.forEach { agent ->
                AgentColumnHeader(agent = agent)
            }
        }
    }
}

@Composable
fun AgentColumnHeader(agent: AgentIdentity) {
    val statusColor = when (agent.status) {
        com.cowlsly.sovereignvault.data.model.AgentStatus.ACTIVE -> Color(0xFF00A86B)
        com.cowlsly.sovereignvault.data.model.AgentStatus.INACTIVE -> Color(0xFF888888)
        com.cowlsly.sovereignvault.data.model.AgentStatus.REVOKED -> SovereignVaultTheme.colorScheme.error
        com.cowlsly.sovereignvault.data.model.AgentStatus.EXPIRED -> Color(0xFFFFA500)
    }

    Column(
        modifier = Modifier.fillMaxWidth().weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
        ) {
            Icon(
                painterResource(R.drawable.ic_agent),
                contentDescription = agent.displayName,
                tint = statusColor,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 4.dp))
        Text(
            agent.displayName,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = statusColor,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

/**
 * One row in the matrix: secret on the left, 6 toggle switches for the agents.
 */
@Composable
fun CredentialMatrixRow(
    credential: CredentialAlias,
    agents: List<AgentIdentity>,
    onToggle: (String, Boolean) -> Unit,
    onReveal: () -> Unit,
    onRotate: () -> Unit,
    onDelete: () -> Unit
) {
    val statusColor = when (credential.status) {
        CredentialStatus.ACTIVE -> Color(0xFF00A86B)
        CredentialStatus.EXPIRED -> Color(0xFFFFA500)
        CredentialStatus.REVOKED -> SovereignVaultTheme.colorScheme.error
        CredentialStatus.PENDING -> Color(0xFF888888)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SovereignVaultTheme.colorScheme.surfaceContainer)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header row: secret name + status badge + reveal button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(credential.alias, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${credential.credentialType.displayName} • ${credential.providerId ?: "No provider"}",
                        fontSize = 11.sp,
                        color = SovereignVaultTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Text(
                        text = credential.status.displayName,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .background(statusColor.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                    )
                    if (credential.expiresAt != null) {
                        Text("Expires: ${formatTimestamp(credential.expiresAt!!)}", fontSize = 9.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onReveal) {
                        Icon(painterResource(R.drawable.ic_visibility), contentDescription = "Reveal secret", tint = SovereignVaultTheme.colorScheme.primary)
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))

            // The matrix: one row of toggle switches, one per agent
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left column: secret value preview (masked)
                Text(
                    "••••••••••••",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = SovereignVaultTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().weight(1f)
                )
                // One toggle per agent
                agents.forEach { agent ->
                    AgentAccessToggle(
                        agent = agent,
                        credentialId = credential.id.toString(),
                        // We need to fetch current state; for now default to false
                        // In production this would come from a Flow or cached map
                        enabled = false, // TODO: wire to actual access state
                        onToggle = onToggle
                    )
                }
            }

            // Action buttons at bottom
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onRotate, modifier = Modifier.weight(1f)) {
                    Text("Rotate", fontSize = 11.sp)
                }
                androidx.compose.material3.OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f), colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = SovereignVaultTheme.colorScheme.error)) {
                    Text("Delete", fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun AgentAccessToggle(
    agent: AgentIdentity,
    credentialId: String,
    enabled: Boolean,
    onToggle: (String, Boolean) -> Unit
) {
    Switch(
        checked = enabled,
        onCheckedChange = { onToggle(agent.agentId, it) },
        modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 4.dp),
        colors = androidx.compose.material3.SwitchDefaults.colors(
            thumbColor = if (enabled) Color(0xFF00A86B) else SovereignVaultTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            trackColor = if (enabled) Color(0xFF00A86B).copy(alpha = 0.3f) else SovereignVaultTheme.colorScheme.surfaceVariant
        )
    )
}

@Composable
fun AddCredentialDialog(
    onDismiss: () -> Unit,
    onAdd: (String, CredentialType, String, String, String, Long?) -> Unit,
    alias: androidx.compose.runtime.MutableState<String>,
    type: androidx.compose.runtime.MutableState<CredentialType>,
    provider: androidx.compose.runtime.MutableState<String>,
    value: androidx.compose.runtime.MutableState<String>,
    metadata: androidx.compose.runtime.MutableState<String>,
    expiresAt: androidx.compose.runtime.MutableState<Long?>
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
            Column(modifier = Modifier.padding(24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Add Secret", fontSize = 20.sp, fontWeight = FontWeight.Bold)

                androidx.compose.material3.TextField(
                    value = alias.value,
                    onValueChange = { alias.value = it },
                    label = { Text("Alias (e.g., STRIPE_API_KEY)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                androidx.compose.material3.TextField(
                    value = provider.value,
                    onValueChange = { provider.value = it },
                    label = { Text("Provider ID (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                androidx.compose.material3.TextField(
                    value = value.value,
                    onValueChange = { value.value = it },
                    label = { Text("Secret Value") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = androidx.compose.material3.PasswordVisualTransformation()
                )

                androidx.compose.material3.TextField(
                    value = metadata.value,
                    onValueChange = { metadata.value = it },
                    label = { Text("Metadata JSON (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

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
fun RevealCredentialDialog(
    onDismiss: () -> Unit,
    credential: CredentialAlias?
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
            Column(modifier = Modifier.padding(24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Secret Value", fontSize = 20.sp, fontWeight = FontWeight.Bold)

                credential?.let { cred ->
                    // Note: In production, you'd resolve through the broker here
                    // This just shows the alias name; actual decryption would need broker call
                    androidx.compose.material3.TextField(
                        value = "[Decrypt via broker — requires agent request]",
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        readOnly = true,
                        visualTransformation = androidx.compose.material3.PasswordVisualTransformation()
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
                    Text(
                        "Alias: ${cred.alias}\nType: ${cred.credentialType.displayName}\nStatus: ${cred.status.displayName}",
                        fontSize = 12.sp,
                        color = SovereignVaultTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    androidx.compose.material3.OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Close", fontSize = 14.sp)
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
