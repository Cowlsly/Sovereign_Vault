package com.cowlsly.sovereignvault.data.model

import kotlinx.serialization.Serializable

/**
 * Defender (Sovereign Defender) data models
 * 
 * Local debugging isolation and intrusion response system.
 */

@Serializable
enum class DefenderStatus {
    INITIALIZING,
    SECURE,
    WARNING,
    THREAT_DETECTED,
    COMPROMISED,
    EMERGENCY_LOCKED,
    ERROR,
    STOPPED
}

@Serializable
enum class DefenderThreatLevel(val ordinal: Int) {
    NONE(0),
    LOW(1),
    MEDIUM(2),
    HIGH(3),
    CRITICAL(4)
}

@Serializable
enum class DefenderAction {
    LOG_ONLY,
    ALERT_USER,
    BLOCK_OPERATION,
    REQUIRE_REAUTH,
    LOCK_VAULT,
    WIPE_CREDENTIALS,
    EMERGENCY_LOCK,
    NOTIFY_ADMIN
}

@Serializable
data class DefenderEvent(
    val id: String,
    val type: Type,
    val threatLevel: DefenderThreatLevel,
    val description: String,
    val timestamp: Long,
    val details: Map<String, Any> = emptyMap(),
    val acknowledged: Boolean = false,
    val acknowledgedAt: Long? = null
) {
    @Serializable
    enum class Type {
        DEBUGGER_DETECTED,
        ROOT_DETECTED,
        HOOKING_FRAMEWORK,
        TAMPER_DETECTED,
        EMULATOR_DETECTED,
        VPN_PROXY_DETECTED,
        SCREEN_CAPTURE_DETECTED,
        FILE_INTEGRITY_VIOLATION,
        SUSPICIOUS_NETWORK_ACTIVITY,
        UNAUTHORIZED_ACCESS_ATTEMPT,
        BRUTE_FORCE_DETECTED,
        ANOMALOUS_BEHAVIOR
    }
}

@Serializable
data class DefenderPolicy(
    val version: String = "1.0",
    val enabled: Boolean = true,
    val threatResponses: Map<DefenderThreatLevel, List<DefenderAction>> = defaultThreatResponses(),
    val checkIntervals: CheckIntervals = CheckIntervals(),
    val autoLockOnCritical: Boolean = true,
    val autoWipeOnCritical: Boolean = false,
    val notifyOnThreat: Boolean = true,
    val logAllEvents: Boolean = true,
    val persistentMonitoring: Boolean = true
) {
    fun getActionsForThreatLevel(level: DefenderThreatLevel): List<DefenderAction> {
        return threatResponses[level] ?: emptyList()
    }
    
    companion object {
        private fun defaultThreatResponses(): Map<DefenderThreatLevel, List<DefenderAction>> {
            return mapOf(
                DefenderThreatLevel.NONE to listOf(DefenderAction.LOG_ONLY),
                DefenderThreatLevel.LOW to listOf(DefenderAction.LOG_ONLY, DefenderAction.ALERT_USER),
                DefenderThreatLevel.MEDIUM to listOf(
                    DefenderAction.LOG_ONLY, 
                    DefenderAction.ALERT_USER, 
                    DefenderAction.BLOCK_OPERATION,
                    DefenderAction.REQUIRE_REAUTH
                ),
                DefenderThreatLevel.HIGH to listOf(
                    DefenderAction.LOG_ONLY,
                    DefenderAction.ALERT_USER,
                    DefenderAction.BLOCK_OPERATION,
                    DefenderAction.REQUIRE_REAUTH,
                    DefenderAction.LOCK_VAULT
                ),
                DefenderThreatLevel.CRITICAL to listOf(
                    DefenderAction.LOG_ONLY,
                    DefenderAction.ALERT_USER,
                    DefenderAction.BLOCK_OPERATION,
                    DefenderAction.REQUIRE_REAUTH,
                    DefenderAction.LOCK_VAULT,
                    DefenderAction.WIPE_CREDENTIALS,
                    DefenderAction.EMERGENCY_LOCK,
                    DefenderAction.NOTIFY_ADMIN
                )
            )
        }
        
        fun defaultPolicy(): DefenderPolicy {
            return DefenderPolicy()
        }
    }
}

@Serializable
data class CheckIntervals(
    val debuggerCheckMs: Long = 30000,
    val rootCheckMs: Long = 60000,
    val hookingCheckMs: Long = 30000,
    val tamperCheckMs: Long = 120000,
    val emulatorCheckMs: Long = 300000,
    val vpnCheckMs: Long = 60000,
    val screenCaptureCheckMs: Long = 30000,
    val fileIntegrityCheckMs: Long = 600000,
    val networkCheckMs: Long = 120000
)

@Serializable
data class DefenderConfig(
    val policy: DefenderPolicy = DefenderPolicy.defaultPolicy(),
    val excludedPackages: List<String> = emptyList(), // Packages to ignore (e.g., development tools)
    val trustedSigningCerts: List<String> = emptyList(), // SHA-256 of trusted certs
    val allowedEmulators: List<String> = emptyList(), // Package names of allowed emulators
    val maxFailedAuthAttempts: Int = 5,
    val lockoutDurationMs: Long = 300000, // 5 minutes
    val enableHardwareAttestation: Boolean = true,
    val enableNetworkMonitoring: Boolean = true,
    val enableProcessMonitoring: Boolean = true
)

@Serializable
data class DefenderStats(
    val totalScans: Long = 0,
    val threatsDetected: Long = 0,
    val threatsAcknowledged: Long = 0,
    val emergencyLocksTriggered: Long = 0,
    val vaultLocksTriggered: Long = 0,
    val credentialWipesTriggered: Long = 0,
    val lastScanTimestamp: Long = 0,
    val uptimeMs: Long = 0
)

@Serializable
data class DefenderReport(
    val timestamp: Long,
    val status: DefenderStatus,
    val threatLevel: DefenderThreatLevel,
    val activeThreats: List<DefenderEvent>,
    val recentEvents: List<DefenderEvent>,
    val stats: DefenderStats,
    val policy: DefenderPolicy,
    val deviceInfo: DeviceSecurityInfo
)

@Serializable
data class DeviceSecurityInfo(
    val isRooted: Boolean,
    val isDebuggable: Boolean,
    val isEmulator: Boolean,
    val hasVpn: Boolean,
    val selinuxStatus: String,
    val androidVersion: Int,
    val securityPatchLevel: String,
    val hardwareBackedKeystore: Boolean,
    val strongBoxAvailable: Boolean,
    val biometricAvailable: Boolean,
    val installedPackagesCount: Int,
    val suspiciousPackages: List<String>
)