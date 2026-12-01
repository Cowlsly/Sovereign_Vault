package com.cowlsly.sovereignvault.data.model

import kotlinx.serialization.Serializable

/**
 * Identity and settings models
 */

@Serializable
data class IdentityConfig(
    val userName: String = "Shane Cowl",
    val userEmail: String = "Cowlsly.Me@Gmail.Com",
    val organization: String = "Cowlsly Labs",
    val recoveryEmail: String = "Cowlsly.Mw@Proton.Me",
    val biometricEnabled: Boolean = true,
    val autoLockTimeoutMinutes: Int = 5,
    val requireAuthForSensitive: Boolean = true,
    val auditLogRetentionDays: Int = 90,
    val theme: ThemePreference = ThemePreference.SYSTEM,
    val language: String = "en",
    val notificationsEnabled: Boolean = true
) {
    @Serializable
    enum class ThemePreference {
        LIGHT, DARK, SYSTEM
    }
}

@Serializable
data class RecoveryConfig(
    val recoveryEmail: String,
    val recoveryPhraseHash: String?, // Argon2 hash of recovery phrase
    val recoveryKeys: List<RecoveryKey> = emptyList(),
    val maxRecoveryAttempts: Int = 3,
    val lockoutDurationHours: Int = 24
)

@Serializable
data class RecoveryKey(
    val id: String,
    val name: String,
    val publicKey: String, // Base64 encoded
    val createdAt: Long,
    val usedAt: Long? = null
)