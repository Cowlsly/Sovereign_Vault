package com.cowlsly.sovereignvault.data.remote

import com.cowlsly.sovereignvault.data.model.GitHubRepository
import com.cowlsly.sovereignvault.data.model.GitHubUser
import com.cowlsly.sovereignvault.data.model.GitHubWorkflow
import retrofit2.Response
import retrofit2.http.*

/**
 * GitHub API interfaces for Sovereign Vault.
 * Read-first operations for repository and workflow management.
 */
interface GitHubApi {

    // User
    @GET("user")
    suspend fun getAuthenticatedUser(): Response<GitHubUser>

    @GET("users/{username}")
    suspend fun getUser(@Path("username") username: String): Response<GitHubUser>

    // Repositories
    @GET("user/repos")
    suspend fun listUserRepositories(
        @Query("type") type: String = "owner",
        @Query("sort") sort: String = "updated",
        @Query("per_page") perPage: Int = 100,
        @Query("page") page: Int = 1
    ): Response<List<GitHubRepository>>

    @GET("orgs/{org}/repos")
    suspend fun listOrgRepositories(
        @Path("org") org: String,
        @Query("type") type: String = "all",
        @Query("sort") sort: String = "updated",
        @Query("per_page") perPage: Int = 100,
        @Query("page") page: Int = 1
    ): Response<List<GitHubRepository>>

    @GET("repos/{owner}/{repo}")
    suspend fun getRepository(@Path("owner") owner: String, @Path("repo") repo: String): Response<GitHubRepository>

    // Contents (read-only)
    @GET("repos/{owner}/{repo}/contents/{path}")
    suspend fun getContents(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("path") path: String,
        @Query("ref") ref: String? = null
    ): Response<GitHubContent>

    @GET("repos/{owner}/{repo}/contents/{path}")
    suspend fun getContentsList(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("path") path: String,
        @Query("ref") ref: String? = null
    ): Response<List<GitHubContent>>

    // Actions/Workflows
    @GET("repos/{owner}/{repo}/actions/workflows")
    suspend fun listWorkflows(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Query("per_page") perPage: Int = 100
    ): Response<GitHubWorkflowList>

    @GET("repos/{owner}/{repo}/actions/workflows/{workflow_id}/runs")
    suspend fun listWorkflowRuns(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("workflow_id") workflowId: String,
        @Query("per_page") perPage: Int = 50,
        @Query("status") status: String? = null,
        @Query("branch") branch: String? = null
    ): Response<GitHubWorkflowRunList>

    @GET("repos/{owner}/{repo}/actions/runs")
    suspend fun listAllWorkflowRuns(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Query("per_page") perPage: Int = 50,
        @Query("status") status: String? = null,
        @Query("branch") branch: String? = null
    ): Response<GitHubWorkflowRunList>

    // Secrets (list only, no values)
    @GET("repos/{owner}/{repo}/actions/secrets")
    suspend fun listRepositorySecrets(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Response<GitHubSecretList>

    @GET("orgs/{org}/actions/secrets")
    suspend fun listOrgSecrets(@Path("org") org: String): Response<GitHubSecretList>

    @GET("repos/{owner}/{repo}/dependabot/secrets")
    suspend fun listDependabotSecrets(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Response<GitHubSecretList>

    // Deploy keys (read-only)
    @GET("repos/{owner}/{repo}/keys")
    suspend fun listDeployKeys(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Response<List<GitHubDeployKey>>

    // Environments
    @GET("repos/{owner}/{repo}/environments")
    suspend fun listEnvironments(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Response<GitHubEnvironmentList>

    // Branch protection
    @GET("repos/{owner}/{repo}/branches/{branch}/protection")
    suspend fun getBranchProtection(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("branch") branch: String
    ): Response<GitHubBranchProtection>

    // Issues (read-only)
    @GET("repos/{owner}/{repo}/issues")
    suspend fun listIssues(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Query("state") state: String = "open",
        @Query("per_page") perPage: Int = 50
    ): Response<List<GitHubIssue>>

    // Pull requests (read-only)
    @GET("repos/{owner}/{repo}/pulls")
    suspend fun listPullRequests(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Query("state") state: String = "open",
        @Query("per_page") perPage: Int = 50
    ): Response<List<GitHubPullRequest>>

    // Rate limit
    @GET("rate_limit")
    suspend fun getRateLimit(): Response<GitHubRateLimit>
}

// GitHub DTOs
data class GitHubUser(
    val login: String,
    val id: Long,
    val avatar_url: String,
    val name: String? = null,
    val company: String? = null,
    val blog: String? = null,
    val location: String? = null,
    val email: String? = null,
    val bio: String? = null,
    val public_repos: Int,
    val followers: Int,
    val following: Int,
    val created_at: String,
    val updated_at: String,
    val type: String,
    val site_admin: Boolean
)

data class GitHubRepository(
    val id: Long,
    val name: String,
    val full_name: String,
    val owner: GitHubUser,
    val private: Boolean,
    val description: String? = null,
    val fork: Boolean,
    val html_url: String,
    val clone_url: String,
    val ssh_url: String,
    val default_branch: String,
    val stargazers_count: Int,
    val forks_count: Int,
    val open_issues_count: Int,
    val language: String? = null,
    val topics: List<String> = emptyList(),
    val created_at: String,
    val updated_at: String,
    val pushed_at: String? = null,
    val permissions: GitHubPermissions? = null
)

data class GitHubPermissions(
    val admin: Boolean,
    val maintain: Boolean,
    val push: Boolean,
    val pull: Boolean
)

data class GitHubContent(
    val name: String,
    val path: String,
    val sha: String,
    val size: Long,
    val url: String,
    val html_url: String,
    val git_url: String,
    val download_url: String? = null,
    val type: String, // "file" or "dir"
    val content: String? = null, // Base64 encoded for files
    val encoding: String? = null
)

data class GitHubWorkflowList(
    val total_count: Int,
    val workflows: List<GitHubWorkflow> = emptyList()
)

data class GitHubWorkflow(
    val id: Long,
    val name: String,
    val path: String,
    val state: String, // "active", "disabled_manually", "disabled_inactivity"
    val created_at: String,
    val updated_at: String,
    val url: String,
    val html_url: String,
    val badge_url: String
)

data class GitHubWorkflowRunList(
    val total_count: Int,
    val workflow_runs: List<GitHubWorkflowRun> = emptyList()
)

data class GitHubWorkflowRun(
    val id: Long,
    val name: String,
    val head_branch: String,
    val head_sha: String,
    val run_number: Int,
    val event: String,
    val status: String, // "queued", "in_progress", "completed"
    val conclusion: String? = null, // "success", "failure", "cancelled", etc.
    val workflow_id: Long,
    val run_attempt: Int,
    val created_at: String,
    val updated_at: String,
    val run_started_at: String? = null,
    val html_url: String,
    val jobs_url: String,
    val logs_url: String,
    val check_suite_url: String,
    val artifacts_url: String
)

data class GitHubSecretList(
    val total_count: Int,
    val secrets: List<GitHubSecret> = emptyList()
)

data class GitHubSecret(
    val name: String,
    val created_at: String,
    val updated_at: String,
    val visibility: String, // "all", "private", "selected"
    val selected_repositories_url: String? = null
)

data class GitHubDeployKey(
    val id: Long,
    val key: String,
    val url: String,
    val title: String,
    val verified: Boolean,
    val created_at: String,
    val read_only: Boolean
)

data class GitHubEnvironmentList(
    val total_count: Int,
    val environments: List<GitHubEnvironment> = emptyList()
)

data class GitHubEnvironment(
    val id: Long,
    val name: String,
    val url: String,
    val html_url: String,
    val created_at: String,
    val updated_at: String,
    val protection_rules: List<GitHubProtectionRule> = emptyList()
)

data class GitHubProtectionRule(
    val type: String,
    val id: Int? = null,
    val reviews_required: Int? = null
)

data class GitHubBranchProtection(
    val url: String,
    val enabled: Boolean,
    val required_status_checks: GitHubStatusChecks? = null,
    val enforce_admins: GitHubEnforceAdmins? = null,
    val required_pull_request_reviews: GitHubPRReviews? = null,
    val restrictions: GitHubRestrictions? = null,
    val required_linear_history: Boolean? = null,
    val allow_force_pushes: Boolean? = null,
    val allow_deletions: Boolean? = null,
    val required_conversation_resolution: Boolean? = null
)

data class GitHubStatusChecks(
    val strict: Boolean,
    val contexts: List<String> = emptyList()
)

data class GitHubEnforceAdmins(
    val enabled: Boolean,
    val url: String
)

data class GitHubPRReviews(
    val dismissal_restrictions: GitHubDismissalRestrictions? = null,
    val dismiss_stale_reviews: Boolean,
    val require_code_owner_reviews: Boolean,
    val required_approving_review_count: Int,
    val url: String
)

data class GitHubDismissalRestrictions(
    val users: List<GitHubUser> = emptyList(),
    val teams: List<Any> = emptyList()
)

data class GitHubRestrictions(
    val users: List<GitHubUser> = emptyList(),
    val teams: List<Any> = emptyList(),
    val apps: List<Any> = emptyList()
)

data class GitHubIssue(
    val id: Long,
    val number: Int,
    val title: String,
    val user: GitHubUser,
    val state: String,
    val locked: Boolean,
    val assignee: GitHubUser? = null,
    val assignees: List<GitHubUser> = emptyList(),
    val labels: List<GitHubLabel> = emptyList(),
    val created_at: String,
    val updated_at: String,
    val closed_at: String? = null,
    val comments: Int,
    val pull_request: GitHubPullRequestRef? = null,
    val body: String? = null
)

data class GitHubLabel(
    val id: Long,
    val name: String,
    val color: String,
    val description: String? = null
)

data class GitHubPullRequestRef(
    val url: String,
    val html_url: String,
    val diff_url: String,
    val patch_url: String
)

data class GitHubPullRequest(
    val id: Long,
    val number: Int,
    val title: String,
    val user: GitHubUser,
    val state: String,
    val locked: Boolean,
    val head: GitHubBranchRef,
    val base: GitHubBranchRef,
    val created_at: String,
    val updated_at: String,
    val closed_at: String? = null,
    val merged_at: String? = null,
    val merge_commit_sha: String? = null,
    val body: String? = null,
    val draft: Boolean,
    val mergeable: Boolean? = null,
    val additions: Int? = null,
    val deletions: Int? = null,
    val changed_files: Int? = null
)

data class GitHubBranchRef(
    val label: String,
    val ref: String,
    val sha: String,
    val repo: GitHubRepository? = null
)

data class GitHubRateLimit(
    val rate: GitHubRateLimitInfo,
    val resources: GitHubRateLimitResources
)

data class GitHubRateLimitInfo(
    val limit: Int,
    val remaining: Int,
    val reset: Int,
    val used: Int
)

data class GitHubRateLimitResources(
    val core: GitHubRateLimitInfo,
    val search: GitHubRateLimitInfo,
    val graphql: GitHubRateLimitInfo,
    val integration_manifest: GitHubRateLimitInfo,
    val code_scanning: GitHubRateLimitInfo,
    val actions: GitHubRateLimitInfo
)