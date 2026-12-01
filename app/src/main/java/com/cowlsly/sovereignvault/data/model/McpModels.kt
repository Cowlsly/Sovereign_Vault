package com.cowlsly.sovereignvault.data.model

import com.google.gson.JsonObject
import kotlinx.serialization.Serializable

/**
 * MCP (Model Context Protocol) data models for Sovereign Vault bridge.
 * 
 * These models define the request/response structure for agent communication
 * with the MCP bridge service.
 */

@Serializable
data class McpRequest(
    val jsonrpc: String = "2.0",
    val id: Any, // Can be string, number, or null
    val method: String,
    val params: JsonObject? = null
)

@Serializable
data class McpResponse(
    val jsonrpc: String = "2.0",
    val id: Any,
    val result: Any? = null,
    val error: McpError? = null
)

@Serializable
data class McpError(
    val code: Int,
    val message: String,
    val data: Any? = null
)

// Tool definitions
@Serializable
data class McpTool(
    val name: String,
    val description: String,
    val inputSchema: Map<String, Any>
)

@Serializable
data class McpToolResult(
    val content: List<McpContent>,
    val isError: Boolean = false
)

@Serializable
data class McpContent(
    val type: String, // "text", "image", "resource"
    val text: String? = null,
    val data: String? = null, // base64 for images
    val mimeType: String? = null,
    val resource: McpResource? = null
)

@Serializable
data class McpResource(
    val uri: String,
    val mimeType: String,
    val text: String? = null,
    val blob: String? = null // base64
)

// Resource definitions
@Serializable
data class McpResourceListItem(
    val uri: String,
    val name: String,
    val description: String? = null,
    val mimeType: String? = null
)

// Prompt definitions
@Serializable
data class McpPrompt(
    val name: String,
    val description: String,
    val arguments: List<McpPromptArgument>? = null
)

@Serializable
data class McpPromptArgument(
    val name: String,
    val description: String,
    val required: Boolean = false
)

@Serializable
data class McpPromptResult(
    val description: String,
    val messages: List<McpPromptMessage>
)

@Serializable
data class McpPromptMessage(
    val role: String, // "user", "assistant", "system"
    val content: McpContent
)

// Initialize result
@Serializable
data class McpInitializeResult(
    val protocolVersion: String,
    val capabilities: McpCapabilities,
    val serverInfo: McpServerInfo
)

@Serializable
data class McpCapabilities(
    val tools: McpToolsCapability? = null,
    val resources: McpResourcesCapability? = null,
    val prompts: McpPromptsCapability? = null
)

@Serializable
data class McpToolsCapability(
    val listChanged: Boolean = false
)

@Serializable
data class McpResourcesCapability(
    val subscribe: Boolean = false,
    val listChanged: Boolean = false
)

@Serializable
data class McpPromptsCapability(
    val listChanged: Boolean = false
)

@Serializable
data class McpServerInfo(
    val name: String,
    val version: String
)

// Google Cloud specific models
@Serializable
data class GoogleCloudProject(
    val projectId: String,
    val projectNumber: String,
    val name: String,
    val createTime: String,
    val lifecycleState: String, // ACTIVE, DELETE_REQUESTED
    val labels: Map<String, String>? = null,
    val parent: String? = null
)

@Serializable
data class GoogleCloudServiceAccount(
    val name: String, // projects/{project}/serviceAccounts/{email}
    val projectId: String,
    val uniqueId: String,
    val email: String,
    val displayName: String,
    val description: String? = null,
    val oauth2ClientId: String? = null,
    val disabled: Boolean = false,
    val createTime: String,
    val updateTime: String
)

@Serializable
data class GoogleCloudRunService(
    val name: String,
    val location: String,
    val projectId: String,
    val labels: Map<String, String>,
    val annotations: Map<String, String>,
    val template: CloudRunServiceTemplate,
    val traffic: List<CloudRunTrafficTarget>,
    val url: String? = null,
    val conditions: List<CloudRunCondition>,
    val createTime: String,
    val updateTime: String
)

@Serializable
data class CloudRunServiceTemplate(
    val spec: CloudRunServiceSpec,
    val metadata: CloudRunTemplateMetadata? = null
)

@Serializable
data class CloudRunServiceSpec(
    val containerConcurrency: Int? = null,
    val timeoutSeconds: Int? = null,
    val serviceAccountName: String? = null,
    val containers: List<CloudRunContainer>
)

@Serializable
data class CloudRunContainer(
    val image: String,
    val command: List<String>? = null,
    val args: List<String>? = null,
    val env: List<CloudRunEnvVar>? = null,
    val ports: List<CloudRunPort>? = null,
    val resources: CloudRunResources? = null
)

@Serializable
data class CloudRunEnvVar(
    val name: String,
    val value: String? = null,
    val valueFrom: CloudRunEnvVarSource? = null
)

@Serializable
data class CloudRunEnvVarSource(
    val secretKeyRef: CloudRunSecretKeyRef? = null
)

@Serializable
data class CloudRunSecretKeyRef(
    val name: String,
    val key: String
)

@Serializable
data class CloudRunPort(
    val containerPort: Int,
    val name: String? = null
)

@Serializable
data class CloudRunResources(
    val limits: Map<String, String>? = null,
    val requests: Map<String, String>? = null
)

@Serializable
data class CloudRunTemplateMetadata(
    val labels: Map<String, String>? = null,
    val annotations: Map<String, String>? = null
)

@Serializable
data class CloudRunTrafficTarget(
    val revisionName: String? = null,
    val percent: Int,
    val tag: String? = null
)

@Serializable
data class CloudRunCondition(
    val type: String,
    val status: String, // True, False, Unknown
    val reason: String? = null,
    val message: String? = null,
    val lastTransitionTime: String? = null
)

@Serializable
data class GoogleCloudSecret(
    val name: String, // projects/{project}/secrets/{secret_id}
    val replication: SecretReplication? = null,
    val createTime: String,
    val labels: Map<String, String>? = null,
    val topics: List<String>? = null,
    val expireTime: String? = null,
    val ttl: String? = null
)

@Serializable
data class SecretReplication(
    val automatic: Boolean? = null,
    val userManaged: UserManagedReplication? = null
)

@Serializable
data class UserManagedReplication(
    val replicas: List<Replica>
)

@Serializable
data class Replica(
    val location: String
)

@Serializable
data class GoogleCloudSecretVersion(
    val name: String, // projects/{project}/secrets/{secret_id}/versions/{version_id}
    val state: String, // ENABLED, DISABLED, DESTROYED
    val createTime: String,
    val destroyTime: String? = null
)

// Credential Broker models
@Serializable
data class CredentialBrokerRequest(
    val alias: String,
    val agentId: String,
    val correlationId: String,
    val purpose: String? = null, // What the credential will be used for
    val ttlSeconds: Int? = null // How long the resolved credential should be valid
)

@Serializable
data class CredentialBrokerResponse(
    val success: Boolean,
    val resolvedCredential: ResolvedCredential? = null,
    val error: String? = null
)

@Serializable
data class ResolvedCredential(
    // The actual credential value is NEVER exposed here
    // Instead, we provide a token or reference the agent can use
    val accessToken: String? = null, // Short-lived OAuth token for GCP
    val serviceAccountEmail: String? = null, // For impersonation
    val expiresAt: String? = null, // ISO timestamp
    val scopes: List<String>? = null, // OAuth scopes granted
    val restrictions: CredentialRestrictions? = null
)

@Serializable
data class CredentialRestrictions(
    val allowedOperations: List<String>? = null, // e.g., ["secretmanager.versions.access"]
    val allowedResources: List<String>? = null, // e.g., ["projects/my-project/secrets/*"]
    val maxCalls: Int? = null,
    val ipWhitelist: List<String>? = null
)

// Auth models
@Serializable
data class AgentAuthRequest(
    val agentId: String,
    val authToken: String, // JWT or similar
    val requestedScopes: List<String>? = null
)

@Serializable
data class AgentAuthResponse(
    val success: Boolean,
    val sessionId: String? = null,
    val expiresAt: String? = null,
    val grantedScopes: List<String>? = null,
    val error: String? = null
)

// Health check models
@Serializable
data class McpHealthCheck(
    val status: String, // "healthy", "degraded", "unhealthy"
    val version: String,
    val uptime: Long,
    val connectedAgents: Int,
    val providers: Map<String, ProviderHealth>
)

@Serializable
data class ProviderHealth(
    val status: String, // "healthy", "degraded", "unhealthy"
    val lastCheck: String,
    val latencyMs: Long? = null,
    val error: String? = null
)

// Capability/Feature flags
@Serializable
data class McpCapabilities(
    val protocolVersion: String = "2024-11-05",
    val supportedFeatures: List<String> = listOf(
        "tools.list",
        "tools.call",
        "resources.list",
        "resources.read",
        "prompts.list",
        "prompts.get"
    ),
    val authentication: AuthenticationInfo
)

@Serializable
data class AuthenticationInfo(
    val methods: List<String> = listOf("jwt", "oauth2", "mTLS"),
    val required: Boolean = true
)