package com.cowlsly.sovereignvault.ui.agents

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cowlsly.sovereignvault.data.model.AgentIdentity
import com.cowlsly.sovereignvault.data.model.AgentStatus
import com.cowlsly.sovereignvault.data.model.PermissionScope
import com.cowlsly.sovereignvault.data.repository.AgentRepository
import com.cowlsly.sovereignvault.util.AppLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AgentsViewModel @Inject constructor(
    private val agentRepository: AgentRepository
) : ViewModel() {

    private val TAG = "AgentsViewModel"

    // State
    private val _agents = MutableStateFlow<List<AgentIdentity>>(emptyList())
    val agents = _agents.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError = _lastError.asStateFlow()

    init {
        AppLogger.info(TAG, "AgentsViewModel initialized")
        loadAgents()
    }

    fun loadAgents() {
        viewModelScope.launch {
            _isLoading.value = true
            _lastError.value = null
            try {
                val agentList = agentRepository.getAllAgents().first()
                _agents.value = agentList
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to load agents", e)
                _lastError.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createAgent(
        name: String,
        description: String,
        permissions: Map<String, List<PermissionScope>>,
        expiresAt: Long? = null,
        metadataJson: String? = null
    ) {
        viewModelScope.launch {
            try {
                val agent = AgentIdentity(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    description = description,
                    permissions = permissions,
                    status = AgentStatus.ACTIVE,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    expiresAt = expiresAt,
                    lastActiveAt = null,
                    metadataJson = metadataJson?.let { com.google.gson.JsonParser.parseString(it).asJsonObject }
                )
                agentRepository.insertAgent(agent)
                loadAgents()
                AppLogger.info(TAG, "Agent created: $name (${agent.id})")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to create agent", e)
                _lastError.value = e.message
            }
        }
    }

    fun updateAgent(agent: AgentIdentity) {
        viewModelScope.launch {
            try {
                val updated = agent.copy(updatedAt = System.currentTimeMillis())
                agentRepository.updateAgent(updated)
                loadAgents()
                AppLogger.info(TAG, "Agent updated: ${agent.name}")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to update agent", e)
                _lastError.value = e.message
            }
        }
    }

    fun deleteAgent(agentId: String) {
        viewModelScope.launch {
            try {
                agentRepository.deleteAgent(agentId)
                loadAgents()
                AppLogger.info(TAG, "Agent deleted: $agentId")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to delete agent", e)
                _lastError.value = e.message
            }
        }
    }

    fun toggleAgentStatus(agent: AgentIdentity) {
        viewModelScope.launch {
            try {
                val newStatus = when (agent.status) {
                    AgentStatus.ACTIVE -> AgentStatus.INACTIVE
                    AgentStatus.INACTIVE -> AgentStatus.ACTIVE
                    AgentStatus.REVOKED -> AgentStatus.REVOKED // Can't reactivate revoked
                    AgentStatus.EXPIRED -> AgentStatus.EXPIRED // Can't reactivate expired
                }
                val updated = agent.copy(
                    status = newStatus,
                    updatedAt = System.currentTimeMillis()
                )
                agentRepository.updateAgent(updated)
                loadAgents()
                AppLogger.info(TAG, "Agent ${agent.name} status changed to $newStatus")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to toggle agent status", e)
                _lastError.value = e.message
            }
        }
    }

    fun revokeAgent(agentId: String) {
        viewModelScope.launch {
            try {
                val agent = agentRepository.getAgent(agentId).firstOrNull()
                    ?: throw IllegalArgumentException("Agent not found: $agentId")
                val updated = agent.copy(
                    status = AgentStatus.REVOKED,
                    updatedAt = System.currentTimeMillis()
                )
                agentRepository.updateAgent(updated)
                loadAgents()
                AppLogger.info(TAG, "Agent revoked: $agentId")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to revoke agent", e)
                _lastError.value = e.message
            }
        }
    }

    fun getAgent(agentId: String): AgentIdentity? {
        return _agents.value.find { it.id == agentId }
    }

    val activeAgents = _agents.map { it.filter { it.status == AgentStatus.ACTIVE } }
    val inactiveAgents = _agents.map { it.filter { it.status == AgentStatus.INACTIVE } }
    val revokedAgents = _agents.map { it.filter { it.status == AgentStatus.REVOKED } }
    val expiredAgents = _agents.map { it.filter { it.status == AgentStatus.EXPIRED } }
}