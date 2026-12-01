package com.cowlsly.sovereignvault.ui.integration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cowlsly.sovereignvault.integration.IntegrationManager
import com.cowlsly.sovereignvault.integration.IntegrationHealth
import com.cowlsly.sovereignvault.data.model.IntegrationVerificationResult
import com.cowlsly.sovereignvault.util.AppLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IntegrationViewModel @Inject constructor(
    private val integrationManager: IntegrationManager
) : ViewModel() {

    private val TAG = "IntegrationViewModel"

    // State
    private val _verificationResult = MutableStateFlow<IntegrationVerificationResult?>(null)
    val verificationResult = _verificationResult.asStateFlow()

    private val _health = MutableStateFlow<IntegrationHealth?>(null)
    val health = _health.asStateFlow()

    private val _isVerifying = MutableStateFlow(false)
    val isVerifying = _isVerifying.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError = _lastError.asStateFlow()

    init {
        AppLogger.info(TAG, "IntegrationViewModel initialized")
        loadHealth()
    }

    /**
     * Load current integration health
     */
    fun loadHealth() {
        viewModelScope.launch {
            val health = integrationManager.getIntegrationHealth()
            _health.value = health
        }
    }

    /**
     * Verify all integrations
     */
    fun verifyAll() {
        viewModelScope.launch {
            _isVerifying.value = true
            _lastError.value = null
            
            try {
                val result = integrationManager.verifyAllIntegrations()
                _verificationResult.value = result
                _health.value = integrationManager.getIntegrationHealth()
                AppLogger.info(TAG, "Integration verification completed: allVerified=${result.allVerified}")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Integration verification failed", e)
                _lastError.value = e.message
            } finally {
                _isVerifying.value = false
            }
        }
    }

    /**
     * Get launch intent for Shizuku
     */
    fun getShizukuLaunchIntent() = integrationManager.getShizukuLaunchIntent()

    /**
     * Get launch intent for Termux
     */
    fun getTermuxLaunchIntent() = integrationManager.getTermuxLaunchIntent()

    /**
     * Get launch intent for PCAPdroid
     */
    fun getPcapdroidLaunchIntent() = integrationManager.getPcapdroidLaunchIntent()

    /**
     * Get settings intent for Shizuku
     */
    fun getShizukuSettingsIntent() = integrationManager.getShizukuSettingsIntent()

    /**
     * Get settings intent for Termux
     */
    fun getTermuxSettingsIntent() = integrationManager.getTermuxSettingsIntent()

    /**
     * Get settings intent for PCAPdroid
     */
    fun getPcapdroidSettingsIntent() = integrationManager.getPcapdroidSettingsIntent()

    /**
     * Execute a Termux command
     */
    fun executeTermuxCommand(command: String) = integrationManager.executeTermuxCommand(command)

    /**
     * Start PCAPdroid capture
     */
    fun startPcapdroidCapture() = integrationManager.startPcapdroidCapture()

    /**
     * Stop PCAPdroid capture
     */
    fun stopPcapdroidCapture() = integrationManager.stopPcapdroidCapture()

    // UI state getters
    val shizukuStatus = _health.map { it?.shizuku }
    val termuxStatus = _health.map { it?.termux }
    val pcapdroidStatus = _health.map { it?.pcapdroid }
    val allVerified = _health.map { it?.allVerified ?: false }
}