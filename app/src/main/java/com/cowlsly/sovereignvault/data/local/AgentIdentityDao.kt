package com.cowlsly.sovereignvault.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Transaction
import com.cowlsly.sovereignvault.data.model.AgentIdentity
import com.cowlsly.sovereignvault.data.model.AgentType
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.flow.Flow

/**
 * DAO for AgentIdentity entities
 */
@Dao
interface AgentIdentityDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(agent: AgentIdentity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(agents: List<AgentIdentity>)

    @Update
    suspend fun update(agent: AgentIdentity): Int

    @Delete
    suspend fun delete(agent: AgentIdentity): Int

    @Query("DELETE FROM agent_identities WHERE id = :id")
    suspend fun deleteById(id: UUID): Int

    @Query("SELECT * FROM agent_identities WHERE id = :id")
    suspend fun getById(id: UUID): AgentIdentity?

    @Query("SELECT * FROM agent_identities WHERE agent_id = :agentId")
    suspend fun getByAgentId(agentId: String): AgentIdentity?

    @Query("SELECT * FROM agent_identities WHERE agent_type = :type")
    suspend fun getByType(type: AgentType): List<AgentIdentity>

    @Query("SELECT * FROM agent_identities WHERE is_active = 1")
    suspend fun getActiveAgents(): List<AgentIdentity>

    @Query("SELECT * FROM agent_identities WHERE is_active = 1")
    fun getActiveAgentsFlow(): Flow<List<AgentIdentity>>

    @Query("SELECT * FROM agent_identities WHERE access_expires_at IS NOT NULL AND access_expires_at < :now")
    suspend fun getExpiredAccess(now: Instant = Instant.now()): List<AgentIdentity>

    @Query("SELECT * FROM agent_identities ORDER BY created_at DESC")
    fun getAll(): Flow<List<AgentIdentity>>

    @Query("SELECT * FROM agent_identities ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getPage(limit: Int, offset: Int): List<AgentIdentity>

    @Query("SELECT COUNT(*) FROM agent_identities")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM agent_identities WHERE is_active = 1")
    suspend fun countActive(): Int

    @Transaction
    suspend fun upsert(agent: AgentIdentity) {
        insert(agent)
    }

    @Query("UPDATE agent_identities SET is_active = :active, updated_at = :now WHERE id = :id")
    suspend fun setActive(id: UUID, active: Boolean, now: Instant = Instant.now()): Int

    @Query("UPDATE agent_identities SET last_seen_at = :now WHERE agent_id = :agentId")
    suspend fun updateLastSeen(agentId: String, now: Instant = Instant.now()): Int

    @Query("UPDATE agent_identities SET permissions = :permissions, updated_at = :now WHERE id = :id")
    suspend fun updatePermissions(id: UUID, permissions: Map<String, List<com.cowlsly.sovereignvault.data.model.PermissionScope>>, now: Instant = Instant.now()): Int

    @Query("SELECT * FROM agent_identities WHERE registered_by = :registeredBy ORDER BY created_at DESC")
    suspend fun getByRegistrar(registeredBy: String): List<AgentIdentity>
}