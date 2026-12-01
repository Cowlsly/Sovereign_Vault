package com.cowlsly.sovereignvault.data.repository

import com.cowlsly.sovereignvault.data.local.ProviderConfigDao
import com.cowlsly.sovereignvault.data.model.ProviderConfig
import com.cowlsly.sovereignvault.data.model.ProviderType
import com.cowlsly.sovereignvault.data.model.AuthMethod
import com.cowlsly.sovereignvault.security.KeyManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

/**
 * Repository for cloud provider configurations.
 * Manages provider connections, authentication, and health monitoring.
 */
class ProviderRepository @Inject constructor(
    private val dao: ProviderConfigDao,
    private val keyManager: KeyManager
) {

    /**
     * Configure a new cloud provider
     */
    suspend fun configureProvider(
        providerType: ProviderType,
        displayName: String,
        authMethod: AuthMethod,
        authConfig: Map<String, String>,
        readOnly: Boolean = true,
        supportedOperations: List<String> = emptyList(),
        rateLimitRpm: Int = 100,
        monthlyBudgetCents: Long = 0,
        costTrackingEnabled: Boolean = true,
        configuredBy: String? = null,
        configMetadata: Map<String, String> = emptyMap()
    ): ProviderConfig {
        return withContext(Dispatchers.IO) {
            val existing = dao.getByProviderType(providerType)
            val encryptedAuthConfig = keyManager.encryptCredential(
                "provider_${providerType.name}",
                com.google.gson.Gson().toJson(authConfig)
            )
            
            val config = existing?.copy(
                displayName = displayName,
                authMethod = authMethod,
                encryptedAuthConfig = encryptedAuthConfig,
                authConfigKeyVersion = (existing.authConfigKeyVersion + 1),
                readOnly = readOnly,
                supportedOperations = supportedOperations,
                rateLimitRpm = rateLimitRpm,
                monthlyBudgetCents = monthlyBudgetCents,
                costTrackingEnabled = costTrackingEnabled,
                configMetadata = configMetadata,
                updatedAt = Instant.now(),
                configuredBy = configuredBy
            ) ?: ProviderConfig(
                providerType = providerType,
                displayName = displayName,
                authMethod = authMethod,
                encryptedAuthConfig = encryptedAuthConfig,
                readOnly = readOnly,
                supportedOperations = supportedOperations,
                rateLimitRpm = rateLimitRpm,
                monthlyBudgetCents = monthlyBudgetCents,
                costTrackingEnabled = costTrackingEnabled,
                configuredBy = configuredBy,
                configMetadata = configMetadata
            )
            
            dao.upsert(config)
            config
        }
    }

    /**
     * Get provider configuration by type
     */
    suspend fun getProvider(providerType: ProviderType): ProviderConfig? {
        return withContext(Dispatchers.IO) {
            dao.getByProviderType(providerType)
        }
    }

    /**
     * Get provider configuration by UUID
     */
    suspend fun getProviderById(id: UUID): ProviderConfig? {
        return withContext(Dispatchers.IO) {
            dao.getById(id)
        }
    }

    /**
     * Get all enabled providers as Flow for UI
     */
    fun getEnabledProviders(): Flow<List<ProviderConfig>> {
        return dao.getEnabledProvidersFlow()
    }

    /**
     * Get all providers as Flow for UI
     */
    fun getAllProviders(): Flow<List<ProviderConfig>> {
        return dao.getAll()
    }

    /**
     * Enable/disable a provider
     */
    suspend fun setProviderEnabled(providerType: ProviderType, enabled: Boolean): Boolean {
        return withContext(Dispatchers.IO) {
            val config = dao.getByProviderType(providerType) ?: return@withContext false
            dao.setEnabled(config.id, enabled) > 0
        }
    }

    /**
     * Set provider read-only mode
     */
    suspend fun setProviderReadOnly(providerType: ProviderType, readOnly: Boolean): Boolean {
        return withContext(Dispatchers.IO) {
            val config = dao.getByProviderType(providerType) ?: return@withContext false
            dao.setReadOnly(config.id, readOnly) > 0
        }
    }

    /**
     * Update provider authentication configuration
     */
    suspend fun updateProviderAuth(
        providerType: ProviderType,
        authConfig: Map<String, String>
    ): Boolean {
        return withContext(Dispatchers.IO) {
            val config = dao.getByProviderType(providerType) ?: return@withContext false
            val encryptedAuthConfig = keyManager.encryptCredential(
                "provider_${providerType.name}",
                com.google.gson.Gson().toJson(authConfig)
            )
            val newVersion = config.authConfigKeyVersion + 1
            dao.updateAuthConfig(config.id, encryptedAuthConfig, newVersion) > 0
        }
    }

    /**
     * Update provider health status
     */
    suspend fun updateHealth(
        providerType: ProviderType,
        status: String,
        error: String? = null
    ): Boolean {
        return withContext(Dispatchers.IO) {
            val config = dao.getByProviderType(providerType) ?: return@withContext false
            dao.updateHealth(config.id, Instant.now(), status, error) > 0
        }
    }

    /**
     * Update provider spend tracking
     */
    suspend fun updateSpend(providerType: ProviderType, spendCents: Long): Boolean {
        return withContext(Dispatchers.IO) {
            val config = dao.getByProviderType(providerType) ?: return@withContext false
            dao.updateSpend(config.id, spendCents) > 0
        }
    }

    /**
     * Update provider budget
     */
    suspend fun updateBudget(providerType: ProviderType, budgetCents: Long): Boolean {
        return withContext(Dispatchers.IO) {
            val config = dao.getByProviderType(providerType) ?: return@withContext false
            dao.updateBudget(config.id, budgetCents) > 0
        }
    }

    /**
     * Decrypt provider auth configuration (for authorized internal use only)
     */
    suspend fun getDecryptedAuthConfig(providerType: ProviderType): Map<String, String>? {
        return withContext(Dispatchers.IO) {
            val config = dao.getByProviderType(providerType) ?: return@withContext null
            val encryptedConfig = config.encryptedAuthConfig ?: return@withContext null
            
            try {
                val json = keyManager.decryptCredential("provider_${providerType.name}", encryptedConfig)
                val type = com.google.gson.reflect.TypeToken<Map<String, String>>(){}.type
                com.google.gson.Gson().fromJson(json, type)
            } catch (e: Exception) {
                android.util.Log.e("ProviderRepository", "Failed to decrypt auth config for $providerType", e)
                null
            }
        }
    }

    /**
     * Check if provider is healthy
     */
    suspend fun isProviderHealthy(providerType: ProviderType): Boolean {
        return withContext(Dispatchers.IO) {
            val config = dao.getByProviderType(providerType)
            config?.isHealthy() == true
        }
    }

    /**
     * Check if provider budget is exceeded
     */
    suspend fun isBudgetExceeded(providerType: ProviderType): Boolean {
        return withContext(Dispatchers.IO) {
            val config = dao.getByProviderType(providerType)
            config?.isBudgetExceeded() == true
        }
    }

    /**
     * Initialize default providers (disabled by default)
     */
    suspend fun initializeDefaultProviders(configuredBy: String): List<ProviderConfig> {
        return withContext(Dispatchers.IO) {
            val defaultProviders = listOf(
                ProviderType.GOOGLE_CLOUD,
                ProviderType.AWS,
                ProviderType.IONOS,
                ProviderType.CLOUDFLARE,
                ProviderType.GITHUB,
                ProviderType.SUPABASE
            )
            
            val providers = mutableListOf<ProviderConfig>()
            
            for (providerType in defaultProviders) {
                val existing = dao.getByProviderType(providerType)
                if (existing == null) {
                    val config = ProviderConfig(
                        providerType = providerType,
                        displayName = providerType.displayName,
                        authMethod = AuthMethod.CUSTOM,
                        isEnabled = false,
                        readOnly = true,
                        configuredBy = configuredBy,
                        notes = "Default provider template - configure authentication to enable"
                    )
                    dao.insert(config)
                    providers.add(config)
                }
            }
            
            providers
        }
    }
}