package com.cowlsly.sovereignvault.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Transaction
import com.cowlsly.sovereignvault.data.model.ProviderConfig
import com.cowlsly.sovereignvault.data.model.ProviderType
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.flow.Flow

/**
 * DAO for ProviderConfig entities
 */
@Dao
interface ProviderConfigDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(config: ProviderConfig): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(configs: List<ProviderConfig>)

    @Update
    suspend fun update(config: ProviderConfig): Int

    @Delete
    suspend fun delete(config: ProviderConfig): Int

    @Query("DELETE FROM provider_configs WHERE id = :id")
    suspend fun deleteById(id: UUID): Int

    @Query("SELECT * FROM provider_configs WHERE id = :id")
    suspend fun getById(id: UUID): ProviderConfig?

    @Query("SELECT * FROM provider_configs WHERE provider_type = :type")
    suspend fun getByProviderType(type: ProviderType): ProviderConfig?

    @Query("SELECT * FROM provider_configs WHERE is_enabled = 1")
    suspend fun getEnabledProviders(): List<ProviderConfig>

    @Query("SELECT * FROM provider_configs WHERE is_enabled = 1")
    fun getEnabledProvidersFlow(): Flow<List<ProviderConfig>>

    @Query("SELECT * FROM provider_configs ORDER BY created_at DESC")
    fun getAll(): Flow<List<ProviderConfig>>

    @Query("SELECT * FROM provider_configs ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getPage(limit: Int, offset: Int): List<ProviderConfig>

    @Query("SELECT COUNT(*) FROM provider_configs")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM provider_configs WHERE is_enabled = 1")
    suspend fun countEnabled(): Int

    @Transaction
    suspend fun upsert(config: ProviderConfig) {
        insert(config)
    }

    @Query("UPDATE provider_configs SET is_enabled = :enabled, updated_at = :now WHERE id = :id")
    suspend fun setEnabled(id: UUID, enabled: Boolean, now: Instant = Instant.now()): Int

    @Query("UPDATE provider_configs SET read_only = :readOnly, updated_at = :now WHERE id = :id")
    suspend fun setReadOnly(id: UUID, readOnly: Boolean, now: Instant = Instant.now()): Int

    @Query("UPDATE provider_configs SET encrypted_auth_config = :config, auth_config_key_version = :version, updated_at = :now WHERE id = :id")
    suspend fun updateAuthConfig(id: UUID, config: String, version: Long, now: Instant = Instant.now()): Int

    @Query("UPDATE provider_configs SET last_connected_at = :now, health_status = :status, health_error = :error WHERE id = :id")
    suspend fun updateHealth(
        id: UUID,
        now: Instant,
        status: String,
        error: String?
    ): Int

    @Query("UPDATE provider_configs SET current_month_spend_cents = :spend, updated_at = :now WHERE id = :id")
    suspend fun updateSpend(id: UUID, spend: Long, now: Instant = Instant.now()): Int

    @Query("UPDATE provider_configs SET monthly_budget_cents = :budget, updated_at = :now WHERE id = :id")
    suspend fun updateBudget(id: UUID, budget: Long, now: Instant = Instant.now()): Int

    @Query("SELECT * FROM provider_configs WHERE configured_by = :configuredBy ORDER BY created_at DESC")
    suspend fun getByConfigurator(configuredBy: String): List<ProviderConfig>
}