package com.cowlsly.sovereignvault.di

import android.content.Context
import com.cowlsly.sovereignvault.security.CredentialBroker
import com.cowlsly.sovereignvault.security.GcpAuthModule
import com.cowlsly.sovereignvault.security.KeyManager
import com.google.android.gms.auth.GoogleAuthUtil
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Security Module for Hilt DI
 * 
 * Provides all security-related components:
 * - KeyManager (Android Keystore wrapper)
 * - CredentialBroker (credential resolution without exposure)
 * - GcpAuthModule (multiple GCP auth strategies)
 */
@Module
@InstallIn(SingletonComponent::class)
object SecurityModule {

    @Provides
    @Singleton
    fun provideKeyManager(@dagger.hilt.android.qualifiers.ApplicationContext context: Context): KeyManager {
        return KeyManager(context)
    }

    @Provides
    @Singleton
    fun provideCredentialBroker(
        context: Context,
        keyManager: KeyManager,
        credentialRepository: com.cowlsly.sovereignvault.data.repository.CredentialRepository,
        providerRepository: com.cowlsly.sovereignvault.data.repository.ProviderRepository,
        auditRepository: com.cowlsly.sovereignvault.data.repository.AuditRepository
    ): CredentialBroker {
        return CredentialBroker(
            context = context,
            keyManager = keyManager,
            credentialRepository = credentialRepository,
            providerRepository = providerRepository,
            auditRepository = auditRepository
        )
    }

    @Provides
    @Singleton
    fun provideGcpAuthModule(
        @dagger.hilt.android.qualifiers.ApplicationContext context: Context,
        keyManager: KeyManager,
        providerRepository: com.cowlsly.sovereignvault.data.repository.ProviderRepository
    ): GcpAuthModule {
        return GcpAuthModule(context, keyManager, providerRepository)
    }
}