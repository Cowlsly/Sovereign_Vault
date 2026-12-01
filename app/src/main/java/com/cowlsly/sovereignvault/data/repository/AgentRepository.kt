package com.cowlsly.sovereignvault.data.repository

import com.cowlsly.sovereignvault.data.local.AgentIdentityDao
import com.cowlsly.sovereignvault.data.model.AgentIdentity
import com.cowlsly.sovereignvault.data.model.AgentType
import com.cowlsly.sovereignvault.data.model.PermissionScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

/**
 * Repository for agent identity operations.
 * Manages AI agent registrations, permissions, and access control.
 */
class AgentRepository @Inject constructor(
    private val dao: AgentIdentityDao
) {

    /**
     * Register a new AI agent
     */
    suspend fun registerAgent(
        agentId: String,
        agentType: AgentType,
        displayName: String,
        publicKeyPem: String? = null,
        permissions: Map<String, List<PermissionScope>> = emptyMap(),
        resourceRestrictions: Map<String, List<String>> = emptyMap(),
        defaultAccess: PermissionScope = PermissionScope.READ,
        accessExpiresAt: Instant? = null,
        rateLimitRpm: Int = 60,
        requireApproval: Boolean = true,
        sessionTimeoutSeconds: Int = 3600,
        replayProtection: Boolean = true,
        registeredBy: String? = null,
        notes: String? = null
    ): AgentIdentity {
        return withContext(Dispatchers.IO) {
            val agent = AgentIdentity(
                agentId = agentId,
                agentType = agentType,
                displayName = displayName,
                publicKeyPem = publicKeyPem,
                permissions = permissions,
                resourceRestrictions = resourceRestrictions,
                defaultAccess = defaultAccess,
                accessExpiresAt = accessExpiresAt,
                rateLimitRpm = rateLimitRpm,
                requireApproval = requireApproval,
                sessionTimeoutSeconds = sessionTimeoutSeconds,
                replayProtection = replayProtection,
                isActive = true,
                registeredBy = registeredBy,
                notes = notes
            )
            
            dao.insert(agent)
            agent
        }
    }

    /**
     * Get agent by agent ID
     */
    suspend fun getAgent(agentId: String): AgentIdentity? {
        return withContext(Dispatchers.IO) {
            dao.getByAgentId(agentId)
        }
    }

    /**
     * Get agent by UUID
     */
    suspend fun getAgentById(id: UUID): AgentIdentity? {
        return withContext(Dispatchers.IO) {
            dao.getById(id)
        }
    }

    /**
     * Get all active agents as Flow for UI
     */
    fun getActiveAgents(): Flow<List<AgentIdentity>> {
        return dao.getActiveAgentsFlow()
    }

    /**
     * Get all agents as Flow for UI
     */
    fun getAllAgents(): Flow<List<AgentIdentity>> {
        return dao.getAll()
    }

    /**
     * Get agents by type
     */
    suspend fun getAgentsByType(type: AgentType): List<AgentIdentity> {
        return withContext(Dispatchers.IO) {
            dao.getByType(type)
        }
    }

    /**
     * Update agent permissions
     */
    suspend fun updatePermissions(
        agentId: String,
        permissions: Map<String, List<PermissionScope>>
    ): Boolean {
        return withContext(Dispatchers.IO) {
            val agent = dao.getByAgentId(agentId) ?: return@withContext false
            dao.updatePermissions(agent.id, permissions) > 0
        }
    }

    /**
     * Update agent resource restrictions
     */
    suspend fun updateResourceRestrictions(
        agentId: String,
        restrictions: Map<String, List<String>>
    ): Boolean {
        return withContext(Dispatchers.IO) {
            val agent = dao.getByAgentId(agentId) ?: return@withContext false
            val updated = agent.copy(resourceRestrictions = restrictions, updatedAt = Instant.now())
            dao.update(updated) > 0
        }
    }

    /**
     * Set agent active/inactive status
     */
    suspend fun setAgentActive(agentId: String, active: Boolean): Boolean {
        return withContext(Dispatchers.IO) {
            val agent = dao.getByAgentId(agentId) ?: return@withContext false
            dao.setActive(agent.id, active) > 0
        }
    }

    /**
     * Update last seen timestamp
     */
    suspend fun updateLastSeen(agentId: String): Boolean {
        return withContext(Dispatchers.IO) {
            dao.updateLastSeen(agentId) > 0
        }
    }

    /**
     * Check if agent has permission for a provider and scope
     */
    suspend fun checkPermission(
        agentId: String,
        providerId: String,
        scope: PermissionScope
    ): Boolean {
        return withContext(Dispatchers.IO) {
            val agent = dao.getByAgentId(agentId) ?: return@withContext false
            
            if (!agent.isActive) return@withContext false
            if (agent.isAccessExpired()) return@withContext false
            
            agent.hasPermission(providerId, scope)
        }
    }

    /**
     * Check if agent can access a specific resource
     */
    suspend fun checkResourceAccess(
        agentId: String,
        providerId: String,
        resourceId: String
    ): Boolean {
        return withContext(Dispatchers.IO) {
            val agent = dao.getByAgentId(agentId) ?: return@withContext false
            
            if (!agent.isActive) return@withContext false
            if (agent.isAccessExpired()) return@withContext false
            
            agent.canAccessResource(providerId, resourceId)
        }
    }

    /**
     * Get agents with expired access
     */
    suspend fun getAgentsWithExpiredAccess(): List<AgentIdentity> {
        return withContext(Dispatchers.IO) {
            dao.getExpiredAccess()
        }
    }

    /**
     * Revoke agent access completely
     */
    suspend fun revokeAgent(agentId: String): Boolean {
        return withContext(Dispatchers.IO) {
            val agent = dao.getByAgentId(agentId) ?: return@withContext false
            dao.setActive(agent.id, false) > 0
        }
    }

    /**
     * Delete agent (use with caution - audit logs remain)
     */
    suspend fun deleteAgent(agentId: String): Boolean {
        return withContext(Dispatchers.IO) {
            val agent = dao.getByAgentId(agentId) ?: return@withContext false
            dao.deleteById(agent.id) > 0
        }
    }

    /**
     * Get default Cowlsly ecosystem agents for initial setup
     */
    suspend fun initializeDefaultAgents(registeredBy: String): List<AgentIdentity> {
        return withContext(Dispatchers.IO) {
            val defaultAgents = listOf(
                AgentType.MARLA_AI,
                AgentType.USSYLIA_AI,
                AgentType.SUMMER_AI,
                AgentType.SASCHA_AI,
                AgentType.KERYVIK_AI,
                AgentType.VAELO_AI
            )
            
            val agents = mutableListOf<AgentIdentity>()
            
            for (agentType in defaultAgents) {
                val existing = dao.getByAgentId(agentType.agentId)
                if (existing == null) {
                    val agent = AgentIdentity(
                        agentId = agentType.agentId,
                        agentType = agentType,
                        displayName = agentType.displayName,
                        defaultAccess = PermissionScope.READ,
                        requireApproval = true,
                        rateLimitRpm = 30,
                        registeredBy = registeredBy,
                        notes = "Default Cowlsly ecosystem agent - configure permissions before activation"
                    )
                    dao.insert(agent)
                    agents.add(agent)
                }
            }
            
            agents
        }
    }
}