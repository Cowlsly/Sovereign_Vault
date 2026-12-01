package com.cowlsly.sovereignvault.data.model

import kotlinx.serialization.Serializable

/**
 * Integration data models for Shizuku, Termux, PCAPdroid
 */

@Serializable
enum class IntegrationType {
    SHIZUKU,
    TERMUX,
    PCAPDROID
}

@Serializable
enum class IntegrationStatus {
    UNKNOWN,
    NOT_INSTALLED,
    OUTDATED,
    INSTALLED,
    PERMISSION_DENIED,
    NOT_RUNNING,
    VERIFIED,
    ERROR
}

@Serializable
data class IntegrationVerificationResult(
    val shizuku: ShizukuStatus,
    val termux: TermuxStatus,
    val pcapdroid: PcapdroidStatus,
    val timestamp: Long
) {
    val allVerified: Boolean
        get() = shizuku.status == IntegrationStatus.VERIFIED &&
                termux.status == IntegrationStatus.VERIFIED &&
                pcapdroid.status == IntegrationStatus.VERIFIED
}

@Serializable
data class ShizukuStatus(
    val status: IntegrationStatus = IntegrationStatus.UNKNOWN,
    val versionCode: Long = 0,
    val versionName: String = "",
    val apiLevel: Int = 0,
    val isRunning: Boolean = false,
    val hasPermission: Boolean = false,
    val details: String = "",
    val lastChecked: Long = System.currentTimeMillis()
) {
    companion object {
        fun UNKNOWN() = ShizukuStatus(status = IntegrationStatus.UNKNOWN, details = "Not checked")
        fun OUTDATED() = ShizukuStatus(status = IntegrationStatus.OUTDATED, details = "Version too old")
    }
}

@Serializable
data class TermuxStatus(
    val status: IntegrationStatus = IntegrationStatus.UNKNOWN,
    val versionCode: Long = 0,
    val versionName: String = "",
    val hasApi: Boolean = false,
    val apiVersion: Long = 0,
    val hasBoot: Boolean = false,
    val canExecute: Boolean = false,
    val homePath: String = "",
    val details: String = "",
    val lastChecked: Long = System.currentTimeMillis()
) {
    companion object {
        fun UNKNOWN() = TermuxStatus(status = IntegrationStatus.UNKNOWN, details = "Not checked")
        fun OUTDATED() = TermuxStatus(status = IntegrationStatus.OUTDATED, details = "Version too old")
    }
}

@Serializable
data class PcapdroidStatus(
    val status: IntegrationStatus = IntegrationStatus.UNKNOWN,
    val versionCode: Long = 0,
    val versionName: String = "",
    val vpnPrepared: Boolean = false,
    val isCapturing: Boolean = false,
    val details: String = "",
    val lastChecked: Long = System.currentTimeMillis()
) {
    companion object {
        fun UNKNOWN() = PcapdroidStatus(status = IntegrationStatus.UNKNOWN, details = "Not checked")
        fun OUTDATED() = PcapdroidStatus(status = IntegrationStatus.OUTDATED, details = "Version too old")
    }
}

@Serializable
data class TermuxCommand(
    val command: String,
    val args: List<String> = emptyList(),
    val workDir: String = "/data/data/com.termux/files/home",
    val timeoutMs: Long = 30000,
    val env: Map<String, String> = emptyMap()
)

@Serializable
data class TermuxCommandResult(
    val exitCode: Int,
    val stdout: String,
    val stderr: String,
    val executionTimeMs: Long
)

@Serializable
data class ShizukuCommand(
    val command: String,
    val args: List<String> = emptyList(),
    val env: Map<String, String> = emptyMap()
)

@Serializable
data class ShizukuCommandResult(
    val exitCode: Int,
    val stdout: String,
    val stderr: String
)

@Serializable
data class PcapdroidCaptureConfig(
    val interface: String = "any",
    val filter: String = "",
    val snaplen: Int = 65535,
    val promiscuous: Boolean = true,
    val outputFormat: OutputFormat = OutputFormat.PCAPNG,
    val outputPath: String = "/storage/emulated/0/Documents/Verdroid/Output/captures/"
)

@Serializable
enum class OutputFormat {
    PCAP,
    PCAPNG,
    JSON
}

@Serializable
data class PcapdroidCaptureResult(
    val success: Boolean,
    val filePath: String?,
    val packetsCaptured: Long,
    val bytesCaptured: Long,
    val durationMs: Long,
    val error: String?
)

@Serializable
data class IntegrationConfig(
    val shizuku: ShizukuConfig = ShizukuConfig(),
    val termux: TermuxConfig = TermuxConfig(),
    val pcapdroid: PcapdroidConfig = PcapdroidConfig()
)

@Serializable
data class ShizukuConfig(
    val autoStart: Boolean = false,
    val requirePermission: Boolean = true,
    val minApiLevel: Int = 13,
    val allowedCommands: List<String> = listOf("ls", "cat", "grep", "ps", "netstat", "ss", "iptables")
)

@Serializable
data class TermuxConfig(
    val autoStart: Boolean = false,
    val homePath: String = "/data/data/com.termux/files/home",
    val allowedCommands: List<String> = listOf(
        "bash", "sh", "python", "python3", "node", "npm",
        "git", "curl", "wget", "jq", "awk", "sed",
        "ffmpeg", "magick", "yt-dlp", "aria2c"
    ),
    val allowedPaths: List<String> = listOf(
        "/data/data/com.termux/files/home",
        "/storage/emulated/0/Documents/Verdroid"
    )
)

@Serializable
data class PcapdroidConfig(
    val autoStartCapture: Boolean = false,
    val defaultInterface: String = "any",
    val defaultFilter: String = "",
    val maxCaptureSizeMb: Int = 100,
    val maxCaptureDurationMinutes: Int = 60,
    val outputDirectory: String = "/storage/emulated/0/Documents/Verdroid/Output/captures/"
)