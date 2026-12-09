package com.cowlsly.sovereignvault.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.cowlsly.sovereignvault.data.model.CredentialAlias
import com.cowlsly.sovereignvault.data.model.AgentIdentity
import com.cowlsly.sovereignvault.data.model.AuditLog
import com.cowlsly.sovereignvault.data.model.ProviderConfig
import com.cowlsly.sovereignvault.data.model.CredentialAgentAccess

/**
 * Sovereign Vault Room Database
 *
 * Entities:
 * - CredentialAlias: Encrypted credential references with metadata
 * - AgentIdentity: Registered AI agent identities and permissions
 * - AuditLog: Immutable audit trail of all operations
 * - ProviderConfig: Cloud provider configurations and capabilities
 * - CredentialAgentAccess: Per-secret, per-agent access matrix (toggle switches)
 */
@Database(
    entities = [
        CredentialAlias::class,
        AgentIdentity::class,
        AuditLog::class,
        ProviderConfig::class,
        CredentialAgentAccess::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun credentialAliasDao(): CredentialAliasDao
    abstract fun agentIdentityDao(): AgentIdentityDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun providerConfigDao(): ProviderConfigDao
    abstract fun credentialAgentAccessDao(): CredentialAgentAccessDao

    companion object {
        const val DATABASE_NAME = "sovereign_vault.db"
    }
}
