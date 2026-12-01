package com.cowlsly.sovereignvault.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Transaction
import com.cowlsly.sovereignvault.data.model.CredentialAlias
import com.cowlsly.sovereignvault.data.model.AliasStatus
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.flow.Flow

/**
 * DAO for CredentialAlias entities
 */
@Dao
interface CredentialAliasDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(alias: CredentialAlias): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(aliases: List<CredentialAlias>)

    @Update
    suspend fun update(alias: CredentialAlias): Int

    @Delete
    suspend fun delete(alias: CredentialAlias): Int

    @Query("DELETE FROM credential_aliases WHERE id = :id")
    suspend fun deleteById(id: UUID): Int

    @Query("SELECT * FROM credential_aliases WHERE id = :id")
    suspend fun getById(id: UUID): CredentialAlias?

    @Query("SELECT * FROM credential_aliases WHERE alias = :alias")
    suspend fun getByAlias(alias: String): CredentialAlias?

    @Query("SELECT * FROM credential_aliases WHERE provider_id = :providerId")
    suspend fun getByProviderId(providerId: UUID): List<CredentialAlias>

    @Query("SELECT * FROM credential_aliases WHERE status = :status")
    suspend fun getByStatus(status: AliasStatus): List<CredentialAlias>

    @Query("SELECT * FROM credential_aliases WHERE expires_at IS NOT NULL AND expires_at < :now")
    suspend fun getExpired(now: Instant = Instant.now()): List<CredentialAlias>

    @Query("SELECT * FROM credential_aliases WHERE next_rotation_at IS NOT NULL AND next_rotation_at < :now")
    suspend fun getDueForRotation(now: Instant = Instant.now()): List<CredentialAlias>

    @Query("SELECT * FROM credential_aliases ORDER BY created_at DESC")
    fun getAll(): Flow<List<CredentialAlias>>

    @Query("SELECT * FROM credential_aliases ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getPage(limit: Int, offset: Int): List<CredentialAlias>

    @Query("SELECT COUNT(*) FROM credential_aliases")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM credential_aliases WHERE status = :status")
    suspend fun countByStatus(status: AliasStatus): Int

    @Transaction
    suspend fun upsert(alias: CredentialAlias) {
        insert(alias)
    }

    @Query("UPDATE credential_aliases SET status = :status, updated_at = :now WHERE id = :id")
    suspend fun updateStatus(id: UUID, status: AliasStatus, now: Instant = Instant.now()): Int

    @Query("UPDATE credential_aliases SET encrypted_value = :encryptedValue, key_version = :keyVersion, last_rotated_at = :now, next_rotation_at = :nextRotation, updated_at = :now WHERE id = :id")
    suspend fun updateEncryptedValue(
        id: UUID,
        encryptedValue: String,
        keyVersion: Long,
        now: Instant,
        nextRotation: Instant?
    ): Int

    @Query("SELECT * FROM credential_aliases WHERE created_by = :createdBy ORDER BY created_at DESC")
    suspend fun getByCreator(createdBy: String): List<CredentialAlias>

    @Query("SELECT * FROM credential_aliases WHERE credential_type = :type ORDER BY created_at DESC")
    suspend fun getByType(type: com.cowlsly.sovereignvault.data.model.CredentialType): List<CredentialAlias>
}