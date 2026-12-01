package com.cowlsly.sovereignvault.ui.audit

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
fun AuditScreen(
    viewModel: AuditViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
    val logs by viewModel.logs.observeAsState(emptyList())
    val stats by viewModel.stats.observeAsState(AuditViewModel.AuditStats(0, 0, 0, 0, 0, 0))
    val isLoading by viewModel.isLoading.observeAsState(false)
    val isExporting by viewModel.isExporting.observeAsState(false)
    val exportResult by viewModel.exportResult.observeAsState()
    val lastError by viewModel.lastError.observeAsState()
    val selectedAgent by viewModel.selectedAgent.observeAsState()
    val selectedStatus by viewModel.selectedStatus.observeAsState()
    val dateRangeHours by viewModel.dateRangeHours.observeAsState(24)
    val uniqueAgents = viewModel.getUniqueAgents()

    val showExportDialog = remember { mutableStateOf(false) }
    val exportFormat = remember { mutableStateOf(com.cowlsly.sovereignvault.data.model.AuditExportFormat.JSON) }
    val exportEncrypt = remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TopAppBar(
            title = { Text("Audit Log", fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back") } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = SovereignVaultTheme.colorScheme.surfaceContainer),
            actions = {
                IconButton(onClick = { viewModel.loadLogs() }) {
                    Icon(painterResource(R.drawable.ic_refresh), contentDescription = "Refresh")
                }
                IconButton(onClick = { showExportDialog.value = true }, enabled = !isExporting) {
                    Icon(painterResource(R.drawable.ic_download), contentDescription = "Export")
                }
            }
        )

        // Stats Cards
        AuditStatsCard(stats = stats)

        // Filters
        AuditFiltersCard(
            selectedAgent = selectedAgent,
            onAgentChange = { viewModel.setAgentFilter(it) },
            agents = uniqueAgents,
            selectedStatus = selectedStatus,
            onStatusChange = { viewModel.setStatusFilter(it) },
            dateRangeHours = dateRangeHours,
            onDateRangeChange = { viewModel.setDateRangeHours(it) },
            onClearFilters = { viewModel.clearFilters() }
        )

        // Log List
        Card(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (logs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(painterResource(R.drawable.ic_audit_off), contentDescription = null, tint = SovereignVaultTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(64.dp))
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
                        Text("No audit logs found", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
                        Text("Adjust filters or wait for activity", fontSize = 14.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
                ) {
                    items(logs) { log ->
                        AuditLogRow(log = log)
                    }
                }
            }
        }

        // Export Result
        exportResult?.let { result ->
            ExportResultBanner(
                result = result,
                onDismiss = { viewModel._exportResult.value = null }
            )
        }

        lastError?.let { error ->
            ErrorBanner(message = error)
        }
    }

    // Export Dialog
    if (showExportDialog.value) {
        ExportDialog(
            onDismiss = { showExportDialog.value = false },
            onExport = { format, encrypt ->
                viewModel.exportLogs(format, encrypt)
                showExportDialog.value = false
            },
            format = exportFormat,
            encrypt = exportEncrypt,
            isExporting = isExporting
        )
    }
}

@Composable
fun AuditStatsCard(stats: AuditViewModel.AuditStats) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AuditStatItem("Total", stats.total.toString(), painterResource(R.drawable.ic_audit), SovereignVaultTheme.colorScheme.primary)
        AuditStatItem("Success", stats.success.toString(), painterResource(R.drawable.ic_check_circle), Color(0xFF00A86B))
        AuditStatItem("Failed", stats.failed.toString(), painterResource(R.drawable.ic_error), Color(0xFFC90016))
        AuditStatItem("Success Rate", String.format("%.1f%%", stats.successRate), painterResource(R.drawable.ic_trending_up), SovereignVaultTheme.colorScheme.tertiary)
    }
}

@Composable
fun AuditStatItem(label: String, value: String, icon: ImageVector, color: Color) {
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
fun AuditFiltersCard(
    selectedAgent: String?,
    onAgentChange: (String?) -> Unit,
    agents: List<String>,
    selectedStatus: com.cowlsly.sovereignvault.data.model.OperationStatus?,
    onStatusChange: (com.cowlsly.sovereignvault.data.model.OperationStatus?) -> Unit,
    dateRangeHours: Int,
    onDateRangeChange: (Int) -> Unit,
    onClearFilters: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Filters", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                if (selectedAgent != null || selectedStatus != null || dateRangeHours != 24) {
                    androidx.compose.material3.TextButton(onClick = onClearFilters) {
                        Text("Clear All")
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Agent filter
                androidx.compose.material3.DropdownMenu(
                    expanded = false,
                    onDismissRequest = {},
                    content = {
                        androidx.compose.material3.DropdownMenuItem(
                            text = { Text("All Agents") },
                            onClick = { onAgentChange(null) }
                        )
                        agents.forEach { agent ->
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(agent) },
                                onClick = { onAgentChange(agent) }
                            )
                        }
                    }
                ) {
                    androidx.compose.material3.OutlinedTextField(
                        value = selectedAgent ?: "All Agents",
                        onValueChange = {},
                        label = { Text("Agent") },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        readOnly = true,
                        trailingIcon = { Icon(painterResource(R.drawable.ic_expand_more), contentDescription = null) }
                    )
                }

                // Status filter
                androidx.compose.material3.DropdownMenu(
                    expanded = false,
                    onDismissRequest = {},
                    content = {
                        androidx.compose.material3.DropdownMenuItem(
                            text = { Text("All Status") },
                            onClick = { onStatusChange(null) }
                        )
                        com.cowlsly.sovereignvault.data.model.OperationStatus.values().forEach { status ->
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(status.displayName) },
                                onClick = { onStatusChange(status) }
                            )
                        }
                    }
                ) {
                    androidx.compose.material3.OutlinedTextField(
                        value = selectedStatus?.displayName ?: "All Status",
                        onValueChange = {},
                        label = { Text("Status") },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        readOnly = true,
                        trailingIcon = { Icon(painterResource(R.drawable.ic_expand_more), contentDescription = null) }
                    )
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))

            // Date range
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Time Range:", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                androidx.compose.material3.SegmentedButton(
                    selected = dateRangeHours,
                    onClick = { onDateRangeChange(it) },
                    modifier = Modifier.weight(1f)
                ) {
                    androidx.compose.material3.SegmentedButtonItem(1, { Text("1h") })
                    androidx.compose.material3.SegmentedButtonItem(24, { Text("24h") })
                    androidx.compose.material3.SegmentedButtonItem(168, { Text("7d") })
                    androidx.compose.material3.SegmentedButtonItem(720, { Text("30d") })
                }
            }
        }
    }
}

@Composable
fun AuditLogRow(log: com.cowlsly.sovereignvault.data.model.AuditLog) {
    val statusColor = when (log.status) {
        com.cowlsly.sovereignvault.data.model.OperationStatus.SUCCESS -> Color(0xFF00A86B)
        com.cowlsly.sovereignvault.data.model.OperationStatus.WARNING -> Color(0xFFFFA500)
        com.cowlsly.sovereignvault.data.model.OperationStatus.FAILED -> Color(0xFFC90016)
        com.cowlsly.sovereignvault.data.model.OperationStatus.BLOCKED -> Color(0xFFFF0000)
        com.cowlsly.sovereignvault.data.model.OperationStatus.PARTIAL -> Color(0xFF00A86B).copy(alpha = 0.7f)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SovereignVaultTheme.colorScheme.surfaceContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(log.operationType, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text("${log.agentId} • ${formatTimestamp(log.timestamp)}", fontSize = 11.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    androidx.compose.material3.Text(
                        text = log.status.displayName,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp).background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    )
                    if (log.durationMs != null) {
                        Text("${log.durationMs}ms", fontSize = 10.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            if (log.errorDetails != null && log.errorDetails!!.isNotBlank()) {
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
                Text("Error: ${log.errorDetails}", fontSize = 11.sp, color = Color(0xFFC90016), fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
            }

            if (log.correlationId != null) {
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 4.dp))
                Text("Correlation: ${log.correlationId}", fontSize = 10.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun ExportResultBanner(
    result: com.cowlsly.sovereignvault.data.model.AuditExportResult,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF00A86B).copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Export Complete", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00A86B))
                Text("${result.recordCount} records • ${result.format.name}", fontSize = 12.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
                Text("Saved to: ${result.filePath}", fontSize = 10.sp, color = SovereignVaultTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onDismiss) {
                Icon(painterResource(R.drawable.ic_close), contentDescription = "Dismiss")
            }
        }
    }
}

@Composable
fun ExportDialog(
    onDismiss: () -> Unit,
    onExport: (com.cowlsly.sovereignvault.data.model.AuditExportFormat, Boolean) -> Unit,
    format: androidx.compose.runtime.MutableState<com.cowlsly.sovereignvault.data.model.AuditExportFormat>,
    encrypt: androidx.compose.runtime.MutableState<Boolean>,
    isExporting: Boolean
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
            Column(modifier = Modifier.padding(24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Export Audit Logs", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                
                Text("Format:", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    com.cowlsly.sovereignvault.data.model.AuditExportFormat.values().forEach { fmt ->
                        androidx.compose.material3.FilterChip(
                            selected = format.value == fmt,
                            onClick = { format.value = fmt },
                            label = { Text(fmt.name) }
                        )
                    }
                }
                
                androidx.compose.material3.Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.Checkbox(
                        checked = encrypt.value,
                        onCheckedChange = { encrypt.value = it }
                    )
                    Text("Encrypt export", fontSize = 14.sp)
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onExport(format.value, encrypt.value) },
                        modifier = Modifier.weight(1f),
                        enabled = !isExporting
                    ) {
                        if (isExporting) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = SovereignVaultTheme.colorScheme.onPrimary)
                        } else {
                            Text("Export", fontSize = 14.sp)
                        }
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

fun formatTimestamp(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 60000 -> "${diff / 1000}s ago"
        diff < 3600000 -> "${diff / 60000}m ago"
        else -> "${diff / 3600000}h ago"
    }
}