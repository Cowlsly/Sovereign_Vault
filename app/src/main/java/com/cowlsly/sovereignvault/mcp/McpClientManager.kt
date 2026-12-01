package com.cowlsly.sovereignvault.mcp

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.util.Log
import com.cowlsly.sovereignvault.data.model.AgentIdentity
import com.cowlsly.sovereignvault.data.model.McpModels.*
import com.cowlsly.sovereignvault.data.repository.AgentRepository
import com.cowlsly.sovereignvault.util.AppLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

/**
 * MCP Client Manager
 * 
 * Manages connections to the MCP Bridge Service for AI agents.
 * Agents use this to authenticate, list tools, and call tools.
 * 
 * This runs in the agent's process (or the main app process for internal agents).
 */
@Singleton
class McpClientManager @Inject constructor(
    private val context: Context,
    private val agentRepository: AgentRepository
) {

    private val TAG = "McpClientManager"
    
    // Service connection
    private var service: McpBridgeService? = null
    private var isBound = false
    private val connectionLock = Any()
    
    // Pending requests
    private val pendingRequests = ConcurrentHashMap<String, McpPendingRequest>()
    private val requestIdCounter = AtomicLong(0)
    
    // State
    private val _isConnected = MutableStateFlow(false)
    val isConnected = _isConnected.asStateFlow()
    
    private val _lastError = MutableStateFlow<String?>(null)
    val lastError = _lastError.asStateFlow()
    
    // Agent sessions
    private val agentSessions = ConcurrentHashMap<String, String>() // agentId -> sessionId
    
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, binder: IBinder) {
            synchronized(connectionLock) {
                val bridgeBinder = binder as McpBridgeService.McpBridgeBinder
                service = bridgeBinder.getService()
                isBound = true
                _isConnected.value = true
                _lastError.value = null
                AppLogger.info(TAG, "Connected to MCP Bridge Service")
            }
        }
        
        override fun onServiceDisconnected(name: ComponentName) {
            synchronized(connectionLock) {
                service = null
                isBound = false
                _isConnected.value = false
                AppLogger.warn(TAG, "Disconnected from MCP Bridge Service")
            }
        }
    }
    
    /**
     * Bind to the MCP Bridge Service
     */
    fun bind(): Boolean {
        val intent = Intent(context, McpBridgeService::class.java)
        return try {
            context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        } catch (e: Exception) {
            AppLogger.error(TAG, "Failed to bind to MCP Bridge Service", e)
            false
        }
    }
    
    /**
     * Unbind from the MCP Bridge Service
     */
    fun unbind() {
        if (isBound) {
            context.unbindService(serviceConnection)
            synchronized(connectionLock) {
                service = null
                isBound = false
                _isConnected.value = false
            }
        }
    }
    
    /**
     * Authenticate an agent with the MCP Bridge
     */
    suspend fun authenticateAgent(agentId: String): Result<String> {
        return kotlinx.coroutines.withContext(Dispatchers.IO) {
            val agent = agentRepository.getAgent(agentId).firstOrNull()
                ?: return@withContext Result.failure(IllegalArgumentException("Agent not found: $agentId"))
            
            if (!agent.isActive) {
                return@withContext Result.failure(IllegalStateException("Agent is not active"))
            }
            
            // Generate auth token (in production, use proper JWT)
            val authToken = generateAgentAuthToken(agent)
            
            // Call bridge service
            val bridgeService = getServiceOrThrow()
            val result = bridgeService.authenticateAgent(agentId, authToken)
            
            if (result.success) {
                result.sessionId?.let { sessionId ->
                    agentSessions[agentId] = sessionId
                    AppLogger.info(TAG, "Agent authenticated: $agentId (session: $sessionId)")
                    Result.success(sessionId)
                } ?: Result.failure(IllegalStateException("No session ID returned"))
            } else {
                Result.failure(IllegalStateException(result.message))
            }
        }
    }
    
    /**
     * List available tools for an authenticated agent
     */
    suspend fun listTools(agentId: String): Result<List<McpTool>> {
        return withContext(Dispatchers.IO) {
            val sessionId = agentSessions[agentId]
                ?: return@withContext Result.failure(IllegalStateException("Agent not authenticated: $agentId"))
            
            val request = McpRequest(
                id = generateRequestId(),
                method = "tools/list",
                params = null
            )
            
            val response = sendRequest(sessionId, request)
            
            if (response.error != null) {
                Result.failure(IllegalStateException(response.error!!.message))
            } else {
                val toolsJson = response.result as? com.google.gson.JsonObject
                val toolsArray = toolsJson?.get("tools")?.asJsonArray
                val tools = toolsArray?.map { element ->
                    com.google.gson.Gson().fromJson(element, McpTool::class.java)
                } ?: emptyList()
                Result.success(tools)
            }
        }
    }
    
    /**
     * Call a tool on behalf of an authenticated agent
     */
    suspend fun callTool(
        agentId: String,
        toolName: String,
        arguments: Map<String, Any>
    ): Result<McpToolResult> {
        return withContext(Dispatchers.IO) {
            val sessionId = agentSessions[agentId]
                ?: return@withContext Result.failure(IllegalStateException("Agent not authenticated: $agentId"))
            
            val params = com.google.gson.JsonObject().apply {
                addProperty("name", toolName)
                add("arguments", com.google.gson.Gson().toJsonTree(arguments))
            }
            
            val request = McpRequest(
                id = generateRequestId(),
                method = "tools/call",
                params = params
            )
            
            val response = sendRequest(sessionId, request)
            
            if (response.error != null) {
                Result.failure(IllegalStateException(response.error!!.message))
            } else {
                val result = com.google.gson.Gson().fromJson(
                    com.google.gson.Gson().toJson(response.result),
                    McpToolResult::class.java
                )
                Result.success(result)
            }
        }
    }
    
    /**
     * Get health status of the MCP Bridge
     */
    suspend fun getHealthStatus(): Result<McpBridgeService.McpHealthStatus> {
        return withContext(Dispatchers.IO) {
            val bridgeService = getServiceOrThrow()
            Result.success(bridgeService.getHealthStatus())
        }
    }
    
    private fun getServiceOrThrow(): McpBridgeService {
        synchronized(connectionLock) {
            return service ?: throw IllegalStateException("Not connected to MCP Bridge Service")
        }
    }
    
    private fun sendRequest(sessionId: String, request: McpRequest): McpResponse {
        val bridgeService = getServiceOrThrow()
        return bridgeService.handleRequest(sessionId, request)
    }
    
    private fun generateRequestId(): String {
        return "req-${requestIdCounter.incrementAndGet()}-${System.currentTimeMillis()}"
    }
    
    private fun generateAgentAuthToken(agent: AgentIdentity): String {
        // In production, generate a proper JWT signed with agent's private key
        // For now, use a simple token format
        return "agent-${agent.id}-${System.currentTimeMillis()}"
    }
    
    private data class McpPendingRequest(
        val requestId: String,
        val sessionId: String,
        val method: String,
        val timestamp: Long
    )
}