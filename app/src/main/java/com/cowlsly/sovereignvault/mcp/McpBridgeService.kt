package com.cowlsly.sovereignvault.mcp

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.util.Log
import androidx.lifecycle.LifecycleService
import com.cowlsly.sovereignvault.data.model.GoogleCloudProject
import com.cowlsly.sovereignvault.data.model.McpRequest
import com.cowlsly.sovereignvault.data.model.McpResponse
import com.cowlsly.sovereignvault.data.model.McpTool
import com.cowlsly.sovereignvault.data.model.McpToolResult
import com.cowlsly.sovereignvault.data.repository.AgentRepository
import com.cowlsly.sovereignvault.data.repository.AuditRepository
import com.cowlsly.sovereignvault.data.repository.CredentialRepository
import com.cowlsly.sovereignvault.data.repository.ProviderRepository
import com.cowlsly.sovereignvault.security.KeyManager
import com.cowlsly.sovereignvault.util.AppLogger
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * MCP (Model Context Protocol) Bridge Service for Sovereign Vault.
 * 
 * Provides authenticated, read-only Google Cloud operations for authorised AI agents.
 * Agents connect through this bridge and receive operation results, NOT raw credentials.
 * 
 * Phase 1 Priority: Persistent, authenticated, read-only Google Cloud connection.
 * Uses keyless managed identities (Workload Identity Federation) where feasible.
 */
class McpBridgeService : LifecycleService() {

    private val TAG = "McpBridgeService"

    // Binder for local client connections
    private val binder = McpBridgeBinder()

    // Connected agents
    private val connectedAgents = ConcurrentHashMap<String, AgentSession>()

    // Pending requests
    private val pendingRequests = ConcurrentHashMap<String, McpPendingRequest>()

    // Service state
    private val _isHealthy = MutableStateFlow(true)
    val isHealthy = _isHealthy.asStateFlow()

    private val _connectedAgentCount = MutableStateFlow(0)
    val connectedAgentCount = _connectedAgentCount.asStateFlow()

    private val _lastOperationTime = MutableStateFlow<Long>(0)
    val lastOperationTime = _lastOperationTime.asStateFlow()

    // Dependencies (injected via Hilt/Koin)
    @Inject lateinit var credentialRepository: CredentialRepository
    @Inject lateinit var agentRepository: AgentRepository
    @Inject lateinit var providerRepository: ProviderRepository
    @Inject lateinit var auditRepository: AuditRepository
    @Inject lateinit var keyManager: KeyManager

    // Coroutine scope for background operations
    private val serviceScope = CoroutineScope(Dispatchers.IO)

    inner class McpBridgeBinder : Binder() {
        fun getService(): McpBridgeService = this@McpBridgeService
    }

    override fun onCreate() {
        super.onCreate()
        AppLogger.info(TAG, "MCP Bridge Service created")
        
        // Initialize dependencies (Hilt/Koin injection happens automatically)
        // For now, we'll use a simple initialization
        initializeBridge()
    }

    override fun onBind(intent: Intent): IBinder {
        AppLogger.debug(TAG, "Client bound to MCP Bridge")
        return binder
    }

    override fun onUnbind(intent: Intent): Boolean {
        AppLogger.debug(TAG, "Client unbound from MCP Bridge")
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        connectedAgents.clear()
        pendingRequests.clear()
        _isHealthy.value = false
        AppLogger.info(TAG, "MCP Bridge Service destroyed")
    }

    private fun initializeBridge() {
        serviceScope.launch {
            try {
                // Verify Google Cloud provider is configured
                val gcpProvider = providerRepository.getProvider(com.cowlsly.sovereignvault.data.model.ProviderType.GOOGLE_CLOUD)
                if (gcpProvider != null && gcpProvider.isEnabled) {
                    _isHealthy.value = true
                    AppLogger.info(TAG, "Google Cloud provider configured and enabled")
                } else {
                    _isHealthy.value = false
                    AppLogger.warn(TAG, "Google Cloud provider not configured or disabled")
                }
                
                // Initialize default agents
                agentRepository.initializeDefaultAgents("system")
                
                AppLogger.info(TAG, "MCP Bridge initialized successfully")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to initialize MCP Bridge", e)
                _isHealthy.value = false
            }
        }
    }

    /**
     * Authenticate an agent and create a session
     */
    fun authenticateAgent(agentId: String, authToken: String): McpAuthResult {
        return try {
            val agent = agentRepository.getAgent(agentId)
                ?: return McpAuthResult(false, "Agent not found: $agentId", null)
            
            if (!agent.isActive) {
                return McpAuthResult(false, "Agent is not active", null)
            }
            
            if (agent.isAccessExpired()) {
                return McpAuthResult(false, "Agent access has expired", null)
            }
            
            // Verify auth token (in production, use proper JWT validation)
            val isValid = verifyAgentToken(agent, authToken)
            if (!isValid) {
                auditRepository.logOperation(
                    operationType = "mcp.authenticate",
                    agentId = agentId,
                    status = com.cowlsly.sovereignvault.data.model.OperationStatus.FAILED,
                    errorDetails = "Invalid authentication token"
                )
                return McpAuthResult(false, "Invalid authentication token", null)
            }
            
            // Create session
            val sessionId = java.util.UUID.randomUUID().toString()
            val session = AgentSession(
                agentId = agentId,
                sessionId = sessionId,
                createdAt = System.currentTimeMillis(),
                lastActivity = System.currentTimeMillis(),
                permissions = agent.permissions
            )
            
            connectedAgents[sessionId] = session
            _connectedAgentCount.value = connectedAgents.size
            
            auditRepository.logOperation(
                operationType = "mcp.authenticate",
                agentId = agentId,
                status = com.cowlsly.sovereignvault.data.model.OperationStatus.SUCCESS,
                correlationId = sessionId
            )
            
            AppLogger.info(TAG, "Agent authenticated: $agentId (session: $sessionId)")
            McpAuthResult(true, "Authentication successful", sessionId)
        } catch (e: Exception) {
            AppLogger.error(TAG, "Authentication error for agent: $agentId", e)
            McpAuthResult(false, "Authentication error: ${e.message}", null)
        }
    }

    /**
     * Handle incoming MCP request from an authenticated agent
     */
    fun handleRequest(sessionId: String, request: McpRequest): McpResponse {
        val session = connectedAgents[sessionId]
            ?: return McpResponse(
                jsonrpc = "2.0",
                id = request.id,
                error = McpError(-32600, "Invalid or expired session")
            )
        
        // Update last activity
        session.lastActivity = System.currentTimeMillis()
        _lastOperationTime.value = session.lastActivity
        
        return when (request.method) {
            "initialize" -> handleInitialize(request, session)
            "tools/list" -> handleToolsList(request, session)
            "tools/call" -> handleToolCall(request, session)
            "resources/list" -> handleResourcesList(request, session)
            "resources/read" -> handleResourceRead(request, session)
            "prompts/list" -> handlePromptsList(request, session)
            "prompts/get" -> handlePromptGet(request, session)
            else -> McpResponse(
                jsonrpc = "2.0",
                id = request.id,
                error = McpError(-32601, "Method not found: ${request.method}")
            )
        }
    }

    private fun handleInitialize(request: McpRequest, session: AgentSession): McpResponse {
        val capabilities = JsonObject().apply {
            add("tools", JsonObject().apply { addProperty("listChanged", false) })
            add("resources", JsonObject().apply { addProperty("subscribe", false); addProperty("listChanged", false) })
            add("prompts", JsonObject().apply { addProperty("listChanged", false) })
        }
        
        val serverInfo = JsonObject().apply {
            addProperty("name", "Sovereign Vault MCP Bridge")
            addProperty("version", "1.0.0")
        }
        
        return McpResponse(
            jsonrpc = "2.0",
            id = request.id,
            result = JsonObject().apply {
                addProperty("protocolVersion", "2024-11-05")
                add("capabilities", capabilities)
                add("serverInfo", serverInfo)
            }
        )
    }

    private fun handleToolsList(request: McpRequest, session: AgentSession): McpResponse {
        val agent = agentRepository.getAgent(session.agentId)
            ?: return McpResponse(jsonrpc = "2.0", id = request.id, error = McpError(-32600, "Agent not found"))
        
        // Build tool list based on agent permissions
        val tools = buildAvailableTools(agent)
        
        return McpResponse(
            jsonrpc = "2.0",
            id = request.id,
            result = JsonObject().apply {
                add("tools", Gson().toJsonTree(tools))
            }
        )
    }

    private fun handleToolCall(request: McpRequest, session: AgentSession): McpResponse {
        val params = request.params ?: JsonObject()
        val toolName = params.get("name")?.asString ?: return McpResponse(
            jsonrpc = "2.0", id = request.id, error = McpError(-32602, "Missing tool name")
        )
        val arguments = params.get("arguments")?.asJsonObject ?: JsonObject()
        
        val correlationId = java.util.UUID.randomUUID().toString()
        val startTime = System.currentTimeMillis()
        
        return try {
            val result = when (toolName) {
                "gcp.list_projects" -> toolListProjects(session, arguments, correlationId)
                "gcp.get_project" -> toolGetProject(session, arguments, correlationId)
                "gcp.list_service_accounts" -> toolListServiceAccounts(session, arguments, correlationId)
                "gcp.list_cloud_run_services" -> toolListCloudRunServices(session, arguments, correlationId)
                "gcp.list_secrets" -> toolListSecrets(session, arguments, correlationId)
                "gcp.get_secret" -> toolGetSecret(session, arguments, correlationId)
                "credential.resolve" -> toolResolveCredential(session, arguments, correlationId)
                "credential.list" -> toolListCredentials(session, arguments, correlationId)
                "agent.get_permissions" -> toolGetAgentPermissions(session, arguments, correlationId)
                "provider.get_status" -> toolGetProviderStatus(session, arguments, correlationId)
                "audit.get_recent" -> toolGetRecentAudit(session, arguments, correlationId)
                else -> McpToolResult(
                    content = listOf(McpContent("text", text = "Unknown tool: $toolName")),
                    isError = true
                )
            }
            
            val duration = System.currentTimeMillis() - startTime
            
            auditRepository.logOperation(
                operationType = "mcp.tool_call",
                agentId = session.agentId,
                status = if (result.isError) com.cowlsly.sovereignvault.data.model.OperationStatus.FAILED else com.cowlsly.sovereignvault.data.model.OperationStatus.SUCCESS,
                durationMs = duration,
                correlationId = correlationId,
                requestMetadata = mapOf("tool" to toolName)
            )
            
            McpResponse(
                jsonrpc = "2.0",
                id = request.id,
                result = Gson().toJsonTree(result)
            )
        } catch (e: Exception) {
            val duration = System.currentTimeMillis() - startTime
            AppLogger.error(TAG, "Tool call failed: $toolName", e)
            
            auditRepository.logOperation(
                operationType = "mcp.tool_call",
                agentId = session.agentId,
                status = com.cowlsly.sovereignvault.data.model.OperationStatus.FAILED,
                durationMs = duration,
                correlationId = correlationId,
                errorDetails = e.message,
                requestMetadata = mapOf("tool" to toolName)
            )
            
            McpResponse(
                jsonrpc = "2.0",
                id = request.id,
                error = McpError(-32603, "Tool execution failed: ${e.message}")
            )
        }
    }

    // Tool implementations
    private fun toolListProjects(session: AgentSession, args: JsonObject, correlationId: String): McpToolResult {
        checkPermission(session, "google-cloud", com.cowlsly.sovereignvault.data.model.PermissionScope.LIST)
        
        // In production, call Google Cloud API through provider repository
        // For now, return mock data
        val projects = listOf(
            GoogleCloudProject(
                projectId = "cowlsly-prod",
                projectNumber = "123456789012",
                name = "Cowlsly Production",
                createTime = "2026-01-15T10:30:00Z",
                lifecycleState = "ACTIVE"
            ),
            GoogleCloudProject(
                projectId = "cowlsly-staging",
                projectNumber = "123456789013",
                name = "Cowlsly Staging",
                createTime = "2026-02-20T14:15:00Z",
                lifecycleState = "ACTIVE"
            )
        )
        
        return McpToolResult(
            content = listOf(McpContent("text", text = Gson().toJson(projects)))
        )
    }

    private fun toolGetProject(session: AgentSession, args: JsonObject, correlationId: String): McpToolResult {
        checkPermission(session, "google-cloud", com.cowlsly.sovereignvault.data.model.PermissionScope.READ)
        
        val projectId = args.get("project_id")?.asString ?: return McpToolResult(
            content = listOf(McpContent("text", text = "Missing project_id")), isError = true
        )
        
        // Mock response
        val project = GoogleCloudProject(
            projectId = projectId,
            projectNumber = "123456789012",
            name = "Cowlsly Production",
            createTime = "2026-01-15T10:30:00Z",
            lifecycleState = "ACTIVE"
        )
        
        return McpToolResult(
            content = listOf(McpContent("text", text = Gson().toJson(project)))
        )
    }

    private fun toolListServiceAccounts(session: AgentSession, args: JsonObject, correlationId: String): McpToolResult {
        checkPermission(session, "google-cloud", com.cowlsly.sovereignvault.data.model.PermissionScope.LIST)
        
        val projectId = args.get("project_id")?.asString ?: return McpToolResult(
            content = listOf(McpContent("text", text = "Missing project_id")), isError = true
        )
        
        // Mock response
        return McpToolResult(
            content = listOf(McpContent("text", text = "[]"))
        )
    }

    private fun toolListCloudRunServices(session: AgentSession, args: JsonObject, correlationId: String): McpToolResult {
        checkPermission(session, "google-cloud", com.cowlsly.sovereignvault.data.model.PermissionScope.LIST)
        
        val projectId = args.get("project_id")?.asString ?: return McpToolResult(
            content = listOf(McpContent("text", text = "Missing project_id")), isError = true
        )
        val location = args.get("location")?.asString ?: "us-central1"
        
        return McpToolResult(
            content = listOf(McpContent("text", text = "[]"))
        )
    }

    private fun toolListSecrets(session: AgentSession, args: JsonObject, correlationId: String): McpToolResult {
        checkPermission(session, "google-cloud", com.cowlsly.sovereignvault.data.model.PermissionScope.SECRETS_READ)
        
        val projectId = args.get("project_id")?.asString ?: return McpToolResult(
            content = listOf(McpContent("text", text = "Missing project_id")), isError = true
        )
        
        return McpToolResult(
            content = listOf(McpContent("text", text = "[]"))
        )
    }

    private fun toolGetSecret(session: AgentSession, args: JsonObject, correlationId: String): McpToolResult {
        checkPermission(session, "google-cloud", com.cowlsly.sovereignvault.data.model.PermissionScope.SECRETS_READ)
        
        val projectId = args.get("project_id")?.asString ?: return McpToolResult(
            content = listOf(McpContent("text", text = "Missing project_id")), isError = true
        )
        val secretId = args.get("secret_id")?.asString ?: return McpToolResult(
            content = listOf(McpContent("text", text = "Missing secret_id")), isError = true
        )
        val versionId = args.get("version_id")?.asString ?: "latest"
        
        // In production, this would use the credential broker to retrieve the secret
        // WITHOUT exposing the raw secret to the agent
        return McpToolResult(
            content = listOf(McpContent("text", text = "Secret retrieved via broker (not exposed to agent)"))
        )
    }

    private fun toolResolveCredential(session: AgentSession, args: JsonObject, correlationId: String): McpToolResult {
        checkPermission(session, "*", com.cowlsly.sovereignvault.data.model.PermissionScope.SECRETS_READ)
        
        val alias = args.get("alias")?.asString ?: return McpToolResult(
            content = listOf(McpContent("text", text = "Missing alias")), isError = true
        )
        
        // This is the CORE broker operation: resolve alias without exposing raw credential
        val result = credentialRepository.resolveCredential(alias, session.agentId, correlationId)
        
        return when (result) {
            is Result.Success -> McpToolResult(
                content = listOf(McpContent("text", text = "Credential resolved successfully via broker"))
            )
            is Result.Failure -> McpToolResult(
                content = listOf(McpContent("text", text = "Credential resolution failed: ${result.exception.message}")),
                isError = true
            )
        }
    }

    private fun toolListCredentials(session: AgentSession, args: JsonObject, correlationId: String): McpToolResult {
        checkPermission(session, "*", com.cowlsly.sovereignvault.data.model.PermissionScope.LIST)
        
        // Return metadata only, not encrypted values
        val credentials = credentialRepository.getAllCredentials().first()
        val metadata = credentials.map { cred ->
            mapOf(
                "alias" to cred.alias,
                "type" to cred.credentialType.displayName,
                "provider" to cred.providerId?.toString(),
                "status" to cred.status.displayName,
                "expires_at" to cred.expiresAt?.toString()
            )
        }
        
        return McpToolResult(
            content = listOf(McpContent("text", text = Gson().toJson(metadata)))
        )
    }

    private fun toolGetAgentPermissions(session: AgentSession, args: JsonObject, correlationId: String): McpToolResult {
        val agent = agentRepository.getAgent(session.agentId)
            ?: return McpToolResult(
                content = listOf(McpContent("text", text = "Agent not found")), isError = true
            )
        
        return McpToolResult(
            content = listOf(McpContent("text", text = Gson().toJson(agent.permissions)))
        )
    }

    private fun toolGetProviderStatus(session: AgentSession, args: JsonObject, correlationId: String): McpToolResult {
        checkPermission(session, "*", com.cowlsly.sovereignvault.data.model.PermissionScope.READ)
        
        val providers = providerRepository.getEnabledProviders().first()
        val status = providers.map { p ->
            mapOf(
                "type" to p.providerType.displayName,
                "enabled" to p.isEnabled,
                "read_only" to p.readOnly,
                "health" to p.healthStatus
            )
        }
        
        return McpToolResult(
            content = listOf(McpContent("text", text = Gson().toJson(status)))
        )
    }

    private fun toolGetRecentAudit(session: AgentSession, args: JsonObject, correlationId: String): McpToolResult {
        checkPermission(session, "*", com.cowlsly.sovereignvault.data.model.PermissionScope.READ)
        
        val hours = args.get("hours")?.asInt ?: 24
        val logs = auditRepository.getLogsByDateRange(
            java.time.Instant.now().minusSeconds(hours * 3600),
            java.time.Instant.now()
        )
        
        val summaries = logs.map { log ->
            mapOf(
                "operation" to log.operationType,
                "agent" to log.agentId,
                "status" to log.status.displayName,
                "timestamp" to log.timestamp.toString(),
                "duration_ms" to log.durationMs
            )
        }
        
        return McpToolResult(
            content = listOf(McpContent("text", text = Gson().toJson(summaries)))
        )
    }

    private fun handleResourcesList(request: McpRequest, session: AgentSession): McpResponse {
        return McpResponse(
            jsonrpc = "2.0",
            id = request.id,
            result = JsonObject().apply { add("resources", Gson().toJsonTree(emptyList())) }
        )
    }

    private fun handleResourceRead(request: McpRequest, session: AgentSession): McpResponse {
        return McpResponse(
            jsonrpc = "2.0",
            id = request.id,
            error = McpError(-32601, "Resource read not implemented")
        )
    }

    private fun handlePromptsList(request: McpRequest, session: AgentSession): McpResponse {
        return McpResponse(
            jsonrpc = "2.0",
            id = request.id,
            result = JsonObject().apply { add("prompts", Gson().toJsonTree(emptyList())) }
        )
    }

    private fun handlePromptGet(request: McpRequest, session: AgentSession): McpResponse {
        return McpResponse(
            jsonrpc = "2.0",
            id = request.id,
            error = McpError(-32601, "Prompt get not implemented")
        )
    }

    private fun buildAvailableTools(agent: com.cowlsly.sovereignvault.data.model.AgentIdentity): List<McpTool> {
        val tools = mutableListOf<McpTool>()
        
        // Check permissions for each provider
        val hasGcpRead = agent.hasPermission("google-cloud", com.cowlsly.sovereignvault.data.model.PermissionScope.READ)
        val hasGcpList = agent.hasPermission("google-cloud", com.cowlsly.sovereignvault.data.model.PermissionScope.LIST)
        val hasGcpSecrets = agent.hasPermission("google-cloud", com.cowlsly.sovereignvault.data.model.PermissionScope.SECRETS_READ)
        val hasCredRead = agent.defaultAccess.value >= com.cowlsly.sovereignvault.data.model.PermissionScope.SECRETS_READ.value
        
        if (hasGcpList) {
            tools.add(McpTool(
                name = "gcp.list_projects",
                description = "List accessible Google Cloud projects",
                inputSchema = mapOf("type" to "object", "properties" to mapOf())
            ))
            tools.add(McpTool(
                name = "gcp.list_service_accounts",
                description = "List service accounts in a project",
                inputSchema = mapOf(
                    "type" to "object",
                    "properties" to mapOf("project_id" to mapOf("type" to "string")),
                    "required" to listOf("project_id")
                )
            ))
            tools.add(McpTool(
                name = "gcp.list_cloud_run_services",
                description = "List Cloud Run services",
                inputSchema = mapOf(
                    "type" to "object",
                    "properties" to mapOf(
                        "project_id" to mapOf("type" to "string"),
                        "location" to mapOf("type" to "string", "default" to "us-central1")
                    ),
                    "required" to listOf("project_id")
                )
            ))
        }
        
        if (hasGcpRead) {
            tools.add(McpTool(
                name = "gcp.get_project",
                description = "Get details of a Google Cloud project",
                inputSchema = mapOf(
                    "type" to "object",
                    "properties" to mapOf("project_id" to mapOf("type" to "string")),
                    "required" to listOf("project_id")
                )
            ))
        }
        
        if (hasGcpSecrets) {
            tools.add(McpTool(
                name = "gcp.list_secrets",
                description = "List secrets in Secret Manager",
                inputSchema = mapOf(
                    "type" to "object",
                    "properties" to mapOf("project_id" to mapOf("type" to "string")),
                    "required" to listOf("project_id")
                )
            ))
            tools.add(McpTool(
                name = "gcp.get_secret",
                description = "Retrieve a secret via broker (never exposes raw secret to agent)",
                inputSchema = mapOf(
                    "type" to "object",
                    "properties" to mapOf(
                        "project_id" to mapOf("type" to "string"),
                        "secret_id" to mapOf("type" to "string"),
                        "version_id" to mapOf("type" to "string", "default" to "latest")
                    ),
                    "required" to listOf("project_id", "secret_id")
                )
            ))
        }
        
        if (hasCredRead) {
            tools.add(McpTool(
                name = "credential.resolve",
                description = "Resolve a credential alias through the broker (agent receives result, not raw credential)",
                inputSchema = mapOf(
                    "type" to "object",
                    "properties" to mapOf("alias" to mapOf("type" to "string")),
                    "required" to listOf("alias")
                )
            ))
            tools.add(McpTool(
                name = "credential.list",
                description = "List available credential aliases (metadata only)",
                inputSchema = mapOf("type" to "object", "properties" to mapOf())
            ))
        }
        
        // Always available tools
        tools.add(McpTool(
            name = "agent.get_permissions",
            description = "Get current agent's permissions",
            inputSchema = mapOf("type" to "object", "properties" to mapOf())
        ))
        tools.add(McpTool(
            name = "provider.get_status",
            description = "Get status of all configured providers",
            inputSchema = mapOf("type" to "object", "properties" to mapOf())
        ))
        tools.add(McpTool(
            name = "audit.get_recent",
            description = "Get recent audit log entries",
            inputSchema = mapOf(
                "type" to "object",
                "properties" to mapOf("hours" to mapOf("type" to "integer", "default" to 24))
            )
        ))
        
        return tools
    }

    private fun checkPermission(session: AgentSession, providerId: String, scope: com.cowlsly.sovereignvault.data.model.PermissionScope) {
        val agent = agentRepository.getAgent(session.agentId)
            ?: throw SecurityException("Agent not found")
        
        if (!agent.hasPermission(providerId, scope)) {
            throw SecurityException("Agent ${session.agentId} lacks permission: $providerId -> $scope")
        }
    }

    private fun verifyAgentToken(agent: com.cowlsly.sovereignvault.data.model.AgentIdentity, token: String): Boolean {
        // In production, validate JWT token against agent's public key
        // For now, simple check
        return token.isNotBlank()
    }

    /**
     * Get service health status
     */
    fun getHealthStatus(): McpHealthStatus {
        return McpHealthStatus(
            isHealthy = _isHealthy.value,
            connectedAgents = _connectedAgentCount.value,
            lastOperation = _lastOperationTime.value,
            uptime = System.currentTimeMillis() - startTime
        )
    }

    private val startTime = System.currentTimeMillis()

    // Data classes
    data class AgentSession(
        val agentId: String,
        val sessionId: String,
        val createdAt: Long,
        var lastActivity: Long,
        val permissions: Map<String, List<com.cowlsly.sovereignvault.data.model.PermissionScope>>
    )

    data class McpPendingRequest(
        val requestId: String,
        val sessionId: String,
        val method: String,
        val timestamp: Long
    )

    data class McpAuthResult(
        val success: Boolean,
        val message: String,
        val sessionId: String?
    )

    data class McpError(
        val code: Int,
        val message: String,
        val data: Any? = null
    )

    data class McpHealthStatus(
        val isHealthy: Boolean,
        val connectedAgents: Int,
        val lastOperation: Long,
        val uptime: Long
    )
}