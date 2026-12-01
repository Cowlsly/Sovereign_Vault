package com.cowlsly.sovereignvault.ui.defender

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cowlsly.sovereignvault.defender.DefenderEngine
import com.cowlsly.sovereignvault.defender.DefenderStatusReport
import com.cowlsly.sovereignvault.data.model.DefenderEvent
import com.cowlsly.sovereignvault.data.model.DefenderPolicy
import com.cowlsly.sovereignvault.util.AppLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DefenderViewModel @Inject constructor(
    private val defenderEngine: DefenderEngine
) : ViewModel() {

    private val TAG = "DefenderViewModel"

    // State
    private val _statusReport = MutableStateFlow<DefenderStatusReport?>(null)
    val statusReport = _statusReport.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning = _isScanning.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError = _lastError.asStateFlow()

    init {
        AppLogger.info(TAG, "DefenderViewModel initialized")
        loadStatus()
    }

    /**
     * Load current defender status
     */
    fun loadStatus() {
        viewModelScope.launch {
            val report = defenderEngine.getStatusReport()
            _statusReport.value = report
        }
    }

    /**
     * Trigger a manual security scan
     */
    fun triggerScan() {
        viewModelScope.launch {
            _isScanning.value = true
            _lastError.value = null
            
            try {
                val threats = defenderEngine.triggerScan()
                _statusReport.value = defenderEngine.getStatusReport()
                
                if (threats.isNotEmpty()) {
                    AppLogger.warn(TAG, "Scan found ${threats.size} threats")
                } else {
                    AppLogger.info(TAG, "Scan completed - no threats found")
                }
            } catch (e: Exception) {
                AppLogger.error(TAG, "Scan failed", e)
                _lastError.value = e.message
            } finally {
                _isScanning.value = false
            }
        }
    }

    /**
     * Acknowledge a threat
     */
    fun acknowledgeThreat(threatId: String) {
        viewModelScope.launch {
            try {
                defenderEngine.acknowledgeThreat(threatId)
                _statusReport.value = defenderEngine.getStatusReport()
                AppLogger.info(TAG, "Threat acknowledged: $threatId")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to acknowledge threat", e)
                _lastError.value = e.message
            }
        }
    }

    /**
     * Update defender policy
     */
    fun updatePolicy(policy: DefenderPolicy) {
        viewModelScope.launch {
            try {
                defenderEngine.updatePolicy(policy)
                _statusReport.value = defenderEngine.getStatusReport()
                AppLogger.info(TAG, "Policy updated")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to update policy", e)
                _lastError.value = e.message
            }
        }
    }

    /**
     * Get current threat level for UI
     */
    val currentThreatLevel = _statusReport.map { it?.threatLevel }

    /**
     * Get active threats for UI
     */
    val activeThreats = _statusReport.map { it?.activeThreats ?: emptyList() }

    /**
     * Get monitoring status
     */
    val isMonitoring = _statusReport.map { it?.isMonitoring ?: false }
}