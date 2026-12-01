package com.cowlsly.sovereignvault.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cowlsly.sovereignvault.data.model.CredentialStatus
import com.cowlsly.sovereignvault.data.model.OperationStatus
import com.cowlsly.sovereignvault.data.repository.AgentRepository
import com.cowlsly.sovereignvault.data.repository.AuditRepository
import com.cowlsly.sovereignvault.data.repository.CredentialRepository
import com.cowlsly.sovereignvault.data.repository.ProviderRepository
import com.cowlsly.sovereignvault.defender.DefenderEngine
import com.cowlsly.sovereignvault.integration.IntegrationManager
import com.cowlsly.sovereignvault.security.KeyManager
import com.cowlsly.sovereignvault.util.AppLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val credentialRepository: CredentialRepository,
    private val agentRepository: AgentRepository,
    private val providerRepository: ProviderRepository,
    private val auditRepository: AuditRepository,
    private val defenderEngine: DefenderEngine,
    private val integrationManager: IntegrationManager,
    private val keyManager: KeyManager
) : ViewModel() {

    private val TAG = "DashboardViewModel"

    // State
    private val _stats = MutableStateFlow<DashboardStats>(DashboardStats())
    val stats = _stats.asStateFlow()

    private val _defenderStatus = MutableStateFlow<com.cowlsly.sovereignvault.defender.DefenderStatusReport?>(null)
    val defenderStatus = _defenderStatus.asStateFlow()

    private val _integrationHealth = MutableStateFlow<com.cowlsly.sovereignvault.integration.IntegrationHealth?>(null)
    val integrationHealth = _integrationHealth.asStateFlow()

    private val _keyManagerHealth = MutableStateFlow<KeyManagerHealth?>(null)
    val keyManagerHealth = _keyManagerHealth.asStateFlow()

    private val _recentActivity = MutableStateFlow<List<ActivityItem>>(emptyList())
    val recentActivity = _recentActivity.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError = _lastError.asStateFlow()

    init {
        AppLogger.info(TAG, "DashboardViewModel initialized")
        loadDashboard()
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _isLoading.value = true
            _lastError.value = null
            
            try {
                // Load all stats in parallel
                val credentialsDeferred = kotlinx.coroutines.async { loadCredentialStats() }
                val agentsDeferred = kotlinx.coroutines.async { loadAgentStats() }
                val providersDeferred = kotlinx.coroutines.async { loadProviderStats() }
                val auditDeferred = kotlinx.coroutines.async { loadAuditStats() }
                val defenderDeferred = kotlinx.coroutines.async { defenderEngine.getStatusReport() }
                val integrationDeferred = kotlinx.coroutines.async { integrationManager.getIntegrationHealth() }
                val keyManagerDeferred = kotlinx.coroutines.async { loadKeyManagerHealth() }
                val activityDeferred = kotlinx.coroutines.async { loadRecentActivity() }
                
                _stats.value = DashboardStats(
                    totalCredentials = credentialsDeferred.await(),
                    activeCredentials = loadActiveCredentialCount(),
                    expiredCredentials = loadExpiredCredentialCount(),
                    totalAgents = agentsDeferred.await(),
                    activeAgents = loadActiveAgentCount(),
                    totalProviders = providersDeferred.await(),
                    enabledProviders = loadEnabledProviderCount(),
                    healthyProviders = loadHealthyProviderCount(),
                    totalAuditLogs = auditDeferred.await(),
                    successfulOperations = loadSuccessfulOperationCount(),
                    failedOperations = loadFailedOperationCount()
                )
                
                _defenderStatus.value = defenderDeferred.await()
                _integrationHealth.value = integrationDeferred.await()
                _keyManagerHealth.value = keyManagerDeferred.await()
                _recentActivity.value = activityDeferred.await()
                
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to load dashboard", e)
                _lastError.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun loadCredentialStats(): Int = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        credentialRepository.getAllCredentials().first().size
    }

    private suspend fun loadActiveCredentialCount(): Int = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        credentialRepository.getAllCredentials().first().count { it.status == CredentialStatus.ACTIVE }
    }

    private suspend fun loadExpiredCredentialCount(): Int = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        credentialRepository.getAllCredentials().first().count { it.status == CredentialStatus.EXPIRED }
    }

    private suspend fun loadAgentStats(): Int = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        agentRepository.getAllAgents().first().size
    }

    private suspend fun loadActiveAgentCount(): Int = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        agentRepository.getAllAgents().first().count { it.isActive }
    }

    private suspend fun loadProviderStats(): Int = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        providerRepository.getAllProviders().first().size
    }

    private suspend fun loadEnabledProviderCount(): Int = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        providerRepository.getEnabledProviders().first().size
    }

    private suspend fun loadHealthyProviderCount(): Int = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        providerRepository.getEnabledProviders().first().count { it.healthStatus == "healthy" }
    }

    private suspend fun loadAuditStats(): Int = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        auditRepository.getLogsByDateRange(
            Instant.now().minus(24, ChronoUnit.HOURS),
            Instant.now()
        ).size
    }

    private suspend fun loadSuccessfulOperationCount(): Int = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        auditRepository.getLogsByDateRange(
            Instant.now().minus(24, ChronoUnit.HOURS),
            Instant.now()
        ).count { it.status == OperationStatus.SUCCESS }
    }

    private suspend fun loadFailedOperationCount(): Int = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        auditRepository.getLogsByDateRange(
            Instant.now().minus(24, ChronoUnit.HOURS),
            Instant.now()
        ).count { it.status == OperationStatus.FAILED }
    }

    private suspend fun loadKeyManagerHealth(): KeyManagerHealth = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        KeyManagerHealth(
            isHardwareBacked = keyManager.isHardwareBacked(),
            isEmergencyLocked = keyManager.isEmergencyLocked(),
            credentialKeyCount = keyManager.listCredentialAliases().size
        )
    }

    private suspend fun loadRecentActivity(): List<ActivityItem> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val logs = auditRepository.getLogsByDateRange(
            Instant.now().minus(1, ChronoUnit.HOURS),
            Instant.now()
        )
        logs.take(10).map { log ->
            ActivityItem(
                timestamp = log.timestamp,
                operation = log.operationType,
                agent = log.agentId,
                status = log.status,
                durationMs = log.durationMs
            )
        }
    }

    fun triggerEmergencyLock() {
        viewModelScope.launch {
            val success = keyManager.emergencyLock()
            if (success) {
                AppLogger.warn(TAG, "EMERGENCY LOCK TRIGGERED FROM DASHBOARD")
                loadDashboard()
            }
        }
    }

    fun refresh() {
        loadDashboard()
    }
}

data class DashboardStats(
    val totalCredentials: Int = 0,
    val activeCredentials: Int = 0,
    val expiredCredentials: Int = 0,
    val totalAgents: Int = 0,
    val activeAgents: Int = 0,
    val totalProviders: Int = 0,
    val enabledProviders: Int = 0,
    val healthyProviders: Int = 0,
    val totalAuditLogs: Int = 0,
    val successfulOperations: Int = 0,
    val failedOperations: Int = 0
) {
    val overallHealth: String
        get() {
            if (failedOperations > 0) return "Degraded"
            if (expiredCredentials > 0) return "Warning"
            if (enabledProviders == 0) return "Unconfigured"
            return "Healthy"
        }
    
    val healthColor: Int
        get() = when (overallHealth) {
            "Healthy" -> 0xFF00A86B // Emerald
            "Warning" -> 0xFFFFA500 // Amber
            "Degraded" -> 0xFFC90016 // Ruby
            "Unconfigured" -> 0xFF888888 // Gray
            else -> 0xFF888888
        }
}

data class KeyManagerHealth(
    val isHardwareBacked: Boolean,
    val isEmergencyLocked: Boolean,
    val credentialKeyCount: Int
)

data class ActivityItem(
    val timestamp: Long,
    val operation: String,
    val agent: String,
    val status: OperationStatus,
    val durationMs: Long?
)