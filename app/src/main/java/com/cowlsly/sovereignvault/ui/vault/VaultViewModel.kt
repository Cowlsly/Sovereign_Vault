package com.cowlsly.sovereignvault.ui.vault

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cowlsly.sovereignvault.data.model.AgentIdentity
import com.cowlsly.sovereignvault.data.model.CredentialAlias
import com.cowlsly.sovereignvault.data.model.CredentialStatus
import com.cowlsly.sovereignvault.data.model.CredentialType
import com.cowlsly.sovereignvault.data.repository.AgentRepository
import com.cowlsly.sovereignvault.data.repository.CredentialAgentAccessRepository
import com.cowlsly.sovereignvault.data.repository.CredentialRepository
import com.cowlsly.sovereignvault.security.CredentialBroker
import com.cowlsly.sovereignvault.security.KeyManager
import com.cowlsly.sovereignvault.util.AppLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VaultViewModel @Inject constructor(
    private val credentialRepository: CredentialRepository,
    private val credentialBroker: CredentialBroker,
    private val keyManager: KeyManager,
    private val credentialAgentAccessRepository: CredentialAgentAccessRepository,
    private val agentRepository: AgentRepository
) : ViewModel() {

    private val TAG = "VaultViewModel"

    // State
    private val _credentials = MutableStateFlow<List<CredentialAlias>>(emptyList())
    val credentials = _credentials.asStateFlow()

    private val _agents = MutableStateFlow<List<AgentIdentity>>(emptyList())
    val agents = _agents.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError = _lastError.asStateFlow()

    private val _isEncrypting = MutableStateFlow(false)
    val isEncrypting = _isEncrypting.asStateFlow()

    private val _isDecrypting = MutableStateFlow(false)
    val isDecrypting = _isDecrypting.asStateFlow()

    init {
        AppLogger.info(TAG, "VaultViewModel initialized")
        loadCredentials()
        loadAgents()
    }

    fun loadCredentials() {
        viewModelScope.launch {
            _isLoading.value = true
            _lastError.value = null
            try {
                val creds = credentialRepository.getAllCredentials().first()
                _credentials.value = creds
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to load credentials", e)
                _lastError.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadAgents() {
        viewModelScope.launch {
            try {
                val agentList = agentRepository.getAllAgents().first()
                _agents.value = agentList
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to load agents", e)
            }
        }
    }

    /**
     * Toggle an agent's access to a specific credential (the switch in the matrix).
     */
    fun toggleAgentAccess(
        credentialId: String,
        agentId: String,
        enabled: Boolean
    ) {
        viewModelScope.launch {
            try {
                val credential = _credentials.value.find { it.id.toString() == credentialId }
                    ?: throw IllegalArgumentException("Credential not found: $credentialId")
                credentialAgentAccessRepository.setAccess(
                    credentialAliasId = credential.id,
                    agentId = agentId,
                    enabled = enabled,
                    grantedBy = "user"
                )
                AppLogger.info(TAG, "Access $enabled for agent $agentId on credential ${credential.alias}")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to toggle agent access", e)
                _lastError.value = e.message
            }
        }
    }

    fun addCredential(
        alias: String,
        credentialType: CredentialType,
        providerId: String?,
        encryptedValue: String,
        metadataJson: String?,
        expiresAt: Long?
    ) {
        viewModelScope.launch {
            _isEncrypting.value = true
            try {
                val credential = CredentialAlias(
                    alias = alias,
                    credentialType = credentialType,
                    providerId = null,
                    encryptedValue = encryptedValue,
                    metadataJson = metadataJson?.let { com.google.gson.JsonParser.parseString(it).asJsonObject },
                    status = CredentialStatus.ACTIVE,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    expiresAt = expiresAt,
                    lastUsedAt = null,
                    accessCount = 0
                )
                credentialRepository.insertCredential(credential)
                loadCredentials()
                AppLogger.info(TAG, "Credential added: $alias")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to add credential", e)
                _lastError.value = e.message
            } finally {
                _isEncrypting.value = false
            }
        }
    }

    fun updateCredential(credential: CredentialAlias) {
        viewModelScope.launch {
            try {
                val updated = credential.copy(updatedAt = System.currentTimeMillis())
                credentialRepository.updateCredential(updated)
                loadCredentials()
                AppLogger.info(TAG, "Credential updated: ${credential.alias}")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to update credential", e)
                _lastError.value = e.message
            }
        }
    }

    fun deleteCredential(alias: String) {
        viewModelScope.launch {
            try {
                credentialRepository.deleteCredential(alias)
                keyManager.deleteCredentialKey(alias)
                loadCredentials()
                AppLogger.info(TAG, "Credential deleted: $alias")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to delete credential", e)
                _lastError.value = e.message
            }
        }
    }

    fun resolveCredential(alias: String, agentId: String, correlationId: String) {
        viewModelScope.launch {
            _isDecrypting.value = true
            try {
                val result = credentialBroker.resolveCredential(alias, agentId, correlationId)
                loadCredentials() // Refresh to update access count/last used
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to resolve credential", e)
                _lastError.value = e.message
            } finally {
                _isDecrypting.value = false
            }
        }
    }

    fun rotateCredentialKey(alias: String) {
        viewModelScope.launch {
            _isEncrypting.value = true
            try {
                val credential = credentialRepository.getCredential(alias).firstOrNull()
                    ?: throw IllegalArgumentException("Credential not found: $alias")

                val newEncryptedValue = keyManager.rotateCredentialKey(alias, credential.encryptedValue)
                val updated = credential.copy(
                    encryptedValue = newEncryptedValue,
                    updatedAt = System.currentTimeMillis()
                )
                credentialRepository.updateCredential(updated)
                loadCredentials()
                AppLogger.info(TAG, "Credential key rotated: $alias")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to rotate credential key", e)
                _lastError.value = e.message
            } finally {
                _isEncrypting.value = false
            }
        }
    }

    fun getCredential(alias: String): CredentialAlias? {
        return _credentials.value.find { it.alias == alias }
    }

    val activeCredentials = _credentials.map { it.filter { it.status == CredentialStatus.ACTIVE } }
    val expiredCredentials = _credentials.map { it.filter { it.status == CredentialStatus.EXPIRED } }
    val revokedCredentials = _credentials.map { it.filter { it.status == CredentialStatus.REVOKED } }
}
