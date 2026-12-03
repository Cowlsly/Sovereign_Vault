package com.cowlsly.sovereignvault.di

import android.content.Context
import android.os.Build
import androidx.room.Room
import com.cowlsly.sovereignvault.data.local.AppDatabase
import com.cowlsly.sovereignvault.data.local.AgentIdentityDao
import com.cowlsly.sovereignvault.data.local.AuditLogDao
import com.cowlsly.sovereignvault.data.local.CredentialAliasDao
import com.cowlsly.sovereignvault.data.local.CredentialAgentAccessDao
import com.cowlsly.sovereignvault.data.local.ProviderConfigDao
import com.cowlsly.sovereignvault.data.repository.AgentRepository
import com.cowlsly.sovereignvault.data.repository.AuditRepository
import com.cowlsly.sovereignvault.data.repository.CredentialAgentAccessRepository
import com.cowlsly.sovereignvault.data.repository.CredentialRepository
import com.cowlsly.sovereignvault.data.repository.ProviderRepository
import com.cowlsly.sovereignvault.security.CredentialBroker
import com.cowlsly.sovereignvault.security.GcpAuthModule
import com.cowlsly.sovereignvault.security.KeyManager
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.hilt.InstallIn
import dagger.hilt.android.scopes.ApplicationScoped
import dagger.Module
import dagger.Provides
import io.insert.koin.android.ext.koin.androidContext
import io.insert.koin.core.context.startKoin
import io.insert.koin.core.logger.Level
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Hilt modules for dependency injection.
 * Provides Room database, DAOs, repositories, and security services.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @ApplicationScoped
    @JvmStatic
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "sovereign_vault.db"
        ).apply {
            fallbackToDestructiveMigration()
            enableMultiInstanceInvalidation()
        }.build()
    }

    @Provides
    @Singleton
    @JvmStatic
    fun provideCredentialAliasDao(database: AppDatabase): CredentialAliasDao {
        return database.credentialAliasDao()
    }

    @Provides
    @Singleton
    @JvmStatic
    fun provideAgentIdentityDao(database: AppDatabase): AgentIdentityDao {
        return database.agentIdentityDao()
    }

    @Provides
    @Singleton
    @JvmStatic
    fun provideAuditLogDao(database: AppDatabase): AuditLogDao {
        return database.auditLogDao()
    }

    @Provides
    @Singleton
    @JvmStatic
    fun provideProviderConfigDao(database: AppDatabase): ProviderConfigDao {
        return database.providerConfigDao()
    }

    @Provides
    @Singleton
    @JvmStatic
    fun provideCredentialAgentAccessDao(database: AppDatabase): CredentialAgentAccessDao {
        return database.credentialAgentAccessDao()
    }
}

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    @JvmStatic
    fun provideCredentialRepository(
        dao: CredentialAliasDao,
        keyManager: KeyManager,
        credentialAgentAccessRepository: CredentialAgentAccessRepository
    ): CredentialRepository {
        return CredentialRepository(dao, keyManager, credentialAgentAccessRepository)
    }

    @Provides
    @Singleton
    @JvmStatic
    fun provideCredentialAgentAccessRepository(
        dao: CredentialAgentAccessDao
    ): CredentialAgentAccessRepository {
        return CredentialAgentAccessRepository(dao)
    }

    @Provides
    @Singleton
    @JvmStatic
    fun provideAgentRepository(dao: AgentIdentityDao): AgentRepository {
        return AgentRepository(dao)
    }

    @Provides
    @Singleton
    @JvmStatic
    fun provideAuditRepository(dao: AuditLogDao): AuditRepository {
        return AuditRepository(dao)
    }

    @Provides
    @Singleton
    @JvmStatic
    fun provideProviderRepository(
        dao: ProviderConfigDao,
        keyManager: KeyManager
    ): ProviderRepository {
        return ProviderRepository(dao, keyManager)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object SecurityModule {

    @Provides
    @Singleton
    @JvmStatic
    fun provideKeyManager(@ApplicationContext context: Context): KeyManager {
        return KeyManager.init(context)
    }

    @Provides
    @Singleton
    @JvmStatic
    fun provideCredentialBroker(
        @ApplicationContext context: Context,
        keyManager: KeyManager,
        credentialRepository: CredentialRepository,
        providerRepository: ProviderRepository,
        auditRepository: AuditRepository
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
    @JvmStatic
    fun provideGcpAuthModule(
        @ApplicationContext context: Context,
        keyManager: KeyManager,
        providerRepository: ProviderRepository
    ): GcpAuthModule {
        return GcpAuthModule(context, keyManager, providerRepository)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    @JvmStatic
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .serializeNulls()
            .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            .create()
    }

    @Provides
    @Singleton
    @JvmStatic
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor()
        logging.level = if (BuildConfig.DEBUG)
            HttpLoggingInterceptor.Level.BODY
        else
            HttpLoggingInterceptor.Level.NONE

        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }
}

@Module
@InstallIn(SingletonComponent::class)
object McpModule {

    @Provides
    @Singleton
    @JvmStatic
    fun provideMcpBridgeService(): com.cowlsly.sovereignvault.mcp.McpBridgeService {
        return com.cowlsly.sovereignvault.mcp.McpBridgeService()
    }

    @Provides
    @Singleton
    @JvmStatic
    fun provideMcpClientManager(
        @ApplicationContext context: Context,
        agentRepository: AgentRepository
    ): com.cowlsly.sovereignvault.mcp.McpClientManager {
        return com.cowlsly.sovereignvault.mcp.McpClientManager(context, agentRepository)
    }
}

// Hilt Entry Point for Koin interop (if needed)
@InstallIn(SingletonComponent::class)
@Module
object KoinModule {

    @Provides
    @Singleton
    @JvmStatic
    fun provideKoinInitializer(@ApplicationContext context: Context): KoinInitializer {
        return KoinInitializer(context)
    }
}

class KoinInitializer @Inject constructor(@ApplicationContext context: Context) {
    init {
        // Initialize Koin modules for any components that still use it
        startKoin {
            androidLogger(Level.INFO)
            androidContext(context)
            modules(
                AppModule,
                DatabaseModule,
                NetworkModule,
                SecurityModule
            )
        }
    }
}
