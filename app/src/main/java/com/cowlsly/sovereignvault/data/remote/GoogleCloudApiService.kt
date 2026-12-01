package com.cowlsly.sovereignvault.data.remote

import com.cowlsly.sovereignvault.data.model.GoogleCloudProject
import com.cowlsly.sovereignvault.data.model.GoogleCloudSecret
import com.cowlsly.sovereignvault.data.model.GoogleCloudSecretVersion
import com.cowlsly.sovereignvault.data.model.GoogleCloudServiceAccount
import com.cowlsly.sovereignvault.data.model.GoogleCloudRunService
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Google Cloud API Service Interface
 * 
 * Provides read-only access to Google Cloud resources.
 * All calls are authenticated via OAuth2 tokens managed by the CredentialBroker.
 * 
 * Phase 1 Priority: Persistent, authenticated Google Cloud connection.
 * Uses Workload Identity Federation (keyless) where feasible.
 */
interface GoogleCloudApiService {

    // Project Management
    @GET("v1/projects")
    suspend fun listProjects(
        @Header("Authorization") authHeader: String,
        @Query("pageSize") pageSize: Int = 100,
        @Query("pageToken") pageToken: String? = null
    ): Response<GoogleCloudProjectsResponse>

    @GET("v1/projects/{projectId}")
    suspend fun getProject(
        @Header("Authorization") authHeader: String,
        @Path("projectId") projectId: String
    ): Response<GoogleCloudProject>

    // Service Accounts (IAM)
    @GET("v1/projects/{projectId}/serviceAccounts")
    suspend fun listServiceAccounts(
        @Header("Authorization") authHeader: String,
        @Path("projectId") projectId: String,
        @Query("pageSize") pageSize: Int = 100,
        @Query("pageToken") pageToken: String? = null
    ): Response<GoogleCloudServiceAccountsResponse>

    // Secret Manager
    @GET("v1/projects/{projectId}/secrets")
    suspend fun listSecrets(
        @Header("Authorization") authHeader: String,
        @Path("projectId") projectId: String,
        @Query("pageSize") pageSize: Int = 100,
        @Query("pageToken") pageToken: String? = null,
        @Query("filter") filter: String? = null
    ): Response<GoogleCloudSecretsResponse>

    @GET("v1/{secretName}/versions/{versionId}:access")
    suspend fun accessSecretVersion(
        @Header("Authorization") authHeader: String,
        @Path("secretName") secretName: String, // projects/{projectId}/secrets/{secretId}
        @Path("versionId") versionId: String = "latest"
    ): Response<GoogleCloudSecretAccessResponse>

    // Cloud Run
    @GET("v1/projects/{projectId}/locations/{location}/services")
    suspend fun listCloudRunServices(
        @Header("Authorization") authHeader: String,
        @Path("projectId") projectId: String,
        @Path("location") location: String,
        @Query("pageSize") pageSize: Int = 100,
        @Query("pageToken") pageToken: String? = null
    ): Response<GoogleCloudRunServicesResponse>

    // IAM Policy (for checking permissions)
    @GET("v1/projects/{projectId}:getIamPolicy")
    suspend fun getProjectIamPolicy(
        @Header("Authorization") authHeader: String,
        @Path("projectId") projectId: String,
        @Query("options.requestedPolicyVersion") policyVersion: Int = 3
    ): Response<GoogleCloudIamPolicy>

    // Operations (for long-running operations)
    @GET("v1/{operationName}")
    suspend fun getOperation(
        @Header("Authorization") authHeader: String,
        @Path("operationName") operationName: String
    ): Response<GoogleCloudOperation>
}

// Response wrapper classes
data class GoogleCloudProjectsResponse(
    val projects: List<GoogleCloudProject>? = null,
    val nextPageToken: String? = null
)

data class GoogleCloudServiceAccountsResponse(
    val accounts: List<GoogleCloudServiceAccount>? = null,
    val nextPageToken: String? = null
)

data class GoogleCloudSecretsResponse(
    val secrets: List<GoogleCloudSecret>? = null,
    val nextPageToken: String? = null
)

data class GoogleCloudSecretAccessResponse(
    val name: String,
    val payload: GoogleCloudSecretPayload? = null
)

data class GoogleCloudSecretPayload(
    val data: String, // base64 encoded
    val dataCrc32c: String? = null
)

data class GoogleCloudRunServicesResponse(
    val services: List<GoogleCloudRunService>? = null,
    val nextPageToken: String? = null
)

data class GoogleCloudIamPolicy(
    val version: Int,
    val bindings: List<GoogleCloudIamBinding>? = null,
    val auditConfigs: List<GoogleCloudAuditConfig>? = null,
    val etag: String
)

data class GoogleCloudIamBinding(
    val role: String,
    val members: List<String>,
    val condition: GoogleCloudExpr? = null
)

data class GoogleCloudAuditConfig(
    val service: String,
    val auditLogConfigs: List<GoogleCloudAuditLogConfig>? = null
)

data class GoogleCloudAuditLogConfig(
    val logType: String,
    val exemptedMembers: List<String>? = null
)

data class GoogleCloudExpr(
    val expression: String,
    val title: String? = null,
    val description: String? = null,
    val location: String? = null
)

data class GoogleCloudOperation(
    val name: String,
    val metadata: Any? = null,
    val done: Boolean,
    val error: GoogleCloudStatus? = null,
    val response: Any? = null
)

data class GoogleCloudStatus(
    val code: Int,
    val message: String,
    val details: List<Any>? = null
)