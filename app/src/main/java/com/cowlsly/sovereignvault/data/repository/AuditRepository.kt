package com.cowlsly.sovereignvault.data.repository

import com.cowlsly.sovereignvault.data.local.AuditLogDao
import com.cowlsly.sovereignvault.data.model.AuditLog
import com.cowlsly.sovereignvault.data.model.OperationStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

/**
 * Repository for audit log operations.
 * Audit logs are write-once, immutable records for compliance.
 */
class AuditRepository @Inject constructor(
    private val dao: AuditLogDao
) {

    /**
     * Log an operation - fire and forget for performance
     */
    fun logOperation(
        operationType: String,
        agentId: String? = null,
        operatorId: String? = null,
        resourceId: String? = null,
        providerId: UUID? = null,
        credentialAliasId: UUID? = null,
        status: OperationStatus,
        requestMetadata: Map<String, String> = emptyMap(),
        responseSummary: String? = null,
        errorDetails: String? = null,
        durationMs: Long? = null,
        clientInfo: String? = null,
        correlationId: String? = null,
        deviceId: String? = null,
        sessionId: String? = null
    ) {
        // Use a background coroutine for non-blocking logging
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            val log = AuditLog(
                operationType = operationType,
                agentId = agentId,
                operatorId = operatorId,
                resourceId = resourceId,
                providerId = providerId,
                credentialAliasId = credentialAliasId,
                status = status,
                requestMetadata = requestMetadata,
                responseSummary = responseSummary,
                errorDetails = errorDetails,
                durationMs = durationMs,
                clientInfo = clientInfo,
                correlationId = correlationId,
                deviceId = deviceId,
                sessionId = sessionId
            )
            
            try {
                dao.insert(log)
            } catch (e: Exception) {
                // Log failure shouldn't break the main operation
                android.util.Log.e("AuditRepository", "Failed to write audit log", e)
            }
        }
    }

    /**
     * Get audit logs for an agent
     */
    suspend fun getLogsForAgent(agentId: String, limit: Int = 100): List<AuditLog> {
        return withContext(Dispatchers.IO) {
            dao.getByAgentId(agentId, limit)
        }
    }

    /**
     * Get audit logs for an operator (human)
     */
    suspend fun getLogsForOperator(operatorId: String, limit: Int = 100): List<AuditLog> {
        return withContext(Dispatchers.IO) {
            dao.getByOperatorId(operatorId, limit)
        }
    }

    /**
     * Get audit logs for a provider
     */
    suspend fun getLogsForProvider(providerId: UUID, limit: Int = 100): List<AuditLog> {
        return withContext(Dispatchers.IO) {
            dao.getByProviderId(providerId, limit)
        }
    }

    /**
     * Get audit logs for a credential alias
     */
    suspend fun getLogsForCredentialAlias(aliasId: UUID, limit: Int = 100): List<AuditLog> {
        return withContext(Dispatchers.IO) {
            dao.getByCredentialAliasId(aliasId, limit)
        }
    }

    /**
     * Get audit logs by operation type
     */
    suspend fun getLogsByOperationType(operationType: String, limit: Int = 100): List<AuditLog> {
        return withContext(Dispatchers.IO) {
            dao.getByOperationType(operationType, limit)
        }
    }

    /**
     * Get audit logs by status
     */
    suspend fun getLogsByStatus(status: OperationStatus, limit: Int = 100): List<AuditLog> {
        return withContext(Dispatchers.IO) {
            dao.getByStatus(status, limit)
        }
    }

    /**
     * Get audit logs by date range
     */
    suspend fun getLogsByDateRange(start: Instant, end: Instant): List<AuditLog> {
        return withContext(Dispatchers.IO) {
            dao.getByDateRange(start, end)
        }
    }

    /**
     * Get audit logs by correlation ID (for tracing)
     */
    suspend fun getLogsByCorrelationId(correlationId: String): List<AuditLog> {
        return withContext(Dispatchers.IO) {
            dao.getByCorrelationId(correlationId)
        }
    }

    /**
     * Get audit logs by session ID
     */
    suspend fun getLogsBySessionId(sessionId: String): List<AuditLog> {
        return withContext(Dispatchers.IO) {
            dao.getBySessionId(sessionId)
        }
    }

    /**
     * Get all audit logs as Flow for UI
     */
    fun getAllLogs(): Flow<List<AuditLog>> {
        return dao.getAll()
    }

    /**
     * Get paginated audit logs
     */
    suspend fun getLogsPage(limit: Int, offset: Int): List<AuditLog> {
        return withContext(Dispatchers.IO) {
            dao.getPage(limit, offset)
        }
    }

    /**
     * Get total log count
     */
    suspend fun getTotalCount(): Int {
        return withContext(Dispatchers.IO) {
            dao.count()
        }
    }

    /**
     * Get log count since a timestamp
     */
    suspend fun getCountSince(start: Instant): Int {
        return withContext(Dispatchers.IO) {
            dao.countSince(start)
        }
    }

    /**
     * Get failed operation count since a timestamp
     */
    suspend fun getFailedCountSince(start: Instant): Int {
        return withContext(Dispatchers.IO) {
            dao.countByStatusSince(OperationStatus.FAILED, start)
        }
    }

    /**
     * Delete logs older than a timestamp (maintenance)
     * Use with extreme caution - audit logs should generally be retained
     */
    suspend fun deleteLogsOlderThan(before: Instant): Int {
        return withContext(Dispatchers.IO) {
            dao.deleteOlderThan(before)
        }
    }
}