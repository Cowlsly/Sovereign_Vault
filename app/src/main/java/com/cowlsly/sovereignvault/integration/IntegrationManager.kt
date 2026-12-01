package com.cowlsly.sovereignvault.integration

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.util.Log
import com.cowlsly.sovereignvault.data.model.IntegrationStatus
import com.cowlsly.sovereignvault.data.model.IntegrationType
import com.cowlsly.sovereignvault.data.model.IntegrationVerificationResult
import com.cowlsly.sovereignvault.data.model.ShizukuStatus
import com.cowlsly.sovereignvault.data.model.TermuxStatus
import com.cowlsly.sovereignvault.data.model.PcapdroidStatus
import com.cowlsly.sovereignvault.data.repository.AuditRepository
import com.cowlsly.sovereignvault.util.AppLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Integration Manager
 * 
 * Manages verification and integration with:
 * - Shizuku (ADB/root shell access)
 * - Termux (Linux environment)
 * - PCAPdroid (Network capture)
 * 
 * Verifies installations, versions, permissions, and provides
 * launch intents for each tool.
 */
@Singleton
class IntegrationManager @Inject constructor(
    private val context: Context,
    private val auditRepository: AuditRepository
) {

    private val TAG = "IntegrationManager"
    
    // Package names
    private val SHIZUKU_PACKAGE = "moe.shizuku.client"
    private val TERMUX_PACKAGE = "com.termux"
    private val PCAPDROID_PACKAGE = "com.pcapdroid"
    private val TERMUX_API_PACKAGE = "com.termux.api"
    private val TERMUX_BOOT_PACKAGE = "com.termux.boot"
    
    // Minimum versions
    private val MIN_SHIZUKU_VERSION = 13 // Shizuku API 13+
    private val MIN_TERMUX_VERSION = 200 // Termux 0.118+ (API 200+)
    private val MIN_PCAPDROID_VERSION = 200 // PCAPdroid 1.7+
    
    // State
    private val _shizukuStatus = MutableStateFlow<ShizukuStatus>(ShizukuStatus.UNKNOWN)
    val shizukuStatus = _shizukuStatus.asStateFlow()
    
    private val _termuxStatus = MutableStateFlow<TermuxStatus>(TermuxStatus.UNKNOWN)
    val termuxStatus = _termuxStatus.asStateFlow()
    
    private val _pcapdroidStatus = MutableStateFlow<PcapdroidStatus>(PcapdroidStatus.UNKNOWN)
    val pcapdroidStatus = _pcapdroidStatus.asStateFlow()
    
    private val _lastVerification = MutableStateFlow<Long>(0)
    val lastVerification = _lastVerification.asStateFlow()
    
    private val _isVerifying = MutableStateFlow(false)
    val isVerifying = _isVerifying.asStateFlow()

    /**
     * Verify all integrations
     */
    suspend fun verifyAllIntegrations(): IntegrationVerificationResult = withContext(Dispatchers.IO) {
        _isVerifying.value = true
        
        return@withContext try {
            val shizuku = verifyShizuku()
            val termux = verifyTermux()
            val pcapdroid = verifyPcapdroid()
            
            _shizukuStatus.value = shizuku
            _termuxStatus.value = termux
            _pcapdroidStatus.value = pcapdroid
            _lastVerification.value = System.currentTimeMillis()
            
            val result = IntegrationVerificationResult(
                shizuku = shizuku,
                termux = termux,
                pcapdroid = pcapdroid,
                timestamp = System.currentTimeMillis()
            )
            
            // Log audit
            auditRepository.logOperation(
                operationType = "integration.verify_all",
                agentId = "system",
                status = com.cowlsly.sovereignvault.data.model.OperationStatus.SUCCESS,
                requestMetadata = mapOf(
                    "shizuku" to shizuku.status.name,
                    "termux" to termux.status.name,
                    "pcapdroid" to pcapdroid.status.name
                )
            )
            
            result
        } catch (e: Exception) {
            AppLogger.error(TAG, "Integration verification failed", e)
            throw e
        } finally {
            _isVerifying.value = false
        }
    }

    /**
     * Verify Shizuku installation and status
     */
    private fun verifyShizuku(): ShizukuStatus {
        return try {
            val pm = context.packageManager
            
            // Check if installed
            val pkgInfo: PackageInfo = pm.getPackageInfo(SHIZUKU_PACKAGE, 0)
            
            // Check version
            val versionCode = pkgInfo.longVersionCode
            if (versionCode < MIN_SHIZUKU_VERSION) {
                return ShizukuStatus.OUTDATED
            }
            
            // Check if Shizuku service is running
            val shizukuRunning = isShizukuServiceRunning()
            
            // Check API level
            val apiLevel = getShizukuApiLevel()
            
            // Check if we have permission
            val hasPermission = checkShizukuPermission()
            
            return if (shizukuRunning && hasPermission) {
                ShizukuStatus(
                    status = IntegrationStatus.VERIFIED,
                    versionCode = versionCode,
                    versionName = pkgInfo.versionName,
                    apiLevel = apiLevel,
                    isRunning = true,
                    hasPermission = true,
                    details = "Shizuku verified and running"
                )
            } else if (shizukuRunning) {
                ShizukuStatus(
                    status = IntegrationStatus.PERMISSION_DENIED,
                    versionCode = versionCode,
                    versionName = pkgInfo.versionName,
                    apiLevel = apiLevel,
                    isRunning = true,
                    hasPermission = false,
                    details = "Shizuku running but permission not granted"
                )
            } else {
                ShizukuStatus(
                    status = IntegrationStatus.NOT_RUNNING,
                    versionCode = versionCode,
                    versionName = pkgInfo.versionName,
                    apiLevel = apiLevel,
                    isRunning = false,
                    hasPermission = false,
                    details = "Shizuku installed but not running"
                )
            }
        } catch (e: PackageManager.NameNotFoundException) {
            ShizukuStatus(
                status = IntegrationStatus.NOT_INSTALLED,
                versionCode = 0,
                versionName = "",
                apiLevel = 0,
                isRunning = false,
                hasPermission = false,
                details = "Shizuku not installed"
            )
        } catch (e: Exception) {
            ShizukuStatus(
                status = IntegrationStatus.ERROR,
                versionCode = 0,
                versionName = "",
                apiLevel = 0,
                isRunning = false,
                hasPermission = false,
                details = "Error: ${e.message}"
            )
        }
    }

    /**
     * Verify Termux installation and status
     */
    private fun verifyTermux(): TermuxStatus {
        return try {
            val pm = context.packageManager
            
            // Check main Termux app
            val pkgInfo: PackageInfo = pm.getPackageInfo(TERMUX_PACKAGE, 0)
            val versionCode = pkgInfo.longVersionCode
            
            if (versionCode < MIN_TERMUX_VERSION) {
                return TermuxStatus.OUTDATED
            }
            
            // Check Termux:API (optional but recommended)
            val hasApi = isPackageInstalled(TERMUX_API_PACKAGE)
            val apiVersion = if (hasApi) {
                try {
                    pm.getPackageInfo(TERMUX_API_PACKAGE, 0).longVersionCode
                } catch (e: Exception) {
                    0
                }
            } else 0
            
            // Check Termux:Boot (optional)
            val hasBoot = isPackageInstalled(TERMUX_BOOT_PACKAGE)
            
            // Check if Termux is accessible via intent
            val canExecute = canExecuteTermuxCommand()
            
            return TermuxStatus(
                status = if (canExecute) IntegrationStatus.VERIFIED else IntegrationStatus.INSTALLED,
                versionCode = versionCode,
                versionName = pkgInfo.versionName,
                hasApi = hasApi,
                apiVersion = apiVersion,
                hasBoot = hasBoot,
                canExecute = canExecute,
                homePath = getTermuxHomePath(),
                details = if (canExecute) "Termux verified and executable" else "Termux installed but not accessible"
            )
        } catch (e: PackageManager.NameNotFoundException) {
            TermuxStatus(
                status = IntegrationStatus.NOT_INSTALLED,
                versionCode = 0,
                versionName = "",
                hasApi = false,
                apiVersion = 0,
                hasBoot = false,
                canExecute = false,
                homePath = "",
                details = "Termux not installed"
            )
        } catch (e: Exception) {
            TermuxStatus(
                status = IntegrationStatus.ERROR,
                versionCode = 0,
                versionName = "",
                hasApi = false,
                apiVersion = 0,
                hasBoot = false,
                canExecute = false,
                homePath = "",
                details = "Error: ${e.message}"
            )
        }
    }

    /**
     * Verify PCAPdroid installation and status
     */
    private fun verifyPcapdroid(): PcapdroidStatus {
        return try {
            val pm = context.packageManager
            
            val pkgInfo: PackageInfo = pm.getPackageInfo(PCAPDROID_PACKAGE, 0)
            val versionCode = pkgInfo.longVersionCode
            
            if (versionCode < MIN_PCAPDROID_VERSION) {
                return PcapdroidStatus.OUTDATED
            }
            
            // Check if VPN service is prepared/running
            val vpnPrepared = isPcapdroidVpnPrepared()
            
            // Check if capture is active
            val isCapturing = isPcapdroidCapturing()
            
            return PcapdroidStatus(
                status = if (vpnPrepared) IntegrationStatus.VERIFIED else IntegrationStatus.INSTALLED,
                versionCode = versionCode,
                versionName = pkgInfo.versionName,
                vpnPrepared = vpnPrepared,
                isCapturing = isCapturing,
                details = if (vpnPrepared) "PCAPdroid verified, VPN ready" else "PCAPdroid installed, VPN not prepared"
            )
        } catch (e: PackageManager.NameNotFoundException) {
            PcapdroidStatus(
                status = IntegrationStatus.NOT_INSTALLED,
                versionCode = 0,
                versionName = "",
                vpnPrepared = false,
                isCapturing = false,
                details = "PCAPdroid not installed"
            )
        } catch (e: Exception) {
            PcapdroidStatus(
                status = IntegrationStatus.ERROR,
                versionCode = 0,
                versionName = "",
                vpnPrepared = false,
                isCapturing = false,
                details = "Error: ${e.message}"
            )
        }
    }

    /**
     * Check if Shizuku service is running
     */
    private fun isShizukuServiceRunning(): Boolean {
        try {
            // Try to bind to Shizuku service
            val intent = Intent("moe.shizuku.manager.BIND_SERVICE")
            intent.setPackage(SHIZUKU_PACKAGE)
            val resolveInfo = context.packageManager.resolveService(intent, 0)
            return resolveInfo != null
        } catch (e: Exception) {
            return false
        }
    }

    /**
     * Get Shizuku API level
     */
    private fun getShizukuApiLevel(): Int {
        // This would require binding to Shizuku service
        // For now, return based on version
        return try {
            val pm = context.packageManager
            val pkgInfo = pm.getPackageInfo(SHIZUKU_PACKAGE, 0)
            when {
                pkgInfo.longVersionCode >= 14 -> 14
                pkgInfo.longVersionCode >= 13 -> 13
                pkgInfo.longVersionCode >= 12 -> 12
                else -> 11
            }
        } catch (e: Exception) {
            0
        }
    }

    /**
     * Check if we have Shizuku permission
     */
    private fun checkShizukuPermission(): Boolean {
        // In a real implementation, this would check Shizuku's permission state
        // via the Shizuku API
        return false // Placeholder
    }

    /**
     * Check if a package is installed
     */
    private fun isPackageInstalled(packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    /**
     * Check if we can execute Termux commands
     */
    private fun canExecuteTermuxCommand(): Boolean {
        // Try to resolve Termux command execution intent
        val intent = Intent("com.termux.RUN_COMMAND")
        intent.setPackage(TERMUX_PACKAGE)
        val resolveInfo = context.packageManager.resolveActivity(intent, 0)
        return resolveInfo != null
    }

    /**
     * Get Termux home path
     */
    private fun getTermuxHomePath(): String {
        // Standard Termux home path
        return "/data/data/com.termux/files/home"
    }

    /**
     * Check if PCAPdroid VPN is prepared
     */
    private fun isPcapdroidVpnPrepared(): Boolean {
        // Check if VPN service is authorized
        // This is a simplified check
        return false // Placeholder - would need VPN API check
    }

    /**
     * Check if PCAPdroid is currently capturing
     */
    private fun isPcapdroidCapturing(): Boolean {
        // Check if capture is active
        return false // Placeholder
    }

    // ============================================================
    // LAUNCH INTENTS
    // ============================================================

    /**
     * Get intent to launch Shizuku app
     */
    fun getShizukuLaunchIntent(): Intent? {
        return context.packageManager.getLaunchIntentForPackage(SHIZUKU_PACKAGE)
    }

    /**
     * Get intent to launch Termux app
     */
    fun getTermuxLaunchIntent(): Intent? {
        return context.packageManager.getLaunchIntentForPackage(TERMUX_PACKAGE)
    }

    /**
     * Get intent to launch PCAPdroid app
     */
    fun getPcapdroidLaunchIntent(): Intent? {
        return context.packageManager.getLaunchIntentForPackage(PCAPDROID_PACKAGE)
    }

    /**
     * Get intent to open Shizuku settings (for permission grant)
     */
    fun getShizukuSettingsIntent(): Intent? {
        val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        intent.data = Uri.fromParts("package", SHIZUKU_PACKAGE, null)
        return intent
    }

    /**
     * Get intent to open Termux settings
     */
    fun getTermuxSettingsIntent(): Intent? {
        val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        intent.data = Uri.fromParts("package", TERMUX_PACKAGE, null)
        return intent
    }

    /**
     * Get intent to open PCAPdroid settings
     */
    fun getPcapdroidSettingsIntent(): Intent? {
        val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        intent.data = Uri.fromParts("package", PCAPDROID_PACKAGE, null)
        return intent
    }

    /**
     * Execute a command in Termux
     */
    fun executeTermuxCommand(command: String): Intent? {
        val intent = Intent("com.termux.RUN_COMMAND")
        intent.setPackage(TERMUX_PACKAGE)
        intent.putExtra("com.termux.RUN_COMMAND_PATH", "/data/data/com.termux/files/usr/bin/bash")
        intent.putExtra("com.termux.RUN_COMMAND_ARGUMENTS", arrayOf("-c", command))
        intent.putExtra("com.termux.RUN_COMMAND_WORKDIR", "/data/data/com.termux/files/home")
        return intent
    }

    /**
     * Execute a script in Termux
     */
    fun executeTermuxScript(scriptPath: String, args: Array<String> = emptyArray()): Intent? {
        val intent = Intent("com.termux.RUN_COMMAND")
        intent.setPackage(TERMUX_PACKAGE)
        intent.putExtra("com.termux.RUN_COMMAND_PATH", scriptPath)
        intent.putExtra("com.termux.RUN_COMMAND_ARGUMENTS", args)
        intent.putExtra("com.termux.RUN_COMMAND_WORKDIR", "/data/data/com.termux/files/home")
        return intent
    }

    /**
     * Start PCAPdroid capture
     */
    fun startPcapdroidCapture(): Intent? {
        val intent = Intent("com.pcapdroid.START_CAPTURE")
        intent.setPackage(PCAPDROID_PACKAGE)
        return intent
    }

    /**
     * Stop PCAPdroid capture
     */
    fun stopPcapdroidCapture(): Intent? {
        val intent = Intent("com.pcapdroid.STOP_CAPTURE")
        intent.setPackage(PCAPDROID_PACKAGE)
        return intent
    }

    /**
     * Get overall integration health
     */
    fun getIntegrationHealth(): IntegrationHealth {
        return IntegrationHealth(
            shizuku = _shizukuStatus.value,
            termux = _termuxStatus.value,
            pcapdroid = _pcapdroidStatus.value,
            lastVerification = _lastVerification.value,
            allVerified = _shizukuStatus.value.status == IntegrationStatus.VERIFIED &&
                          _termuxStatus.value.status == IntegrationStatus.VERIFIED &&
                          _pcapdroidStatus.value.status == IntegrationStatus.VERIFIED
        )
    }
}

/**
 * Overall integration health report
 */
data class IntegrationHealth(
    val shizuku: ShizukuStatus,
    val termux: TermuxStatus,
    val pcapdroid: PcapdroidStatus,
    val lastVerification: Long,
    val allVerified: Boolean
)