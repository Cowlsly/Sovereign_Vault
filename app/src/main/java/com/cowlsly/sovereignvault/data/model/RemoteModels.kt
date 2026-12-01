package com.cowlsly.sovereignvault.data.model

import kotlinx.serialization.Serializable

/**
 * Remote API model classes for provider responses
 */

// Google Cloud Models
@Serializable
data class GoogleCloudProject(
    val projectId: String,
    val projectNumber: String,
    val name: String,
    val createTime: String,
    val lifecycleState: String,
    val labels: Map<String, String> = emptyMap(),
    val parent: GoogleCloudResourceId? = null
)

@Serializable
data class GoogleCloudResourceId(
    val type: String,
    val id: String
)

@Serializable
data class GoogleCloudServiceAccount(
    val name: String,
    val projectId: String,
    val uniqueId: String,
    val email: String,
    val displayName: String,
    val description: String? = null,
    val oauth2ClientId: String? = null,
    val disabled: Boolean,
    val createTime: String,
    val etag: String
)

@Serializable
data class GoogleCloudIamPolicy(
    val version: Int,
    val bindings: List<GoogleCloudIamBinding> = emptyList(),
    val etag: String
)

@Serializable
data class GoogleCloudIamBinding(
    val role: String,
    val members: List<String> = emptyList(),
    val condition: GoogleCloudIamCondition? = null
)

@Serializable
data class GoogleCloudIamCondition(
    val expression: String,
    val title: String? = null,
    val description: String? = null,
    val location: String? = null
)

// AWS Models
@Serializable
data class AwsIdentity(
    val userId: String,
    val account: String,
    val arn: String
)

@Serializable
data class AwsResource(
    val id: String,
    val type: String,
    val name: String,
    val region: String,
    val tags: Map<String, String> = emptyMap(),
    val state: String? = null
)

// GitHub Models
@Serializable
data class GitHubRepository(
    val id: Long,
    val name: String,
    val fullName: String,
    val owner: GitHubUser,
    val isPrivate: Boolean,
    val description: String? = null,
    val isFork: Boolean,
    val htmlUrl: String,
    val cloneUrl: String,
    val sshUrl: String,
    val defaultBranch: String,
    val stargazersCount: Int,
    val forksCount: Int,
    val openIssuesCount: Int,
    val language: String? = null,
    val topics: List<String> = emptyList(),
    val createdAt: String,
    val updatedAt: String,
    val pushedAt: String? = null
)

@Serializable
data class GitHubUser(
    val login: String,
    val id: Long,
    val avatarUrl: String,
    val name: String? = null,
    val company: String? = null,
    val blog: String? = null,
    val location: String? = null,
    val email: String? = null,
    val bio: String? = null,
    val publicRepos: Int,
    val followers: Int,
    val following: Int,
    val createdAt: String,
    val updatedAt: String,
    val type: String,
    val siteAdmin: Boolean
)

@Serializable
data class GitHubWorkflow(
    val id: Long,
    val name: String,
    val path: String,
    val state: String,
    val createdAt: String,
    val updatedAt: String,
    val url: String,
    val htmlUrl: String,
    val badgeUrl: String
)

@Serializable
data class GitHubWorkflowRun(
    val id: Long,
    val name: String,
    val headBranch: String,
    val headSha: String,
    val runNumber: Int,
    val event: String,
    val status: String,
    val conclusion: String? = null,
    val workflowId: Long,
    val runAttempt: Int,
    val createdAt: String,
    val updatedAt: String,
    val runStartedAt: String? = null,
    val htmlUrl: String
)

// Cloudflare Models
@Serializable
data class CloudflareZone(
    val id: String,
    val name: String,
    val status: String,
    val paused: Boolean,
    val type: String,
    val nameServers: List<String> = emptyList(),
    val createdOn: String,
    val modifiedOn: String
)

@Serializable
data class CloudflareDnsRecord(
    val id: String,
    val zoneId: String,
    val zoneName: String,
    val name: String,
    val type: String,
    val content: String,
    val proxiable: Boolean,
    val proxied: Boolean,
    val ttl: Int,
    val createdOn: String,
    val modifiedOn: String
)

@Serializable
data class CloudflareWorker(
    val id: String? = null,
    val name: String,
    val script: String? = null,
    val bindings: List<CloudflareWorkerBinding> = emptyList(),
    val routes: List<CloudflareWorkerRoute> = emptyList()
)

@Serializable
data class CloudflareWorkerBinding(
    val name: String,
    val type: String,
    val namespaceId: String? = null,
    val bucketName: String? = null
)

@Serializable
data class CloudflareWorkerRoute(
    val pattern: String,
    val zoneId: String? = null
)

// IONOS Models (placeholder)
@Serializable
data class IonosResource(
    val id: String,
    val type: String,
    val properties: Map<String, Any> = emptyMap()
)

// Supabase Models (placeholder)
@Serializable
data class SupabaseProject(
    val id: String,
    val name: String,
    val region: String,
    val status: String,
    val databaseUrl: String? = null,
    val apiUrl: String? = null
)

// Provider Capabilities
@Serializable
data class ProviderCapabilities(
    val providerType: ProviderType,
    val readOperations: List<String> = emptyList(),
    val writeOperations: List<String> = emptyList(),
    val supportedAuthMethods: List<AuthMethod> = emptyList(),
    val rateLimits: Map<String, Int> = emptyMap(),
    val regions: List<String> = emptyList()
)

// MCP Protocol Models
@Serializable
data class McpRequest(
    val jsonrpc: String = "2.0",
    val id: String,
    val method: String,
    val params: Map<String, Any> = emptyMap()
)

@Serializable
data class McpResponse(
    val jsonrpc: String = "2.0",
    val id: String,
    val result: Any? = null,
    val error: McpError? = null
)

@Serializable
data class McpError(
    val code: Int,
    val message: String,
    val data: Any? = null
)

@Serializable
data class McpTool(
    val name: String,
    val description: String,
    val inputSchema: Map<String, Any>
)

@Serializable
data class McpToolResult(
    val content: List<McpContent> = emptyList(),
    val isError: Boolean = false
)

@Serializable
data class McpContent(
    val type: String, // "text", "image", "resource"
    val text: String? = null,
    val data: String? = null,
    val mimeType: String? = null
)

@Serializable
data class McpInitializeRequest(
    val protocolVersion: String,
    val capabilities: McpCapabilities,
    val clientInfo: McpClientInfo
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
data class McpClientInfo(
    val name: String,
    val version: String
)

@Serializable
data class McpInitializeResponse(
    val protocolVersion: String,
    val capabilities: McpCapabilities,
    val serverInfo: McpServerInfo
)

@Serializable
data class McpServerInfo(
    val name: String,
    val version: String
)