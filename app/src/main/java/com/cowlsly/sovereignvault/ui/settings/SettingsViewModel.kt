package com.cowlsly.sovereignvault.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cowlsly.sovereignvault.data.model.IdentityConfig
import com.cowlsly.sovereignvault.data.repository.CredentialRepository
import com.cowlsly.sovereignvault.data.repository.ProviderRepository
import com.cowlsly.sovereignvault.security.KeyManager
import com.cowlsly.sovereignvault.util.AppLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val keyManager: KeyManager,
    private val credentialRepository: CredentialRepository,
    private val providerRepository: ProviderRepository
) : ViewModel() {

    private val TAG = "SettingsViewModel"

    // State
    private val _identityConfig = MutableStateFlow<IdentityConfig?>(null)
    val identityConfig = _identityConfig.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError = _lastError.asStateFlow()

    private val _keyManagerHealth = MutableStateFlow<KeyManagerHealth?>(null)
    val keyManagerHealth = _keyManagerHealth.asStateFlow()

    init {
        AppLogger.info(TAG, "SettingsViewModel initialized")
        loadSettings()
    }

    fun loadSettings() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Load identity config (from preferences)
                _identityConfig.value = loadIdentityConfig()
                
                // Load key manager health
                _keyManagerHealth.value = KeyManagerHealth(
                    isHardwareBacked = keyManager.isHardwareBacked(),
                    isEmergencyLocked = keyManager.isEmergencyLocked(),
                    credentialKeyCount = keyManager.listCredentialAliases().size
                )
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to load settings", e)
                _lastError.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun loadIdentityConfig(): IdentityConfig {
        // In production, load from EncryptedSharedPreferences
        return IdentityConfig(
            userName = "Shane Cowl",
            userEmail = "Cowlsly.Me@Gmail.Com",
            organization = "Cowlsly Labs",
            recoveryEmail = "Cowlsly.Mw@Proton.Me",
            biometricEnabled = true,
            autoLockTimeoutMinutes = 5,
            requireAuthForSensitive = true,
            auditLogRetentionDays = 90
        )
    }

    fun updateIdentityConfig(config: IdentityConfig) {
        viewModelScope.launch {
            try {
                // Save to EncryptedSharedPreferences
                saveIdentityConfig(config)
                _identityConfig.value = config
                AppLogger.info(TAG, "Identity config updated")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to update identity config", e)
                _lastError.value = e.message
            }
        }
    }

    private fun saveIdentityConfig(config: IdentityConfig) {
        val prefs = keyManager.getEncryptedPrefs("identity_config")
        prefs.edit()
            .putString("user_name", config.userName)
            .putString("user_email", config.userEmail)
            .putString("organization", config.organization)
            .putString("recovery_email", config.recoveryEmail)
            .putBoolean("biometric_enabled", config.biometricEnabled)
            .putInt("auto_lock_timeout_minutes", config.autoLockTimeoutMinutes)
            .putBoolean("require_auth_for_sensitive", config.requireAuthForSensitive)
            .putInt("audit_log_retention_days", config.auditLogRetentionDays)
            .apply()
    }

    fun triggerEmergencyLock() {
        viewModelScope.launch {
            val success = keyManager.emergencyLock()
            if (success) {
                AppLogger.warn(TAG, "EMERGENCY LOCK TRIGGERED FROM SETTINGS")
                loadSettings() // Refresh health
            }
        }
    }

    fun rotateAllCredentialKeys() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val credentials = credentialRepository.getAllCredentials().first()
                for (cred in credentials) {
                    if (cred.status == com.cowlsly.sovereignvault.data.model.CredentialStatus.ACTIVE) {
                        val newEncrypted = keyManager.rotateCredentialKey(cred.alias, cred.encryptedValue)
                        val updated = cred.copy(
                            encryptedValue = newEncrypted,
                            updatedAt = System.currentTimeMillis()
                        )
                        credentialRepository.updateCredential(updated)
                    }
                }
                AppLogger.info(TAG, "All credential keys rotated")
                loadSettings()
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to rotate keys", e)
                _lastError.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun exportAllData() {
        // Trigger audit export, credential export, etc.
        AppLogger.info(TAG, "Full data export requested")
    }

    fun wipeAllData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                keyManager.emergencyLock()
                credentialRepository.deleteAllCredentials()
                AppLogger.warn(TAG, "ALL DATA WIPED")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to wipe data", e)
                _lastError.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    data class KeyManagerHealth(
        val isHardwareBacked: Boolean,
        val isEmergencyLocked: Boolean,
        val credentialKeyCount: Int
    )
}