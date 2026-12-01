package com.cowlsly.sovereignvault.data.remote

import com.cowlsly.sovereignvault.data.model.GoogleCloudProject
import com.cowlsly.sovereignvault.data.model.GoogleCloudServiceAccount
import com.cowlsly.sovereignvault.data.model.GoogleCloudIamPolicy
import retrofit2.Response
import retrofit2.http.*

/**
 * Google Cloud API interfaces for Sovereign Vault.
 * Uses read-only operations where possible, with write operations requiring explicit approval.
 */
interface GoogleCloudApi {

    // Projects
    @GET("v1/projects")
    suspend fun listProjects(
        @Query("filter") filter: String? = null,
        @Query("pageSize") pageSize: Int = 100,
        @Query("pageToken") pageToken: String? = null
    ): Response<GoogleCloudProjectList>

    @GET("v1/projects/{projectId}")
    suspend fun getProject(
        @Path("projectId") projectId: String
    ): Response<GoogleCloudProject>

    // Service Accounts
    @GET("v1/projects/{projectId}/serviceAccounts")
    suspend fun listServiceAccounts(
        @Path("projectId") projectId: String,
        @Query("pageSize") pageSize: Int = 100,
        @Query("pageToken") pageToken: String? = null
    ): Response<GoogleCloudServiceAccountList>

    @GET("v1/projects/{projectId}/serviceAccounts/{accountEmail}")
    suspend fun getServiceAccount(
        @Path("projectId") projectId: String,
        @Path("accountEmail") accountEmail: String
    ): Response<GoogleCloudServiceAccount>

    // IAM Policies (read-only)
    @POST("v1/projects/{projectId}:getIamPolicy")
    suspend fun getProjectIamPolicy(
        @Path("projectId") projectId: String,
        @Body request: GetIamPolicyRequest
    ): Response<GoogleCloudIamPolicy>

    @POST("v1/projects/{projectId}/serviceAccounts/{accountEmail}:getIamPolicy")
    suspend fun getServiceAccountIamPolicy(
        @Path("projectId") projectId: String,
        @Path("accountEmail") accountEmail: String,
        @Body request: GetIamPolicyRequest
    ): Response<GoogleCloudIamPolicy>

    // Cloud Run (read-only)
    @GET("v1/projects/{projectId}/locations/{location}/services")
    suspend fun listCloudRunServices(
        @Path("projectId") projectId: String,
        @Path("location") location: String,
        @Query("pageSize") pageSize: Int = 100
    ): Response<CloudRunServiceList>

    // Secret Manager (read-only)
    @GET("v1/projects/{projectId}/secrets")
    suspend fun listSecrets(
        @Path("projectId") projectId: String,
        @Query("pageSize") pageSize: Int = 100
    ): Response<SecretList>

    @GET("v1/projects/{projectId}/secrets/{secretId}/versions/{versionId}")
    suspend fun getSecretVersion(
        @Path("projectId") projectId: String,
        @Path("secretId") secretId: String,
        @Path("versionId") versionId: String
    ): Response<SecretVersion>

    // Compute Engine (read-only)
    @GET("compute/v1/projects/{projectId}/zones/{zone}/instances")
    suspend fun listInstances(
        @Path("projectId") projectId: String,
        @Path("zone") zone: String
    ): Response<InstanceList>

    // Cloud Functions (read-only)
    @GET("v1/projects/{projectId}/locations/{location}/functions")
    suspend fun listFunctions(
        @Path("projectId") projectId: String,
        @Path("location") location: String
    ): Response<FunctionList>

    // Monitoring/Logging (read-only)
    @GET("v3/projects/{projectId}/timeSeries")
    suspend fun listTimeSeries(
        @Path("projectId") projectId: String,
        @Query("filter") filter: String,
        @Query("interval.endTime") endTime: String,
        @Query("interval.startTime") startTime: String
    ): Response<TimeSeriesList>
}

// Request/Response DTOs
data class GetIamPolicyRequest(
    val options: GetPolicyOptions? = null
)

data class GetPolicyOptions(
    val requestedPolicyVersion: Int = 3
)

data class GoogleCloudProjectList(
    val projects: List<GoogleCloudProject> = emptyList(),
    val nextPageToken: String? = null
)

data class GoogleCloudServiceAccountList(
    val accounts: List<GoogleCloudServiceAccount> = emptyList(),
    val nextPageToken: String? = null
)

data class CloudRunServiceList(
    val items: List<CloudRunService> = emptyList(),
    val nextPageToken: String? = null
)

data class CloudRunService(
    val name: String,
    val metadata: CloudRunMetadata,
    val spec: CloudRunSpec,
    val status: CloudRunStatus
)

data class CloudRunMetadata(
    val name: String,
    val namespace: String,
    val uid: String,
    val creationTimestamp: String,
    val labels: Map<String, String> = emptyMap(),
    val annotations: Map<String, String> = emptyMap()
)

data class CloudRunSpec(
    val template: CloudRunTemplate
)

data class CloudRunTemplate(
    val spec: CloudRunPodSpec
)

data class CloudRunPodSpec(
    val containers: List<CloudRunContainer> = emptyList(),
    val serviceAccountName: String? = null
)

data class CloudRunContainer(
    val image: String,
    val ports: List<CloudRunPort> = emptyList(),
    val env: List<CloudRunEnvVar> = emptyList(),
    val resources: CloudRunResources? = null
)

data class CloudRunPort(
    val containerPort: Int = 8080
)

data class CloudRunEnvVar(
    val name: String,
    val value: String? = null,
    val valueFrom: CloudRunEnvVarSource? = null
)

data class CloudRunEnvVarSource(
    val secretKeyRef: CloudRunSecretKeyRef? = null
)

data class CloudRunSecretKeyRef(
    val name: String,
    val key: String
)

data class CloudRunResources(
    val limits: Map<String, String> = emptyMap()
)

data class CloudRunStatus(
    val conditions: List<CloudRunCondition> = emptyList(),
    val url: String? = null,
    val traffic: List<CloudRunTrafficTarget> = emptyList(),
    val latestCreatedRevisionName: String? = null,
    val latestReadyRevisionName: String? = null
)

data class CloudRunCondition(
    val type: String,
    val status: String,
    val reason: String? = null,
    val message: String? = null
)

data class CloudRunTrafficTarget(
    val revisionName: String,
    val percent: Int,
    val tag: String? = null
)

data class SecretList(
    val secrets: List<Secret> = emptyList(),
    val nextPageToken: String? = null
)

data class Secret(
    val name: String,
    val labels: Map<String, String> = emptyMap(),
    val createTime: String,
    val updateTime: String
)

data class SecretVersion(
    val name: String,
    val payload: SecretPayload? = null,
    val createTime: String,
    val state: String
)

data class SecretPayload(
    val data: String // Base64 encoded
)

data class InstanceList(
    val items: List<Instance> = emptyList()
)

data class Instance(
    val id: String,
    val name: String,
    val zone: String,
    val status: String,
    val machineType: String,
    val networkInterfaces: List<NetworkInterface> = emptyList(),
    val metadata: InstanceMetadata? = null,
    val labels: Map<String, String> = emptyMap()
)

data class NetworkInterface(
    val network: String,
    val networkIP: String? = null,
    val accessConfigs: List<AccessConfig> = emptyList()
)

data class AccessConfig(
    val type: String,
    val natIP: String? = null
)

data class InstanceMetadata(
    val items: List<MetadataItem> = emptyList()
)

data class MetadataItem(
    val key: String,
    val value: String? = null
)

data class FunctionList(
    val functions: List<CloudFunction> = emptyList()
)

data class CloudFunction(
    val name: String,
    val description: String? = null,
    val entryPoint: String,
    val runtime: String,
    val status: String,
    val httpsTrigger: HttpsTrigger? = null,
    val labels: Map<String, String> = emptyMap()
)

data class HttpsTrigger(
    val url: String
)

data class TimeSeriesList(
    val timeSeries: List<TimeSeries> = emptyList(),
    val nextPageToken: String? = null
)

data class TimeSeries(
    val metric: Metric,
    val resource: MonitoredResource,
    val points: List<Point> = emptyList()
)

data class Metric(
    val type: String,
    val labels: Map<String, String> = emptyMap()
)

data class MonitoredResource(
    val type: String,
    val labels: Map<String, String> = emptyMap()
)

data class Point(
    val interval: TimeInterval,
    val value: TypedValue
)

data class TimeInterval(
    val startTime: String,
    val endTime: String
)

data class TypedValue(
    val doubleValue: Double? = null,
    val int64Value: String? = null,
    val stringValue: String? = null,
    val distributionValue: Distribution? = null
)

data class Distribution(
    val count: String,
    val mean: Double,
    val sumOfSquaredDeviation: Double,
    val bucketOptions: BucketOptions? = null,
    val buckets: List<Bucket> = emptyList()
)

data class BucketOptions(
    val linearBuckets: LinearBuckets? = null,
    val exponentialBuckets: ExponentialBuckets? = null,
    val explicitBuckets: ExplicitBuckets? = null
)

data class LinearBuckets(
    val numFiniteBuckets: Int,
    val width: Double,
    val offset: Double
)

data class ExponentialBuckets(
    val numFiniteBuckets: Int,
    val growthFactor: Double,
    val scale: Double
)

data class ExplicitBuckets(
    val bounds: List<Double> = emptyList()
)

data class Bucket(
    val lowBound: String? = null,
    val highBound: String? = null,
    val count: String
)