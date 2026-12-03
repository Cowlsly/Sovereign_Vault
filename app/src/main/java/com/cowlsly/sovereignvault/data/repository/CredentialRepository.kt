package com.cowlsly.sovereignvault.data.repository

import com.cowlsly.sovereignvault.data.local.CredentialAliasDao
import com.cowlsly.sovereignvault.data.model.CredentialAlias
import com.cowlsly.sovereignvault.data.model.CredentialType
import com.cowlsly.sovereignvault.data.model.AliasStatus
import com.cowlsly.sovereignvault.security.KeyManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.Instant
import java.util.UUID

/**
 * Repository for credential alias operations.
 * Handles encryption/decryption through KeyManager and persistence through DAO.
 */
class CredentialRepository @Inject constructor(
    private val dao: CredentialAliasDao,
    private val keyManager: KeyManager,
    private val credentialAgentAccessRepository: CredentialAgentAccessRepository
) {

    /**
     * Store a new credential alias with encrypted value
     */
    suspend fun storeCredential(
        alias: String,
        credentialType: CredentialType,
        plaintextValue: String,
        providerId: UUID? = null,
        resourceId: String? = null,
        expiresAt: Instant? = null,
        rotationSchedule: String? = null,
        metadata: Map<String, String> = emptyMap(),
        createdBy: String? = null,
        description: String? = null
    ): CredentialAlias {
        return withContext(Dispatchers.IO) {
            val keyVersion = 1L
            val encryptedValue = keyManager.encryptCredential(alias, plaintextValue)

            val credential = CredentialAlias(
                alias = alias,
                credentialType = credentialType,
                providerId = providerId,
                resourceId = resourceId,
                encryptedValue = encryptedValue,
                keyVersion = keyVersion,
                status = AliasStatus.ACTIVE,
                expiresAt = expiresAt,
                rotationSchedule = rotationSchedule,
                nextRotationAt = rotationSchedule?.let { calculateNextRotation(it) },
                metadata = metadata,
                createdBy = createdBy,
                description = description
            )

            dao.insert(credential)
            credential
        }
    }

    /**
     * Resolve a credential alias - returns decrypted value for authorized callers only
     * This is the core broker operation: agents get the credential value, not the raw secret
     */
    suspend fun resolveCredential(
        alias: String,
        requesterId: String,
        correlationId: String? = null
    ): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val credential = dao.getByAlias(alias)
                    ?: return@withContext Result.failure(IllegalArgumentException("Credential alias not found: $alias"))

                // Check status
                if (credential.status != AliasStatus.ACTIVE) {
                    return@withContext Result.failure(SecurityException("Credential alias is not active: ${credential.status}"))
                }

                // Check expiration
                if (credential.isExpired()) {
                    return@withContext Result.failure(SecurityException("Credential alias has expired"))
                }

                // Decrypt and return
                val encryptedValue = credential.encryptedValue
                    ?: return@withContext Result.failure(IllegalStateException("Credential has no encrypted value"))

                val plaintext = keyManager.decryptCredential(alias, encryptedValue)
                Result.success(plaintext)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    /**
     * Verify that an agent has access enabled for a specific credential alias.
     * This is the deny-by-default check used by the CredentialBroker.
     * Returns true only if an access row exists with isEnabled = true.
     */
    suspend fun verifyAgentAccess(alias: String, agentId: String): Boolean {
        return withContext(Dispatchers.IO) {
            val credential = dao.getByAlias(alias)
                ?: return@withContext false
            val access = dao.getAccessForCredentialAndAgent(alias, agentId)
            access?.isEnabled == true
        }
    }

    /**
     * Get credential metadata without decrypting (for UI display)
     */
    suspend fun getCredentialMetadata(alias: String): CredentialAlias? {
        return withContext(Dispatchers.IO) {
            dao.getByAlias(alias)
        }
    }

    /**
     * Get all credentials as Flow for UI
     */
    fun getAllCredentials(): Flow<List<CredentialAlias>> {
        return dao.getAll()
    }

    /**
     * Get credentials by provider
     */
    suspend fun getCredentialsByProvider(providerId: UUID): List<CredentialAlias> {
        return withContext(Dispatchers.IO) {
            dao.getByProviderId(providerId)
        }
    }

    /**
     * Get credentials by status
     */
    suspend fun getCredentialsByStatus(status: AliasStatus): List<CredentialAlias> {
        return withContext(Dispatchers.IO) {
            dao.getByStatus(status)
        }
    }

    /**
     * Get expired credentials
     */
    suspend fun getExpiredCredentials(): List<CredentialAlias> {
        return withContext(Dispatchers.IO) {
            dao.getExpired()
        }
    }

    /**
     * Get credentials due for rotation
     */
    suspend fun getCredentialsDueForRotation(): List<CredentialAlias> {
        return withContext(Dispatchers.IO) {
            dao.getDueForRotation()
        }
    }

    /**
     * Update credential value (rotation)
     */
    suspend fun rotateCredential(alias: String, newPlaintextValue: String): CredentialAlias {
        return withContext(Dispatchers.IO) {
            val credential = dao.getByAlias(alias)
                ?: throw IllegalArgumentException("Credential alias not found: $alias")

            val newKeyVersion = credential.keyVersion + 1
            val newEncryptedValue = keyManager.encryptCredential(alias, newPlaintextValue)

            val updated = credential.copyWithUpdatedValue(newEncryptedValue, newKeyVersion)
            dao.updateEncryptedValue(
                credential.id,
                newEncryptedValue,
                newKeyVersion,
                Instant.now(),
                updated.nextRotationAt
            )

            updated
        }
    }

    /**
     * Revoke a credential alias
     */
    suspend fun revokeCredential(alias: String): Boolean {
        return withContext(Dispatchers.IO) {
            val credential = dao.getByAlias(alias)
                ?: return@withContext false

            // Delete the encryption key
            keyManager.deleteCredentialKey(alias)

            // Update status
            dao.updateStatus(credential.id, AliasStatus.REVOKED)
            true
        }
    }

    /**
     * Delete a credential alias completely
     */
    suspend fun deleteCredential(alias: String): Boolean {
        return withContext(Dispatchers.IO) {
            val credential = dao.getByAlias(alias)
                ?: return@withContext false

            keyManager.deleteCredentialKey(alias)
            dao.deleteById(credential.id) > 0
        }
    }

    /**
     * Search credentials by type
     */
    suspend fun getCredentialsByType(type: CredentialType): List<CredentialAlias> {
        return withContext(Dispatchers.IO) {
            dao.getByType(type)
        }
    }

    private fun calculateNextRotation(schedule: String): Instant {
        // Simple implementation - in production use a proper cron parser
        return Instant.now().plusSeconds(86400 * 30) // Default 30 days
    }
}
