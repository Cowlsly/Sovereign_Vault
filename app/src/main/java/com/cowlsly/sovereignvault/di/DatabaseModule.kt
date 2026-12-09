package com.cowlsly.sovereignvault.di

import android.content.Context
import androidx.room.Room
import com.cowlsly.sovereignvault.data.local.AppDatabase
import com.cowlsly.sovereignvault.data.local.CredentialAliasDao
import com.cowlsly.sovereignvault.data.local.AgentIdentityDao
import com.cowlsly.sovereignvault.data.local.AuditLogDao
import com.cowlsly.sovereignvault.data.local.ProviderConfigDao
import com.cowlsly.sovereignvault.data.local.CredentialAgentAccessDao
import io.insert.koin.core.context.module

/**
 * Database dependency injection module.
 * Provides Room database and DAOs.
 */
val DatabaseModule = module {
    // Room Database
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "sovereign_vault.db"
        ).apply {
            // Enable destructive migration for development; use proper migrations in production
            fallbackToDestructiveMigration()
            // Enable multi-instance invalidation for multi-process scenarios
            enableMultiInstanceInvalidation()
        }.build()
    }

    // DAOs
    single { get<AppDatabase>().credentialAliasDao() }
    single { get<AppDatabase>().agentIdentityDao() }
    single { get<AppDatabase>().auditLogDao() }
    single { get<AppDatabase>().providerConfigDao() }
    single { get<AppDatabase>().credentialAgentAccessDao() }
}
