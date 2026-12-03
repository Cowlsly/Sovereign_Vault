package com.cowlsly.sovereignvault.data.repository

import com.cowlsly.sovereignvault.data.local.CredentialAgentAccessDao
import com.cowlsly.sovereignvault.data.model.CredentialAgentAccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.util.UUID

/**
 * Repository for the per-secret, per-agent access matrix.
 * Provides toggle-switch access control: each (credential, agent) pair has an on/off switch.
 */
class CredentialAgentAccessRepository @Inject constructor(
    private val dao: CredentialAgentAccessDao
) {

    /** Grant or revoke an agent's access to a specific credential */
    suspend fun setAccess(
        credentialAliasId: UUID,
        agentId: String,
        enabled: Boolean,
        grantedBy: String? = null
    ): CredentialAgentAccess {
        return withContext(Dispatchers.IO) {
            val existing = dao.getByCredentialAndAgent(credentialAliasId, agentId)
            val now = Instant.now()

            val access = when (existing) {
                null -> CredentialAgentAccess(
                    credentialAliasId = credentialAliasId,
                    agentId = agentId,
                    isEnabled = enabled,
                    grantedAt = if (enabled) now else null,
                    grantedBy = if (enabled) grantedBy else null,
                    updatedAt = now
                )
                else -> existing.copy(
                    isEnabled = enabled,
                    updatedAt = now,
                    grantedAt = if (enabled) existing.grantedAt ?: now else null,
                    grantedBy = if (enabled) grantedBy else existing.grantedBy
                )
            }

            dao.insert(access)
            access
        }
    }

    /** Check if an agent has access enabled for a credential */
    suspend fun hasAccess(credentialAliasId: UUID, agentId: String): Boolean {
        return withContext(Dispatchers.IO) {
            val access = dao.getByCredentialAndAgent(credentialAliasId, agentId)
            access?.isEnabled == true
        }
    }

    /** Get all access rows for a credential (one per agent) */
    suspend fun getAccessForCredential(credentialAliasId: UUID): List<CredentialAgentAccess> {
        return withContext(Dispatchers.IO) {
            dao.getByCredentialAlias(credentialAliasId)
        }
    }

    /** Get all access rows for an agent (one per credential) */
    suspend fun getAccessForAgent(agentId: String): List<CredentialAgentAccess> {
        return withContext(Dispatchers.IO) {
            dao.getByAgentId(agentId)
        }
    }

    /** Get access map for a credential: agentId -> isEnabled */
    suspend fun getAccessMapForCredential(credentialAliasId: UUID): Map<String, Boolean> {
        return withContext(Dispatchers.IO) {
            dao.getByCredentialAlias(credentialAliasId).associate { it.agentId to it.isEnabled }
        }
    }

    /** Revoke an agent's access to a credential (set OFF) */
    suspend fun revokeAccess(credentialAliasId: UUID, agentId: String): Boolean {
        return withContext(Dispatchers.IO) {
            dao.setAccess(credentialAliasId, agentId, enabled = false) > 0
        }
    }

    /** Revoke all credentials access for an agent (kill switch) */
    suspend fun revokeAllForAgent(agentId: String): Int {
        return withContext(Dispatchers.IO) {
            dao.deleteAllForAgent(agentId)
        }
    }

    /** Revoke all agent access for a credential */
    suspend fun revokeAllForCredential(credentialAliasId: UUID): Int {
        return withContext(Dispatchers.IO) {
            dao.deleteAllForCredential(credentialAliasId)
        }
    }

    /** Initialize default access: grant all 6 agents access to nothing (deny by default) */
    suspend fun initializeDefaultAccess(credentialAliasId: UUID, agentIds: List<String>) {
        withContext(Dispatchers.IO) {
            for (agentId in agentIds) {
                val existing = dao.getByCredentialAndAgent(credentialAliasId, agentId)
                if (existing == null) {
                    dao.insert(CredentialAgentAccess(
                        credentialAliasId = credentialAliasId,
                        agentId = agentId,
                        isEnabled = false,
                        updatedAt = Instant.now()
                    ))
                }
            }
        }
    }
}
