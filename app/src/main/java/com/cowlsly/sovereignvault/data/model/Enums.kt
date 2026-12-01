package com.cowlsly.sovereignvault.data.model

/**
 * Credential types supported by Sovereign Vault
 */
enum class CredentialType(val value: Int, val displayName: String) {
    API_KEY(1, "API Key"),
    OAUTH_TOKEN(2, "OAuth Token"),
    SERVICE_ACCOUNT_JSON(3, "Service Account JSON"),
    SSH_KEY(4, "SSH Key"),
    TLS_CERTIFICATE(5, "TLS Certificate"),
    DATABASE_PASSWORD(6, "Database Password"),
    ENCRYPTION_KEY(7, "Encryption Key"),
    WEBHOOK_SECRET(8, "Webhook Secret"),
    CUSTOM(99, "Custom");

    companion object {
        fun fromValue(value: Int): CredentialType = values().firstOrNull { it.value == value } ?: CUSTOM
    }
}

/**
 * Cloud infrastructure providers
 */
enum class ProviderType(val value: Int, val displayName: String, val iconResource: String) {
    GOOGLE_CLOUD(1, "Google Cloud", "ic_provider_gcp"),
    AWS(2, "Amazon Web Services", "ic_provider_aws"),
    IONOS(3, "IONOS", "ic_provider_ionos"),
    CLOUDFLARE(4, "Cloudflare", "ic_provider_cloudflare"),
    GITHUB(5, "GitHub", "ic_provider_github"),
    SUPABASE(6, "Supabase", "ic_provider_supabase"),
    CUSTOM(99, "Custom Provider", "ic_provider_custom");

    companion object {
        fun fromValue(value: Int): ProviderType = values().firstOrNull { it.value == value } ?: CUSTOM
    }
}

/**
 * AI Agent types in the Cowlsly ecosystem
 */
enum class AgentType(val value: Int, val displayName: String, val agentId: String) {
    MARLA_AI(1, "Marla-AI", "marla-ai"),
    USSYLIA_AI(2, "Ussylia-AI", "ussylia-ai"),
    SUMMER_AI(3, "Summer-AI", "summer-ai"),
    SASCHA_AI(4, "Sascha-AI", "sascha-ai"),
    KERYVIK_AI(5, "Keryvik-AI", "keryvik-ai"),
    VAELO_AI(6, "Vaelor-AI", "vaelor-ai"),
    CUSTOM_AGENT(99, "Custom Agent", "custom");

    companion object {
        fun fromValue(value: Int): AgentType = values().firstOrNull { it.value == value } ?: CUSTOM_AGENT
        fun fromAgentId(agentId: String): AgentType = values().firstOrNull { it.agentId == agentId } ?: CUSTOM_AGENT
    }
}

/**
 * Operation status for audit logging
 */
enum class OperationStatus(val value: Int, val displayName: String) {
    PENDING(1, "Pending"),
    AUTHORIZED(2, "Authorized"),
    EXECUTING(3, "Executing"),
    SUCCESS(4, "Success"),
    FAILED(5, "Failed"),
    REVOKED(6, "Revoked"),
    EXPIRED(7, "Expired"),
    BLOCKED(8, "Blocked");

    companion object {
        fun fromValue(value: Int): OperationStatus = values().firstOrNull { it.value == value } ?: FAILED
    }
}

/**
 * Permission scopes for agent operations
 */
enum class PermissionScope(val value: Int, val displayName: String, val description: String) {
    READ(1, "Read", "Read-only access to resources"),
    LIST(2, "List", "List resources without modification"),
    WRITE(3, "Write", "Create and modify resources"),
    DELETE(4, "Delete", "Delete resources"),
    ADMIN(5, "Admin", "Full administrative access"),
    DEPLOY(6, "Deploy", "Deploy applications and services"),
    SECRETS_READ(7, "Secrets Read", "Read secrets through broker"),
    SECRETS_WRITE(8, "Secrets Write", "Create/update secrets through broker"),
    INFRASTRUCTURE(9, "Infrastructure", "Manage infrastructure resources"),
    BILLING(10, "Billing", "View and manage billing"),
    IAM(11, "IAM", "Manage identity and access"),
    EMERGENCY(12, "Emergency", "Emergency operations (requires explicit approval)");

    companion object {
        fun fromValue(value: Int): PermissionScope = values().firstOrNull { it.value == value } ?: READ
    }
}

/**
 * Authentication methods for providers
 */
enum class AuthMethod(val value: Int, val displayName: String) {
    SERVICE_ACCOUNT_KEY(1, "Service Account Key"),
    WORKLOAD_IDENTITY(2, "Workload Identity Federation"),
    OAUTH_CLIENT_CREDENTIALS(3, "OAuth Client Credentials"),
    OAUTH_AUTHORIZATION_CODE(4, "OAuth Authorization Code"),
    API_KEY(5, "API Key"),
    BEARER_TOKEN(6, "Bearer Token"),
    MTLS(7, "mTLS Certificate"),
    SSH_KEY(8, "SSH Key"),
    CUSTOM(99, "Custom");

    companion object {
        fun fromValue(value: Int): AuthMethod = values().firstOrNull { it.value == value } ?: CUSTOM
    }
}

/**
 * Credential alias status
 */
enum class AliasStatus(val value: Int, val displayName: String) {
    ACTIVE(1, "Active"),
    EXPIRED(2, "Expired"),
    REVOKED(3, "Revoked"),
    PENDING_ROTATION(4, "Pending Rotation"),
    ERROR(5, "Error");

    companion object {
        fun fromValue(value: Int): AliasStatus = values().firstOrNull { it.value == value } ?: ERROR
    }
}