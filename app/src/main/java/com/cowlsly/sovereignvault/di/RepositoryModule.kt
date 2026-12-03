package com.cowlsly.sovereignvault.di

import com.cowlsly.sovereignvault.data.repository.AgentRepository
import com.cowlsly.sovereignvault.data.repository.AuditRepository
import com.cowlsly.sovereignvault.data.repository.CredentialAgentAccessRepository
import com.cowlsly.sovereignvault.data.repository.CredentialRepository
import com.cowlsly.sovereignvault.data.repository.ProviderRepository
import io.insert.koin.core.context.module

/**
 * Repository dependency injection module.
 * Provides data repositories for the domain layer.
 */
val RepositoryModule = module {
    single { CredentialRepository(get(), get(), get()) }
    single { CredentialAgentAccessRepository(get()) }
    single { AgentRepository(get()) }
    single { AuditRepository(get()) }
    single { ProviderRepository(get(), get()) }
}
