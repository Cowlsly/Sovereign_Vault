package com.cowlsly.sovereignvault.ui.agents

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
fun AgentsScreen(
    viewModel: AgentsViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
    val agents by viewModel.agents.observeAsState(emptyList())
    val isLoading by viewModel.isLoading.observeAsState(false)
    val lastError by viewModel.lastError.observeAsState()

    val showAddDialog = remember { mutableStateOf(false) }
    val newName = remember { mutableStateOf("") }
    val newDescription = remember { mutableStateOf("") }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TopAppBar(
            title = { Text("AI Agents", fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back") } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = SovereignVaultTheme.colorScheme.surfaceContainer),
            actions = {
                IconButton(onClick = { showAddDialog.value = true }) {
                    Icon(painterResource(R.drawable.ic_add), contentDescription = "Add Agent")
                }
            }
        )

        // Stats row
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            AgentStatCard("Total", agents.size.toString(), painterResource(R.drawable.ic_agent), SovereignVaultTheme.colorScheme.primary)
            AgentStatCard("Active", agents.count { it.status == com.cowlsly.sovereignvault.data.model.AgentStatus.ACTIVE }.toString(), painterResource(R.drawable.ic_check_circle), Color(0xFF00A86B))
            AgentStatCard("Inactive", agents.count { it.status == com.cowlsly.sovereignvault.data.model.AgentStatus.INACTIVE }.toString(), painterResource(R.drawable.ic_pause_circle), Color(0xFF888888))
            AgentStatCard("Revoked", agents.count { it.status == com.cowlsly.sovereignvault.data.model.AgentStatus.REVOKED }.toString(), painterResource(R.drawable.ic_error), SovereignVaultTheme.colorScheme.error)
        }

        // Agent list
        Card(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            if (agents.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(painterResource(R.drawable.ic_agent_off), contentDescription = null, tint = SovereignVaultTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(64.dp))
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
                        Text("No agents configured", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
                        Text("Create an AI agent identity to grant scoped access", fontSize = 14.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)) {
                    items(agents) { agent ->
                        AgentRow(
                            agent = agent,
                            onToggle = { viewModel.toggleAgentStatus(agent) },
                            onRevoke = { viewModel.revokeAgent(agent.id) },
                            onDelete = { viewModel.deleteAgent(agent.id) }
                        )
                    }
                }
            }
        }

        lastError?.let { error ->
            ErrorBanner(message = error)
        }
    }

    // Add Agent Dialog
    if (showAddDialog.value) {
        AddAgentDialog(
            onDismiss = { showAddDialog.value = false },
            onAdd = { name, description ->
                val permissions = mapOf(
                    "google-cloud" to listOf(com.cowlsly.sovereignvault.data.model.PermissionScope.READ, com.cowlsly.sovereignvault.data.model.PermissionScope.LIST),
                    "*" to listOf(com.cowlsly.sovereignvault.data.model.PermissionScope.READ)
                )
                viewModel.createAgent(name, description, permissions)
                showAddDialog.value = false
            },
            name = newName,
            description = newDescription
        )
    }
}

@Composable
fun AgentStatCard(label: String, value: String, icon: ImageVector, color: Color) {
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
fun AgentRow(
    agent: com.cowlsly.sovereignvault.data.model.AgentIdentity,
    onToggle: () -> Unit,
    onRevoke: () -> Unit,
    onDelete: () -> Unit
) {
    val statusColor = when (agent.status) {
        com.cowlsly.sovereignvault.data.model.AgentStatus.ACTIVE -> Color(0xFF00A86B)
        com.cowlsly.sovereignvault.data.model.AgentStatus.INACTIVE -> Color(0xFF888888)
        com.cowlsly.sovereignvault.data.model.AgentStatus.REVOKED -> SovereignVaultTheme.colorScheme.error
        com.cowlsly.sovereignvault.data.model.AgentStatus.EXPIRED -> Color(0xFFFFA500)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SovereignVaultTheme.colorScheme.surfaceContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(agent.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(agent.description, fontSize = 12.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                }
                Row {
                    androidx.compose.material3.Text(
                        text = agent.status.displayName,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp).background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    )
                    if (agent.expiresAt != null) {
                        Text("Expires: ${formatTimestamp(agent.expiresAt!!)}", fontSize = 10.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(end = 16.dp))
                    }
                }
            }

            // Permissions summary
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                agent.permissions.forEach { (provider, scopes) ->
                    androidx.compose.material3.Chip(
                        onClick = {},
                        modifier = Modifier.wrapContentSize(),
                        colors = androidx.compose.material3.ChipDefaults.chipColors(
                            containerColor = SovereignVaultTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Text("$provider: ${scopes.joinToString(", ") { it.displayName }}", fontSize = 10.sp)
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onToggle,
                    modifier = Modifier.weight(1f),
                    colors = if (agent.status == com.cowlsly.sovereignvault.data.model.AgentStatus.ACTIVE)
                        androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFF888888))
                    else
                        androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFF00A86B))
                ) {
                    Text(if (agent.status == com.cowlsly.sovereignvault.data.model.AgentStatus.ACTIVE) "Deactivate" else "Activate", fontSize = 12.sp)
                }
                androidx.compose.material3.OutlinedButton(onClick = onRevoke, modifier = Modifier.weight(1f), colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = SovereignVaultTheme.colorScheme.error)) {
                    Text("Revoke", fontSize = 12.sp)
                }
                androidx.compose.material3.OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f), colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = SovereignVaultTheme.colorScheme.error)) {
                    Text("Delete", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun AddAgentDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit,
    name: androidx.compose.runtime.MutableState<String>,
    description: androidx.compose.runtime.MutableState<String>
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
            Column(modifier = Modifier.padding(24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Create Agent", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                
                androidx.compose.material3.TextField(
                    value = name.value, 
                    onValueChange = { name.value = it }, 
                    label = { Text("Agent Name") }, 
                    modifier = Modifier.fillMaxWidth(), 
                    singleLine = true
                )
                
                androidx.compose.material3.TextField(
                    value = description.value, 
                    onValueChange = { description.value = it }, 
                    label = { Text("Description") }, 
                    modifier = Modifier.fillMaxWidth(), 
                    singleLine = true
                )
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onAdd(name.value, description.value) }, modifier = Modifier.weight(1f)) {
                        Text("Create", fontSize = 14.sp)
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