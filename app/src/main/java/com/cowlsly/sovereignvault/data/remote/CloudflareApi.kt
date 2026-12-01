package com.cowlsly.sovereignvault.data.remote

import com.cowlsly.sovereignvault.data.model.CloudflareZone
import com.cowlsly.sovereignvault.data.model.CloudflareDnsRecord
import com.cowlsly.sovereignvault.data.model.CloudflareWorker
import retrofit2.Response
import retrofit2.http.*

/**
 * Cloudflare API interfaces for Sovereign Vault.
 * Read-first operations for DNS, Workers, and Zone management.
 */
interface CloudflareApi {

    // User/Account
    @GET("user")
    suspend fun getUser(): Response<CloudflareUserResponse>

    @GET("accounts")
    suspend fun listAccounts(
        @Query("per_page") perPage: Int = 100
    ): Response<CloudflareAccountListResponse>

    // Zones
    @GET("zones")
    suspend fun listZones(
        @Query("per_page") perPage: Int = 100,
        @Query("page") page: Int = 1,
        @Query("status") status: String? = null
    ): Response<CloudflareZoneListResponse>

    @GET("zones/{zone_identifier}")
    suspend fun getZone(@Path("zone_identifier") zoneId: String): Response<CloudflareZoneResponse>

    // DNS Records
    @GET("zones/{zone_identifier}/dns_records")
    suspend fun listDnsRecords(
        @Path("zone_identifier") zoneId: String,
        @Query("type") type: String? = null,
        @Query("name") name: String? = null,
        @Query("per_page") perPage: Int = 100,
        @Query("page") page: Int = 1
    ): Response<CloudflareDnsRecordListResponse>

    @GET("zones/{zone_identifier}/dns_records/{identifier}")
    suspend fun getDnsRecord(
        @Path("zone_identifier") zoneId: String,
        @Path("identifier") recordId: String
    ): Response<CloudflareDnsRecordResponse>

    // Workers
    @GET("accounts/{account_identifier}/workers/scripts")
    suspend fun listWorkers(
        @Path("account_identifier") accountId: String,
        @Query("per_page") perPage: Int = 100
    ): Response<CloudflareWorkerListResponse>

    @GET("accounts/{account_identifier}/workers/scripts/{script_name}")
    suspend fun getWorker(
        @Path("account_identifier") accountId: String,
        @Path("script_name") scriptName: String
    ): Response<CloudflareWorkerResponse>

    @GET("accounts/{account_identifier}/workers/scripts/{script_name}/subdomain")
    suspend fun getWorkerSubdomain(
        @Path("account_identifier") accountId: String,
        @Path("script_name") scriptName: String
    ): Response<CloudflareWorkerSubdomainResponse>

    // Workers KV (read-only)
    @GET("accounts/{account_identifier}/storage/kv/namespaces")
    suspend fun listKvNamespaces(
        @Path("account_identifier") accountId: String
    ): Response<CloudflareKvNamespaceListResponse>

    @GET("accounts/{account_identifier}/storage/kv/namespaces/{namespace_identifier}/keys")
    suspend fun listKvKeys(
        @Path("account_identifier") accountId: String,
        @Path("namespace_identifier") namespaceId: String,
        @Query("prefix") prefix: String? = null,
        @Query("limit") limit: Int = 1000
    ): Response<CloudflareKvKeyListResponse>

    // R2 (read-only)
    @GET("accounts/{account_identifier}/r2/buckets")
    suspend fun listR2Buckets(
        @Path("account_identifier") accountId: String
    ): Response<CloudflareR2BucketListResponse>

    // Pages (read-only)
    @GET("accounts/{account_identifier}/pages/projects")
    suspend fun listPagesProjects(
        @Path("account_identifier") accountId: String
    ): Response<CloudflarePagesProjectListResponse>

    // Access/Zero Trust (read-only)
    @GET("accounts/{account_identifier}/access/applications")
    suspend fun listAccessApplications(
        @Path("account_identifier") accountId: String
    ): Response<CloudflareAccessApplicationListResponse>

    // Firewall Rules (read-only)
    @GET("zones/{zone_identifier}/firewall/rules")
    suspend fun listFirewallRules(
        @Path("zone_identifier") zoneId: String
    ): Response<CloudflareFirewallRuleListResponse>

    // Analytics (read-only)
    @GET("zones/{zone_identifier}/analytics/dashboard")
    suspend fun getAnalyticsDashboard(
        @Path("zone_identifier") zoneId: String,
        @Query("since") since: String? = null,
        @Query("continuous") continuous: Boolean = false
    ): Response<CloudflareAnalyticsResponse>

    // Rate limit info
    @GET("user/tokens/verify")
    suspend fun verifyToken(): Response<CloudflareTokenVerifyResponse>
}

// Cloudflare DTOs
data class CloudflareUserResponse(
    val result: CloudflareUser? = null,
    val success: Boolean,
    val errors: List<CloudflareError> = emptyList(),
    val messages: List<CloudflareMessage> = emptyList()
)

data class CloudflareUser(
    val id: String,
    val email: String,
    val first_name: String? = null,
    val last_name: String? = null,
    val telephone: String? = null,
    val country: String? = null,
    val zipcode: String? = null,
    val created_on: String,
    val modified_on: String,
    val two_factor_authentication_enabled: Boolean
)

data class CloudflareAccountListResponse(
    val result: List<CloudflareAccount> = emptyList(),
    val success: Boolean,
    val errors: List<CloudflareError> = emptyList(),
    val messages: List<CloudflareMessage> = emptyList(),
    val result_info: CloudflareResultInfo? = null
)

data class CloudflareAccount(
    val id: String,
    val name: String,
    val type: String,
    val settings: CloudflareAccountSettings? = null
)

data class CloudflareAccountSettings(
    val enforce_twofactor: Boolean? = null
)

data class CloudflareZoneListResponse(
    val result: List<CloudflareZone> = emptyList(),
    val success: Boolean,
    val errors: List<CloudflareError> = emptyList(),
    val messages: List<CloudflareMessage> = emptyList(),
    val result_info: CloudflareResultInfo? = null
)

data class CloudflareZoneResponse(
    val result: CloudflareZone? = null,
    val success: Boolean,
    val errors: List<CloudflareError> = emptyList(),
    val messages: List<CloudflareMessage> = emptyList()
)

data class CloudflareZone(
    val id: String,
    val name: String,
    val status: String,
    val paused: Boolean,
    val type: String,
    val development_mode: Int,
    val name_servers: List<String> = emptyList(),
    val original_name_servers: List<String> = emptyList(),
    val original_registrar: String? = null,
    val original_dnshost: String? = null,
    val created_on: String,
    val modified_on: String,
    val activated_on: String? = null,
    val meta: CloudflareZoneMeta? = null,
    val owner: CloudflareOwner? = null,
    val account: CloudflareAccount? = null
)

data class CloudflareZoneMeta(
    val step: Int? = null,
    val custom_certificate_quota: Int? = null,
    val page_rule_quota: Int? = null,
    val phishing_detected: Boolean? = null,
    val multiple_rails_enabled: Boolean? = null,
    val wildcard_proxiable: Boolean? = null
)

data class CloudflareOwner(
    val id: String,
    val type: String,
    val email: String
)

data class CloudflareDnsRecordListResponse(
    val result: List<CloudflareDnsRecord> = emptyList(),
    val success: Boolean,
    val errors: List<CloudflareError> = emptyList(),
    val messages: List<CloudflareMessage> = emptyList(),
    val result_info: CloudflareResultInfo? = null
)

data class CloudflareDnsRecordResponse(
    val result: CloudflareDnsRecord? = null,
    val success: Boolean,
    val errors: List<CloudflareError> = emptyList(),
    val messages: List<CloudflareMessage> = emptyList()
)

data class CloudflareDnsRecord(
    val id: String,
    val zone_id: String,
    val zone_name: String,
    val name: String,
    val type: String, // A, AAAA, CNAME, TXT, MX, etc.
    val content: String,
    val proxiable: Boolean,
    val proxied: Boolean,
    val ttl: Int,
    val locked: Boolean,
    val meta: CloudflareDnsRecordMeta? = null,
    val comment: String? = null,
    val tags: List<String> = emptyList(),
    val created_on: String,
    val modified_on: String
)

data class CloudflareDnsRecordMeta(
    val auto_added: Boolean? = null,
    val managed_by_apps: Boolean? = null,
    val managed_by_argo_tunnel: Boolean? = null,
    val source: String? = null
)

data class CloudflareWorkerListResponse(
    val result: List<CloudflareWorker> = emptyList(),
    val success: Boolean,
    val errors: List<CloudflareError> = emptyList(),
    val messages: List<CloudflareMessage> = emptyList()
)

data class CloudflareWorkerResponse(
    val result: CloudflareWorker? = null,
    val success: Boolean,
    val errors: List<CloudflareError> = emptyList(),
    val messages: List<CloudflareMessage> = emptyList()
)

data class CloudflareWorker(
    val id: String? = null,
    val name: String,
    val etag: String? = null,
    val created_on: String? = null,
    val modified_on: String? = null,
    val script: String? = null,
    val handler: String? = null,
    val bindings: List<CloudflareWorkerBinding> = emptyList(),
    val routes: List<CloudflareWorkerRoute> = emptyList(),
    val usage_model: String? = null,
    val compatibility_date: String? = null,
    val compatibility_flags: List<String> = emptyList(),
    val logpush: Boolean? = null,
    val tail_consumers: List<Any> = emptyList()
)

data class CloudflareWorkerBinding(
    val name: String,
    val type: String, // "kv_namespace", "r2_bucket", "d1_database", "service", "plain_text", "json", "wasm_module"
    val namespace_id: String? = null,
    val bucket_name: String? = null,
    val database_name: String? = null,
    val database_id: String? = null,
    val service: String? = null,
    val text: String? = null,
    val module: Boolean? = null
)

data class CloudflareWorkerRoute(
    val pattern: String,
    val zone_id: String? = null,
    val script: String? = null
)

data class CloudflareWorkerSubdomainResponse(
    val result: CloudflareWorkerSubdomain? = null,
    val success: Boolean,
    val errors: List<CloudflareError> = emptyList(),
    val messages: List<CloudflareMessage> = emptyList()
)

data class CloudflareWorkerSubdomain(
    val subdomain: String,
    val created_on: String,
    val modified_on: String
)

data class CloudflareKvNamespaceListResponse(
    val result: List<CloudflareKvNamespace> = emptyList(),
    val success: Boolean,
    val errors: List<CloudflareError> = emptyList(),
    val messages: List<CloudflareMessage> = emptyList()
)

data class CloudflareKvNamespace(
    val id: String,
    val title: String,
    val created_on: String,
    val modified_on: String
)

data class CloudflareKvKeyListResponse(
    val result: List<CloudflareKvKey> = emptyList(),
    val success: Boolean,
    val errors: List<CloudflareError> = emptyList(),
    val messages: List<CloudflareMessage> = emptyList()
)

data class CloudflareKvKey(
    val name: String,
    val expiration: String? = null,
    val metadata: Any? = null
)

data class CloudflareR2BucketListResponse(
    val result: List<CloudflareR2Bucket> = emptyList(),
    val success: Boolean,
    val errors: List<CloudflareError> = emptyList(),
    val messages: List<CloudflareMessage> = emptyList()
)

data class CloudflareR2Bucket(
    val name: String,
    val creation_date: String,
    val location: String? = null
)

data class CloudflarePagesProjectListResponse(
    val result: List<CloudflarePagesProject> = emptyList(),
    val success: Boolean,
    val errors: List<CloudflareError> = emptyList(),
    val messages: List<CloudflareMessage> = emptyList()
)

data class CloudflarePagesProject(
    val name: String,
    val production_branch: String,
    val subdomain: String,
    val custom_domains: List<String> = emptyList(),
    val created_on: String,
    val updated_on: String
)

data class CloudflareAccessApplicationListResponse(
    val result: List<CloudflareAccessApplication> = emptyList(),
    val success: Boolean,
    val errors: List<CloudflareError> = emptyList(),
    val messages: List<CloudflareMessage> = emptyList()
)

data class CloudflareAccessApplication(
    val id: String,
    val name: String,
    val domain: String,
    val type: String,
    val session_duration: String,
    val uid: String,
    val created_at: String,
    val updated_at: String
)

data class CloudflareFirewallRuleListResponse(
    val result: List<CloudflareFirewallRule> = emptyList(),
    val success: Boolean,
    val errors: List<CloudflareError> = emptyList(),
    val messages: List<CloudflareMessage> = emptyList()
)

data class CloudflareFirewallRule(
    val id: String,
    val expression: String,
    val description: String? = null,
    val action: String,
    val paused: Boolean,
    val group: CloudflareFirewallGroup? = null,
    val products: List<String> = emptyList()
)

data class CloudflareFirewallGroup(
    val id: String,
    val name: String
)

data class CloudflareAnalyticsResponse(
    val result: CloudflareAnalytics? = null,
    val success: Boolean,
    val errors: List<CloudflareError> = emptyList(),
    val messages: List<CloudflareMessage> = emptyList()
)

data class CloudflareAnalytics(
    val totals: CloudflareAnalyticsTotals? = null,
    val timeseries: List<CloudflareAnalyticsTimeseries> = emptyList()
)

data class CloudflareAnalyticsTotals(
    val requests: CloudflareAnalyticsMetric? = null,
    val bandwidth: CloudflareAnalyticsMetric? = null,
    val threats: CloudflareAnalyticsMetric? = null,
    val pageviews: CloudflareAnalyticsMetric? = null,
    val uniques: CloudflareAnalyticsMetric? = null
)

data class CloudflareAnalyticsMetric(
    val all: Double? = null,
    val cached: Double? = null,
    val uncached: Double? = null,
    val content_type: Map<String, Double> = emptyMap(),
    val country: Map<String, Double> = emptyMap(),
    val ssl: Map<String, Double> = emptyMap(),
    val http_version: Map<String, Double> = emptyMap()
)

data class CloudflareAnalyticsTimeseries(
    val datetime: String,
    val requests: CloudflareAnalyticsMetric? = null,
    val bandwidth: CloudflareAnalyticsMetric? = null,
    val threats: CloudflareAnalyticsMetric? = null,
    val pageviews: CloudflareAnalyticsMetric? = null,
    val uniques: CloudflareAnalyticsMetric? = null
)

data class CloudflareTokenVerifyResponse(
    val result: CloudflareTokenVerifyResult? = null,
    val success: Boolean,
    val errors: List<CloudflareError> = emptyList(),
    val messages: List<CloudflareMessage> = emptyList()
)

data class CloudflareTokenVerifyResult(
    val id: String,
    val status: String,
    val not_before: Int,
    val expires_on: Int? = null,
    val user: CloudflareTokenUser? = null
)

data class CloudflareTokenUser(
    val id: String,
    val email: String,
    val type: String
)

data class CloudflareError(
    val code: Int,
    val message: String,
    val documentation_url: String? = null,
    val source: CloudflareErrorSource? = null
)

data class CloudflareErrorSource(
    val pointer: String? = null
)

data class CloudflareMessage(
    val code: Int,
    val message: String
)

data class CloudflareResultInfo(
    val page: Int,
    val per_page: Int,
    val total_pages: Int,
    val count: Int,
    val total_count: Int
)