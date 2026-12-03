package com.cowlsly.sovereignvault.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.cowlsly.sovereignvault.data.model.CredentialAgentAccess
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.flow.Flow

/**
 * DAO for CredentialAgentAccess entities — the per-secret, per-agent access matrix.
 */
@Dao
interface CredentialAgentAccessDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(access: CredentialAgentAccess): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(accessList: List<CredentialAgentAccess>)

    @Update
    suspend fun update(access: CredentialAgentAccess): Int

    @Delete
    suspend fun delete(access: CredentialAgentAccess): Int

    @Query("DELETE FROM credential_agent_access WHERE id = :id")
    suspend fun deleteById(id: UUID): Int

    @Query("SELECT * FROM credential_agent_access WHERE credential_alias_id = :aliasId")
    suspend fun getByCredentialAlias(aliasId: UUID): List<CredentialAgentAccess>

    @Query("SELECT * FROM credential_agent_access WHERE agent_id = :agentId")
    suspend fun getByAgentId(agentId: String): List<CredentialAgentAccess>

    @Query("""
        SELECT * FROM credential_agent_access
        WHERE credential_alias_id = :aliasId AND agent_id = :agentId
    """)
    suspend fun getByCredentialAndAgent(aliasId: UUID, agentId: String): CredentialAgentAccess?

    @Query("""
        SELECT caa.* FROM credential_agent_access caa
        JOIN credential_aliases ca ON caa.credential_alias_id = ca.id
        WHERE ca.alias = :alias AND caa.agent_id = :agentId
    """)
    suspend fun getAccessForCredentialAndAgent(alias: String, agentId: String): CredentialAgentAccess?

    @Query("""
        SELECT caa.agent_id, caa.is_enabled
        FROM credential_agent_access caa
        WHERE caa.credential_alias_id = :aliasId
    """)
    fun getAccessMapForCredential(aliasId: UUID): Flow<List<CredentialAgentAccess>>

    @Query("""
        UPDATE credential_agent_access
        SET is_enabled = :enabled, updated_at = :now
        WHERE credential_alias_id = :aliasId AND agent_id = :agentId
    """)
    suspend fun setAccess(aliasId: UUID, agentId: String, enabled: Boolean, now: Instant = Instant.now()): Int

    @Query("DELETE FROM credential_agent_access WHERE credential_alias_id = :aliasId")
    suspend fun deleteAllForCredential(aliasId: UUID): Int

    @Query("DELETE FROM credential_agent_access WHERE agent_id = :agentId")
    suspend fun deleteAllForAgent(agentId: String): Int
}
