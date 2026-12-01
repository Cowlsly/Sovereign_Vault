package com.cowlsly.sovereignvault.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.Index
import androidx.room.ForeignKey
import java.time.Instant
import java.util.UUID

/**
 * Credential Alias - A secure reference to a credential stored in the broker.
 * The actual credential material is encrypted and stored separately (Keystore/Secret Manager).
 * Agents resolve aliases through the broker without receiving raw credentials.
 */
@Entity(
    tableName = "credential_aliases",
    indices = [
        Index(value = ["alias"], unique = true),
        Index(value = ["provider_id"]),
        Index(value = ["status"]),
        Index(value = ["expires_at"])
    ]
)
data class CredentialAlias(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    
    // Human-readable alias for the credential
    @ColumnInfo(name = "alias") val alias: String,
    
    // Type of credential
    @ColumnInfo(name = "credential_type") val credentialType: CredentialType,
    
    // Associated provider (if any)
    @ColumnInfo(name = "provider_id") val providerId: UUID?,
    
    // Provider-specific resource identifier (e.g., project ID, secret name)
    @ColumnInfo(name = "resource_id") val resourceId: String?,
    
    // Encrypted credential material (Base64 encoded, encrypted with alias-specific key)
    @ColumnInfo(name = "encrypted_value") val encryptedValue: String?,
    
    // Key version for rotation tracking
    @ColumnInfo(name = "key_version") val keyVersion: Long = 1,
    
    // Status of the alias
    @ColumnInfo(name = "status") val status: AliasStatus = AliasStatus.ACTIVE,
    
    // Expiration timestamp
    @ColumnInfo(name = "expires_at") val expiresAt: Instant?,
    
    // Rotation schedule (cron expression or interval)
    @ColumnInfo(name = "rotation_schedule") val rotationSchedule: String?,
    
    // Last rotation timestamp
    @ColumnInfo(name = "last_rotated_at") val lastRotatedAt: Instant?,
    
    // Next rotation due
    @ColumnInfo(name = "next_rotation_at") val nextRotationAt: Instant?,
    
    // Metadata as JSON
    @ColumnInfo(name = "metadata") val metadata: Map<String, String> = emptyMap(),
    
    // Creation timestamp
    @ColumnInfo(name = "created_at") val createdAt: Instant = Instant.now(),
    
    // Last updated timestamp
    @ColumnInfo(name = "updated_at") val updatedAt: Instant = Instant.now(),
    
    // Created by (agent or human)
    @ColumnInfo(name = "created_by") val createdBy: String?,
    
    // Description for humans
    @ColumnInfo(name = "description") val description: String?
) {
    fun isExpired(): Boolean = expiresAt?.isBefore(Instant.now()) == true
    
    fun needsRotation(): Boolean = nextRotationAt?.isBefore(Instant.now()) == true
    
    fun copyWithUpdatedValue(newEncryptedValue: String, newKeyVersion: Long): CredentialAlias {
        return copy(
            encryptedValue = newEncryptedValue,
            keyVersion = newKeyVersion,
            updatedAt = Instant.now(),
            lastRotatedAt = Instant.now(),
            nextRotationAt = rotationSchedule?.let { calculateNextRotation(it) }
        )
    }
    
    private fun calculateNextRotation(schedule: String): Instant {
        // Simple implementation - in production use a proper cron parser
        return Instant.now().plusSeconds(86400 * 30) // Default 30 days
    }
}

/**
 * Agent Identity - Registered AI agents with scoped permissions.
 * Each agent has independent permissions and revocation controls.
 */
@Entity(
    tableName = "agent_identities",
    indices = [
        Index(value = ["agent_id"], unique = true),
        Index(value = ["agent_type"]),
        Index(value = ["is_active"])
    ]
)
data class AgentIdentity(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    
    // Unique agent identifier (e.g., "marla-ai", "vaelor-ai")
    @ColumnInfo(name = "agent_id") val agentId: String,
    
    // Agent type from enum
    @ColumnInfo(name = "agent_type") val agentType: AgentType,
    
    // Display name
    @ColumnInfo(name = "display_name") val displayName: String,
    
    // Public key for agent authentication (PEM format)
    @ColumnInfo(name = "public_key_pem") val publicKeyPem: String?,
    
    // Scoped permissions as JSON map: provider_id -> list of PermissionScope
    @ColumnInfo(name = "permissions") val permissions: Map<String, List<PermissionScope>> = emptyMap(),
    
    // Resource-level restrictions (e.g., specific projects, secrets)
    @ColumnInfo(name = "resource_restrictions") val resourceRestrictions: Map<String, List<String>> = emptyMap(),
    
    // Default access level
    @ColumnInfo(name = "default_access") val defaultAccess: PermissionScope = PermissionScope.READ,
    
    // Time-limited access expiration
    @ColumnInfo(name = "access_expires_at") val accessExpiresAt: Instant?,
    
    // Rate limiting (requests per minute)
    @ColumnInfo(name = "rate_limit_rpm") val rateLimitRpm: Int = 60,
    
    // Require approval for consequential operations
    @ColumnInfo(name = "require_approval") val requireApproval: Boolean = true,
    
    // Session timeout (seconds)
    @ColumnInfo(name = "session_timeout_seconds") val sessionTimeoutSeconds: Int = 3600,
    
    // Replay protection enabled
    @ColumnInfo(name = "replay_protection") val replayProtection: Boolean = true,
    
    // Active status
    @ColumnInfo(name = "is_active") val isActive: Boolean = true,
    
    // Last seen timestamp
    @ColumnInfo(name = "last_seen_at") val lastSeenAt: Instant?,
    
    // Creation timestamp
    @ColumnInfo(name = "created_at") val createdAt: Instant = Instant.now(),
    
    // Last updated timestamp
    @ColumnInfo(name = "updated_at") val updatedAt: Instant = Instant.now(),
    
    // Registered by (human operator)
    @ColumnInfo(name = "registered_by") val registeredBy: String?,
    
    // Notes
    @ColumnInfo(name = "notes") val notes: String?
) {
    fun hasPermission(providerId: String, scope: PermissionScope): Boolean {
        val providerPermissions = permissions[providerId] ?: permissions["*"] ?: emptyList()
        return providerPermissions.contains(scope) || 
               (defaultAccess.value >= scope.value && providerPermissions.contains(defaultAccess))
    }
    
    fun isAccessExpired(): Boolean = accessExpiresAt?.isBefore(Instant.now()) == true
    
    fun canAccessResource(providerId: String, resourceId: String): Boolean {
        val restrictions = resourceRestrictions[providerId] ?: resourceRestrictions["*"] ?: emptyList()
        return restrictions.isEmpty() || restrictions.contains(resourceId) || restrictions.contains("*")
    }
}

/**
 * Audit Log - Immutable record of all operations for compliance and debugging.
 * Write-once, never modified or deleted.
 */
@Entity(
    tableName = "audit_logs",
    indices = [
        Index(value = ["timestamp"]),
        Index(value = ["agent_id"]),
        Index(value = ["operation_type"]),
        Index(value = ["status"]),
        Index(value = ["resource_id"])
    ]
)
data class AuditLog(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    
    // Operation type (e.g., "credential.resolve", "provider.list", "agent.authenticate")
    @ColumnInfo(name = "operation_type") val operationType: String,
    
    // Agent that performed the operation
    @ColumnInfo(name = "agent_id") val agentId: String?,
    
    // Human operator (if initiated by human)
    @ColumnInfo(name = "operator_id") val operatorId: String?,
    
    // Resource affected
    @ColumnInfo(name = "resource_id") val resourceId: String?,
    
    // Provider involved
    @ColumnInfo(name = "provider_id") val providerId: UUID?,
    
    // Credential alias used (if any)
    @ColumnInfo(name = "credential_alias_id") val credentialAliasId: UUID?,
    
    // Operation status
    @ColumnInfo(name = "status") val status: OperationStatus,
    
    // Request details (sanitized, no secrets)
    @ColumnInfo(name = "request_metadata") val requestMetadata: Map<String, String> = emptyMap(),
    
    // Response summary (sanitized)
    @ColumnInfo(name = "response_summary") val responseSummary: String?,
    
    // Error details (if failed)
    @ColumnInfo(name = "error_details") val errorDetails: String?,
    
    // Duration in milliseconds
    @ColumnInfo(name = "duration_ms") val durationMs: Long?,
    
    // Client IP / device info
    @ColumnInfo(name = "client_info") val clientInfo: String?,
    
    // Correlation ID for tracing
    @ColumnInfo(name = "correlation_id") val correlationId: String?,
    
    // Timestamp
    @ColumnInfo(name = "timestamp") val timestamp: Instant = Instant.now(),
    
    // Device ID (for device-bound operations)
    @ColumnInfo(name = "device_id") val deviceId: String?,
    
    // Session ID
    @ColumnInfo(name = "session_id") val sessionId: String?
)

/**
 * Provider Configuration - Cloud provider connections and capabilities.
 */
@Entity(
    tableName = "provider_configs",
    indices = [
        Index(value = ["provider_type"], unique = true),
        Index(value = ["is_enabled"])
    ]
)
data class ProviderConfig(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    
    // Provider type
    @ColumnInfo(name = "provider_type") val providerType: ProviderType,
    
    // Display name
    @ColumnInfo(name = "display_name") val displayName: String,
    
    // Authentication method
    @ColumnInfo(name = "auth_method") val authMethod: AuthMethod,
    
    // Encrypted authentication configuration
    @ColumnInfo(name = "encrypted_auth_config") val encryptedAuthConfig: String?,
    
    // Auth config key version
    @ColumnInfo(name = "auth_config_key_version") val authConfigKeyVersion: Long = 1,
    
    // Enabled status
    @ColumnInfo(name = "is_enabled") val isEnabled: Boolean = false,
    
    // Read-only mode
    @ColumnInfo(name = "read_only") val readOnly: Boolean = true,
    
    // Supported operations
    @ColumnInfo(name = "supported_operations") val supportedOperations: List<String> = emptyList(),
    
    // Rate limits
    @ColumnInfo(name = "rate_limit_rpm") val rateLimitRpm: Int = 100,
    
    // Cost tracking enabled
    @ColumnInfo(name = "cost_tracking_enabled") val costTrackingEnabled: Boolean = true,
    
    // Approved monthly budget (in USD cents)
    @ColumnInfo(name = "monthly_budget_cents") val monthlyBudgetCents: Long = 0,
    
    // Current month spend (in USD cents)
    @ColumnInfo(name = "current_month_spend_cents") val currentMonthSpendCents: Long = 0,
    
    // Last successful connection
    @ColumnInfo(name = "last_connected_at") val lastConnectedAt: Instant?,
    
    // Last health check
    @ColumnInfo(name = "last_health_check_at") val lastHealthCheckAt: Instant?,
    
    // Health status
    @ColumnInfo(name = "health_status") val healthStatus: String = "unknown",
    
    // Error message (if unhealthy)
    @ColumnInfo(name = "health_error") val healthError: String?,
    
    // Configuration metadata
    @ColumnInfo(name = "config_metadata") val configMetadata: Map<String, String> = emptyMap(),
    
    // Creation timestamp
    @ColumnInfo(name = "created_at") val createdAt: Instant = Instant.now(),
    
    // Last updated timestamp
    @ColumnInfo(name = "updated_at") val updatedAt: Instant = Instant.now(),
    
    // Configured by
    @ColumnInfo(name = "configured_by") val configuredBy: String?
) {
    fun isHealthy(): Boolean = healthStatus == "healthy"
    
    fun isBudgetExceeded(): Boolean = currentMonthSpendCents > monthlyBudgetCents && monthlyBudgetCents > 0
}