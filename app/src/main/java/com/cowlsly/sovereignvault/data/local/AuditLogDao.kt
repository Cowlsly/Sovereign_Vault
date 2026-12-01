package com.cowlsly.sovereignvault.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.cowlsly.sovereignvault.data.model.AuditLog
import com.cowlsly.sovereignvault.data.model.OperationStatus
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.flow.Flow

/**
 * DAO for AuditLog entities
 * Audit logs are immutable - only insert and read operations
 */
@Dao
interface AuditLogDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(log: AuditLog): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(logs: List<AuditLog>)

    @Transaction
    suspend fun upsert(log: AuditLog) {
        insert(log)
    }

    @Query("SELECT * FROM audit_logs WHERE id = :id")
    suspend fun getById(id: UUID): AuditLog?

    @Query("SELECT * FROM audit_logs WHERE agent_id = :agentId ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getByAgentId(agentId: String, limit: Int = 100): List<AuditLog>

    @Query("SELECT * FROM audit_logs WHERE operator_id = :operatorId ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getByOperatorId(operatorId: String, limit: Int = 100): List<AuditLog>

    @Query("SELECT * FROM audit_logs WHERE provider_id = :providerId ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getByProviderId(providerId: UUID, limit: Int = 100): List<AuditLog>

    @Query("SELECT * FROM audit_logs WHERE credential_alias_id = :aliasId ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getByCredentialAliasId(aliasId: UUID, limit: Int = 100): List<AuditLog>

    @Query("SELECT * FROM audit_logs WHERE operation_type = :operationType ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getByOperationType(operationType: String, limit: Int = 100): List<AuditLog>

    @Query("SELECT * FROM audit_logs WHERE status = :status ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getByStatus(status: OperationStatus, limit: Int = 100): List<AuditLog>

    @Query("SELECT * FROM audit_logs WHERE timestamp >= :start AND timestamp <= :end ORDER BY timestamp DESC")
    suspend fun getByDateRange(start: Instant, end: Instant): List<AuditLog>

    @Query("SELECT * FROM audit_logs WHERE correlation_id = :correlationId ORDER BY timestamp DESC")
    suspend fun getByCorrelationId(correlationId: String): List<AuditLog>

    @Query("SELECT * FROM audit_logs WHERE session_id = :sessionId ORDER BY timestamp DESC")
    suspend fun getBySessionId(sessionId: String): List<AuditLog>

    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAll(): Flow<List<AuditLog>>

    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT :limit OFFSET :offset")
    suspend fun getPage(limit: Int, offset: Int): List<AuditLog>

    @Query("SELECT COUNT(*) FROM audit_logs")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM audit_logs WHERE timestamp >= :start")
    suspend fun countSince(start: Instant): Int

    @Query("SELECT COUNT(*) FROM audit_logs WHERE status = :status AND timestamp >= :start")
    suspend fun countByStatusSince(status: OperationStatus, start: Instant): Int

    // Maintenance operations (use with caution)
    @Query("DELETE FROM audit_logs WHERE timestamp < :before")
    suspend fun deleteOlderThan(before: Instant): Int

    @Query("SELECT COUNT(*) FROM audit_logs WHERE timestamp < :before")
    suspend fun countOlderThan(before: Instant): Int
}