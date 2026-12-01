package com.cowlsly.sovereignvault.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cowlsly.sovereignvault.data.repository.AgentRepository
import com.cowlsly.sovereignvault.data.repository.AuditRepository
import com.cowlsly.sovereignvault.data.repository.CredentialRepository
import com.cowlsly.sovereignvault.data.repository.ProviderRepository
import com.cowlsly.sovereignvault.security.KeyManager
import com.cowlsly.sovereignvault.util.AppLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Main ViewModel for Sovereign Vault dashboard and navigation.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val credentialRepository: CredentialRepository,
    private val agentRepository: AgentRepository,
    private val providerRepository: ProviderRepository,
    private val auditRepository: AuditRepository,
    private val keyManager: KeyManager
) : ViewModel() {

    private val TAG = "MainViewModel"

    // UI State
    private val _emergencyLockTriggered = MutableStateFlow(false)
    val emergencyLockTriggered = _emergencyLockTriggered.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    // Dashboard data
    private val _credentialCount = MutableStateFlow(0)
    val credentialCount = _credentialCount.asStateFlow()

    private val _activeAgentCount = MutableStateFlow(0)
    val activeAgentCount = _activeAgentCount.asStateFlow()

    private val _enabledProviderCount = MutableStateFlow(0)
    val enabledProviderCount = _enabledProviderCount.asStateFlow()

    private val _recentAuditCount = MutableStateFlow(0)
    val recentAuditCount = _recentAuditCount.asStateFlow()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Load counts for dashboard
                val credentials = credentialRepository.getAllCredentials().first()
                _credentialCount.value = credentials.size

                val agents = agentRepository.getActiveAgents().first()
                _activeAgentCount.value = agents.size

                val providers = providerRepository.getEnabledProviders().first()
                _enabledProviderCount.value = providers.size

                val recentLogs = auditRepository.getLogsByDateRange(
                    java.time.Instant.now().minusSeconds(86400), // Last 24 hours
                    java.time.Instant.now()
                )
                _recentAuditCount.value = recentLogs.size

                AppLogger.info(TAG, "Dashboard data loaded: credentials=${_credentialCount.value}, agents=${_activeAgentCount.value}, providers=${_enabledProviderCount.value}, audits=${_recentAuditCount.value}")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to load dashboard data", e)
                _errorMessage.value = "Failed to load dashboard data: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun refreshDashboard() {
        loadDashboardData()
    }

    fun triggerEmergencyLock() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val success = keyManager.emergencyLock()
                if (success) {
                    _emergencyLockTriggered.value = true
                    AppLogger.warn(TAG, "EMERGENCY LOCK TRIGGERED FROM UI")
                    auditRepository.logOperation(
                        operationType = "emergency_lock",
                        operatorId = "user",
                        status = com.cowlsly.sovereignvault.data.model.OperationStatus.SUCCESS,
                        requestMetadata = mapOf("trigger" to "user_ui"),
                        responseSummary = "Emergency lock executed - all keys destroyed"
                    )
                } else {
                    _errorMessage.value = "Emergency lock failed"
                    AppLogger.error(TAG, "Emergency lock failed")
                }
            } catch (e: Exception) {
                AppLogger.error(TAG, "Emergency lock error", e)
                _errorMessage.value = "Emergency lock error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}