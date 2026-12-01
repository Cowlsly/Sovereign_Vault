package com.cowlsly.sovereignvault.di

import com.cowlsly.sovereignvault.mcp.McpBridgeService
import com.cowlsly.sovereignvault.mcp.McpClientManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * MCP Module for Hilt DI
 * 
 * Provides MCP Bridge Service and Client Manager.
 */
@Module
@InstallIn(SingletonComponent::class)
object McpModule {

    @Provides
    @Singleton
    fun provideMcpBridgeService(): McpBridgeService {
        // Service is created by Android system, but we provide a reference
        // Actual instance is managed by Android lifecycle
        return McpBridgeService()
    }

    @Provides
    @Singleton
    fun provideMcpClientManager(
        context: android.content.Context,
        agentRepository: com.cowlsly.sovereignvault.data.repository.AgentRepository
    ): McpClientManager {
        return McpClientManager(context, agentRepository)
    }
}