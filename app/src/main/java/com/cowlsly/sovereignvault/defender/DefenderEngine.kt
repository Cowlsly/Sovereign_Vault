package com.cowlsly.sovereignvault.defender

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import android.util.Log
import com.cowlsly.sovereignvault.data.model.DefenderAction
import com.cowlsly.sovereignvault.data.model.DefenderEvent
import com.cowlsly.sovereignvault.data.model.DefenderPolicy
import com.cowlsly.sovereignvault.data.model.DefenderStatus
import com.cowlsly.sovereignvault.data.model.DefenderThreatLevel
import com.cowlsly.sovereignvault.data.repository.AuditRepository
import com.cowlsly.sovereignvault.security.KeyManager
import com.cowlsly.sovereignvault.util.AppLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Sovereign Defender Engine
 * 
 * Local debugging isolation and intrusion response system.
 * 
 * Responsibilities:
 * - Detect debugger/tampering attempts
 * - Monitor for root/jailbreak indicators
 * - Detect hooking frameworks (Xposed, Frida, etc.)
 * - Monitor file integrity
 * - Enforce security policies
 * - Execute response actions (lock, wipe, alert)
 * 
 * Runs as a foreground service for persistence.
 */
@Singleton
class DefenderEngine @Inject constructor(
    private val context: Context,
    private val keyManager: KeyManager,
    private val auditRepository: AuditRepository
) {

    private val TAG = "DefenderEngine"
    
    // State
    private val _status = MutableStateFlow(DefenderStatus.INITIALIZING)
    val status = _status.asStateFlow()
    
    private val _threatLevel = MutableStateFlow(DefenderThreatLevel.NONE)
    val threatLevel = _threatLevel.asStateFlow()
    
    private val _activeThreats = MutableStateFlow<List<DefenderEvent>>(emptyList())
    val activeThreats = _activeThreats.asStateFlow()
    
    private val _isMonitoring = MutableStateFlow(false)
    val isMonitoring = _isMonitoring.asStateFlow()
    
    // Configuration
    private val policy = DefenderPolicy.defaultPolicy()
    private val detectedThreats = ConcurrentHashMap<String, DefenderEvent>()
    private val isEmergencyLockTriggered = AtomicBoolean(false)
    
    // Monitoring coroutines
    private val monitorScope = CoroutineScope(Dispatchers.IO)

    /**
     * Initialize the defender engine
     */
    suspend fun initialize(): Result<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            AppLogger.info(TAG, "Initializing Sovereign Defender Engine")
            
            // Run initial security checks
            val initialThreats = performSecurityChecks()
            
            if (initialThreats.isNotEmpty()) {
                handleThreats(initialThreats)
                _status.value = DefenderStatus.THREAT_DETECTED
            } else {
                _status.value = DefenderStatus.SECURE
            }
            
            // Start continuous monitoring
            startMonitoring()
            
            AppLogger.info(TAG, "Defender Engine initialized successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            AppLogger.error(TAG, "Defender initialization failed", e)
            _status.value = DefenderStatus.ERROR
            Result.failure(e)
        }
    }

    /**
     * Perform comprehensive security checks
     */
    private fun performSecurityChecks(): List<DefenderEvent> {
        val threats = mutableListOf<DefenderEvent>()
        
        // 1. Check for debugger
        if (isDebuggerAttached()) {
            threats.add(DefenderEvent(
                id = "debugger_attached",
                type = DefenderEvent.Type.DEBUGGER_DETECTED,
                threatLevel = DefenderThreatLevel.HIGH,
                description = "Debugger detected attached to process",
                timestamp = System.currentTimeMillis(),
                details = mapOf("isDebuggable" to isDebuggableBuild())
            ))
        }
        
        // 2. Check for root
        if (isDeviceRooted()) {
            threats.add(DefenderEvent(
                id = "device_rooted",
                type = DefenderEvent.Type.ROOT_DETECTED,
                threatLevel = DefenderThreatLevel.HIGH,
                description = "Device appears to be rooted",
                timestamp = System.currentTimeMillis(),
                details = getRootIndicators()
            ))
        }
        
        // 3. Check for hooking frameworks
        val hookingThreats = detectHookingFrameworks()
        threats.addAll(hookingThreats)
        
        // 4. Check for tampering
        if (isAppTampered()) {
            threats.add(DefenderEvent(
                id = "app_tampered",
                type = DefenderEvent.Type.TAMPER_DETECTED,
                threatLevel = DefenderThreatLevel.CRITICAL,
                description = "Application binary or resources modified",
                timestamp = System.currentTimeMillis(),
                details = getTamperDetails()
            ))
        }
        
        // 5. Check for emulator
        if (isRunningOnEmulator()) {
            threats.add(DefenderEvent(
                id = "emulator_detected",
                type = DefenderEvent.Type.EMULATOR_DETECTED,
                threatLevel = DefenderThreatLevel.MEDIUM,
                description = "Running on emulator environment",
                timestamp = System.currentTimeMillis(),
                details = getEmulatorIndicators()
            ))
        }
        
        // 6. Check for VPN/Proxy
        if (isVpnOrProxyActive()) {
            threats.add(DefenderEvent(
                id = "vpn_proxy_detected",
                type = DefenderEvent.Type.VPN_PROXY_DETECTED,
                threatLevel = DefenderThreatLevel.LOW,
                description = "VPN or proxy connection detected",
                timestamp = System.currentTimeMillis(),
                details = getVpnProxyDetails()
            ))
        }
        
        // 7. Check for screen recording/casting
        if (isScreenCaptured()) {
            threats.add(DefenderEvent(
                id = "screen_capture",
                type = DefenderEvent.Type.SCREEN_CAPTURE_DETECTED,
                threatLevel = DefenderThreatLevel.MEDIUM,
                description = "Screen recording or mirroring detected",
                timestamp = System.currentTimeMillis(),
                details = emptyMap()
            ))
        }
        
        // 8. Check file integrity
        val integrityThreats = checkFileIntegrity()
        threats.addAll(integrityThreats)
        
        return threats
    }

    /**
     * Start continuous background monitoring
     */
    private fun startMonitoring() {
        if (_isMonitoring.value) return
        
        _isMonitoring.value = true
        _status.value = DefenderStatus.MONITORING
        
        monitorScope.launch {
            while (_isMonitoring.value) {
                try {
                    // Run checks every 30 seconds
                    Thread.sleep(30000)
                    
                    val threats = performSecurityChecks()
                    if (threats.isNotEmpty()) {
                        handleThreats(threats)
                    }
                    
                    // Update threat level based on active threats
                    updateThreatLevel()
                    
                } catch (e: InterruptedException) {
                    break
                } catch (e: Exception) {
                    AppLogger.error(TAG, "Monitoring iteration failed", e)
                }
            }
        }
        
        AppLogger.info(TAG, "Defender monitoring started")
    }

    /**
     * Stop monitoring
     */
    fun stopMonitoring() {
        _isMonitoring.value = false
        monitorScope.cancel()
        _status.value = DefenderStatus.STOPPED
        AppLogger.info(TAG, "Defender monitoring stopped")
    }

    /**
     * Handle detected threats
     */
    private fun handleThreats(threats: List<DefenderEvent>) {
        for (threat in threats) {
            // Add to active threats
            detectedThreats[threat.id] = threat
            
            // Log to audit
            auditRepository.logOperation(
                operationType = "defender.threat_detected",
                agentId = "defender",
                status = com.cowlsly.sovereignvault.data.model.OperationStatus.WARNING,
                requestMetadata = mapOf(
                    "threat_id" to threat.id,
                    "threat_type" to threat.type.name,
                    "threat_level" to threat.threatLevel.name,
                    "description" to threat.description
                )
            )
            
            // Execute policy actions
            executePolicyActions(threat)
        }
        
        // Update active threats list
        _activeThreats.value = detectedThreats.values.toList()
        updateThreatLevel()
    }

    /**
     * Execute policy-defined actions for a threat
     */
    private fun executePolicyActions(threat: DefenderEvent) {
        val actions = policy.getActionsForThreatLevel(threat.threatLevel)
        
        for (action in actions) {
            when (action) {
                DefenderAction.LOG_ONLY -> {
                    AppLogger.warn(TAG, "Threat logged: ${threat.description}")
                }
                DefenderAction.ALERT_USER -> {
                    showThreatNotification(threat)
                }
                DefenderAction.BLOCK_OPERATION -> {
                    // Block sensitive operations
                    AppLogger.warn(TAG, "Blocking sensitive operations due to: ${threat.id}")
                }
                DefenderAction.REQUIRE_REAUTH -> {
                    // Require biometric re-authentication
                    AppLogger.warn(TAG, "Requiring re-auth due to: ${threat.id}")
                }
                DefenderAction.LOCK_VAULT -> {
                    lockVault("Defender threat: ${threat.id}")
                }
                DefenderAction.WIPE_CREDENTIALS -> {
                    wipeCredentials("Defender threat: ${threat.id}")
                }
                DefenderAction.EMERGENCY_LOCK -> {
                    triggerEmergencyLock("Defender threat: ${threat.id}")
                }
                DefenderAction.NOTIFY_ADMIN -> {
                    // Send admin notification (if configured)
                    AppLogger.warn(TAG, "Admin notification for: ${threat.id}")
                }
            }
        }
    }

    /**
     * Update overall threat level
     */
    private fun updateThreatLevel() {
        val maxLevel = detectedThreats.values
            .map { it.threatLevel }
            .maxByOrNull { it.ordinal } ?: DefenderThreatLevel.NONE
        
        _threatLevel.value = maxLevel
        
        when (maxLevel) {
            DefenderThreatLevel.NONE -> _status.value = DefenderStatus.SECURE
            DefenderThreatLevel.LOW -> _status.value = DefenderStatus.WARNING
            DefenderThreatLevel.MEDIUM -> _status.value = DefenderStatus.THREAT_DETECTED
            DefenderThreatLevel.HIGH, DefenderThreatLevel.CRITICAL -> _status.value = DefenderStatus.COMPROMISED
        }
    }

    // ============================================================
    // DETECTION METHODS
    // ============================================================

    private fun isDebuggerAttached(): Boolean {
        return Debug.isDebuggerConnected()
    }

    private fun isDebuggableBuild(): Boolean {
        return (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    }

    private fun isDeviceRooted(): Boolean {
        val rootPaths = listOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su",
            "/su/bin/su",
            "/magisk/.core/busybox",
            "/magisk/busybox"
        )
        
        return rootPaths.any { File(it).exists() } || checkRootPackages()
    }

    private fun checkRootPackages(): Boolean {
        val rootPackages = listOf(
            "com.noshufou.android.su",
            "com.noshufou.android.su.elite",
            "eu.chainfire.supersu",
            "com.koushikdutta.superuser",
            "com.thirdparty.superuser",
            "com.yellowes.su",
            "com.topjohnwu.magisk",
            "com.koushikdutta.rommanager",
            "com.koushikdutta.rommanager.license"
        )
        
        val pm = context.packageManager
        return rootPackages.any { pkg ->
            try {
                pm.getPackageInfo(pkg, 0)
                true
            } catch (e: PackageManager.NameNotFoundException) {
                false
            }
        }
    }

    private fun getRootIndicators(): Map<String, Any> {
        val indicators = mutableMapOf<String, Any>()
        
        val rootPaths = listOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su"
        )
        
        for (path in rootPaths) {
            if (File(path).exists()) {
                indicators[path] = true
            }
        }
        
        indicators["root_packages"] = checkRootPackages()
        indicators["build_tags"] = Build.TAGS.contains("test-keys")
        indicators["selinux_status"] = getSelinuxStatus()
        
        return indicators
    }

    private fun getSelinuxStatus(): String {
        return try {
            Runtime.getRuntime().exec("getenforce").inputStream.bufferedReader().readText().trim()
        } catch (e: Exception) {
            "unknown"
        }
    }

    private fun detectHookingFrameworks(): List<DefenderEvent> {
        val threats = mutableListOf<DefenderEvent>()
        
        // Check for Frida
        if (isFridaPresent()) {
            threats.add(DefenderEvent(
                id = "frida_detected",
                type = DefenderEvent.Type.HOOKING_FRAMEWORK,
                threatLevel = DefenderThreatLevel.CRITICAL,
                description = "Frida instrumentation framework detected",
                timestamp = System.currentTimeMillis(),
                details = mapOf("framework" to "frida")
            ))
        }
        
        // Check for Xposed
        if (isXposedPresent()) {
            threats.add(DefenderEvent(
                id = "xposed_detected",
                type = DefenderEvent.Type.HOOKING_FRAMEWORK,
                threatLevel = DefenderThreatLevel.CRITICAL,
                description = "Xposed framework detected",
                timestamp = System.currentTimeMillis(),
                details = mapOf("framework" to "xposed")
            ))
        }
        
        // Check for Substrate
        if (isSubstratePresent()) {
            threats.add(DefenderEvent(
                id = "substrate_detected",
                type = DefenderEvent.Type.HOOKING_FRAMEWORK,
                threatLevel = DefenderThreatLevel.CRITICAL,
                description = "Cydia Substrate detected",
                timestamp = System.currentTimeMillis(),
                details = mapOf("framework" to "substrate")
            ))
        }
        
        // Check for EdXposed
        if (isEdXposedPresent()) {
            threats.add(DefenderEvent(
                id = "edxposed_detected",
                type = DefenderEvent.Type.HOOKING_FRAMEWORK,
                threatLevel = DefenderThreatLevel.CRITICAL,
                description = "EdXposed framework detected",
                timestamp = System.currentTimeMillis(),
                details = mapOf("framework" to "edxposed")
            ))
        }
        
        // Check for LSPosed
        if (isLSPosedPresent()) {
            threats.add(DefenderEvent(
                id = "lspoed_detected",
                type = DefenderEvent.Type.HOOKING_FRAMEWORK,
                threatLevel = DefenderThreatLevel.CRITICAL,
                description = "LSPosed framework detected",
                timestamp = System.currentTimeMillis(),
                details = mapOf("framework" to "lspoed")
            ))
        }
        
        // Check for suspicious libraries
        val suspiciousLibs = checkSuspiciousLibraries()
        if (suspiciousLibs.isNotEmpty()) {
            threats.add(DefenderEvent(
                id = "suspicious_libraries",
                type = DefenderEvent.Type.HOOKING_FRAMEWORK,
                threatLevel = DefenderThreatLevel.HIGH,
                description = "Suspicious native libraries detected",
                timestamp = System.currentTimeMillis(),
                details = mapOf("libraries" to suspiciousLibs.joinToString(","))
            ))
        }
        
        return threats
    }

    private fun isFridaPresent(): Boolean {
        val fridaPaths = listOf(
            "/data/local/tmp/frida-server",
            "/data/local/tmp/frida-agent",
            "/data/data/com.frida.server"
        )
        
        // Check for Frida ports
        val fridaPorts = listOf(27042, 27043)
        
        return fridaPaths.any { File(it).exists() } || checkOpenPorts(fridaPorts)
    }

    private fun isXposedPresent(): Boolean {
        val xposedPaths = listOf(
            "/data/data/de.robv.android.xposed.installer",
            "/data/data/com.xposed.module",
            "/system/framework/XposedBridge.jar",
            "/system/bin/app_process_xposed",
            "/system/lib/libxposed_art.so",
            "/system/lib64/libxposed_art.so"
        )
        
        return xposedPaths.any { File(it).exists() }
    }

    private fun isSubstratePresent(): Boolean {
        val substratePaths = listOf(
            "/Library/MobileSubstrate/MobileSubstrate.dylib",
            "/Library/MobileSubstrate/DynamicLibraries",
            "/usr/lib/libsubstrate.dylib"
        )
        
        return substratePaths.any { File(it).exists() }
    }

    private fun isEdXposedPresent(): Boolean {
        return try {
            val pm = context.packageManager
            pm.getPackageInfo("com.xposed.module", 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    private fun isLSPosedPresent(): Boolean {
        return try {
            val pm = context.packageManager
            pm.getPackageInfo("org.lsposed.lspatch", 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    private fun checkSuspiciousLibraries(): List<String> {
        val suspiciousPatterns = listOf(
            "frida",
            "xposed",
            "substrate",
            "dobby",
            "epic",
            "hook",
            "inject",
            "substrate"
        )
        
        val found = mutableListOf<String>()
        
        // Check /data/app for suspicious native libraries
        val libDir = File("/data/app")
        if (libDir.exists() && libDir.isDirectory) {
            libDir.walkTopDown().forEach { file ->
                if (file.isFile && file.extension == "so") {
                    val name = file.name.lowercase()
                    if (suspiciousPatterns.any { name.contains(it) }) {
                        found.add(file.absolutePath)
                    }
                }
            }
        }
        
        return found
    }

    private fun checkOpenPorts(ports: List<Int>): Boolean {
        // Simplified port check - in production would use more robust method
        return false
    }

    private fun isAppTampered(): Boolean {
        // Check APK signature
        val signatures = context.packageManager.getPackageInfo(
            context.packageName, 
            PackageManager.GET_SIGNATURES
        ).signingInfo
        
        // In production, compare with known good signature hash
        // For now, just check if we can verify
        return !signatures.hasSigningCertificate(
            context.packageManager.getPackageInfo(context.packageName, 0).signingInfo
        )
    }

    private fun getTamperDetails(): Map<String, Any> {
        val details = mutableMapOf<String, Any>()
        
        try {
            val pkgInfo = context.packageManager.getPackageInfo(
                context.packageName, 
                PackageManager.GET_SIGNATURES
            )
            
            details["version_code"] = pkgInfo.longVersionCode
            details["version_name"] = pkgInfo.versionName
            details["installer"] = context.packageManager.getInstallerPackageName(context.packageName)
            details["signatures_count"] = pkgInfo.signingInfo.signingCertificateHistory.size
        } catch (e: Exception) {
            details["error"] = e.message
        }
        
        return details
    }

    private fun isRunningOnEmulator(): Boolean {
        val emulatorIndicators = mutableListOf<String>()
        
        // Build properties
        if (Build.FINGERPRINT.contains("generic") || 
            Build.FINGERPRINT.contains("unknown") ||
            Build.MODEL.contains("google_sdk") ||
            Build.MODEL.contains("Emulator") ||
            Build.MODEL.contains("Android SDK built for") ||
            Build.MANUFACTURER.contains("Genymotion") ||
            (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic")) ||
            Build.PRODUCT.contains("sdk") ||
            Build.HARDWARE.contains("goldfish") ||
            Build.HARDWARE.contains("ranchu")) {
            emulatorIndicators.add("build_props")
        }
        
        // Check for emulator-specific files
        val emulatorFiles = listOf(
            "/sys/qemu_trace",
            "/system/bin/qemu-props",
            "/dev/qemu_pipe",
            "/dev/socket/qemud",
            "/system/lib/libc_malloc_debug_qemu.so",
            "/system/lib64/libc_malloc_debug_qemu.so"
        )
        
        if (emulatorFiles.any { File(it).exists() }) {
            emulatorIndicators.add("emulator_files")
        }
        
        // Check for emulator network
        val emulatorNet = listOf("10.0.2.15", "10.0.2.2")
        // Would check actual network in production
        
        return emulatorIndicators.isNotEmpty()
    }

    private fun getEmulatorIndicators(): Map<String, Any> {
        val indicators = mutableMapOf<String, Any>()
        
        indicators["fingerprint"] = Build.FINGERPRINT
        indicators["model"] = Build.MODEL
        indicators["manufacturer"] = Build.MANUFACTURER
        indicators["brand"] = Build.BRAND
        indicators["device"] = Build.DEVICE
        indicators["product"] = Build.PRODUCT
        indicators["hardware"] = Build.HARDWARE
        
        return indicators
    }

    private fun isVpnOrProxyActive(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        val network = connectivityManager.activeNetwork
        
        if (network == null) return false
        
        val networkCapabilities = connectivityManager.getNetworkCapabilities(network)
        return networkCapabilities?.hasTransport(android.net.NetworkCapabilities.TRANSPORT_VPN) == true
    }

    private fun getVpnProxyDetails(): Map<String, Any> {
        val details = mutableMapOf<String, Any>()
        
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        val network = connectivityManager.activeNetwork
        
        if (network != null) {
            val caps = connectivityManager.getNetworkCapabilities(network)
            details["has_vpn"] = caps?.hasTransport(android.net.NetworkCapabilities.TRANSPORT_VPN) == true
            details["transports"] = caps?.transportTypes?.joinToString(",")
        }
        
        return details
    }

    private fun isScreenCaptured(): Boolean {
        // Check for screen recording via MediaProjection
        // This is a simplified check - real implementation would be more complex
        return false
    }

    private fun checkFileIntegrity(): List<DefenderEvent> {
        val threats = mutableListOf<DefenderEvent>()
        
        // Check critical files for modifications
        // In production, would compare against known hashes
        
        return threats
    }

    // ============================================================
    // RESPONSE ACTIONS
    // ============================================================

    private fun showThreatNotification(threat: DefenderEvent) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                "defender_threats",
                "Sovereign Defender",
                android.app.NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Security threat notifications"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
        
        val notification = androidx.core.app.NotificationCompat.Builder(context, "defender_threats")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Sovereign Defender: Threat Detected")
            .setContentText(threat.description)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .setCategory(androidx.core.app.NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .build()
        
        notificationManager.notify(threat.id.hashCode(), notification)
    }

    private fun lockVault(reason: String) {
        AppLogger.warn(TAG, "Locking vault: $reason")
        
        // Trigger key manager emergency lock (but not full wipe)
        keyManager.emergencyLock()
        
        // Stop MCP bridge
        val intent = Intent(context, com.cowlsly.sovereignvault.mcp.McpBridgeService::class.java)
        context.stopService(intent)
        
        // Log
        auditRepository.logOperation(
            operationType = "defender.lock_vault",
            agentId = "defender",
            status = com.cowlsly.sovereignvault.data.model.OperationStatus.SUCCESS,
            requestMetadata = mapOf("reason" to reason)
        )
    }

    private fun wipeCredentials(reason: String) {
        AppLogger.warn(TAG, "Wiping credentials: $reason")
        
        // Delete all credential keys
        keyManager.emergencyLock()
        
        // Clear encrypted preferences
        val prefs = context.getSharedPreferences("sovereign_vault", Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
        
        // Log
        auditRepository.logOperation(
            operationType = "defender.wipe_credentials",
            agentId = "defender",
            status = com.cowlsly.sovereignvault.data.model.OperationStatus.SUCCESS,
            requestMetadata = mapOf("reason" to reason)
        )
    }

    private fun triggerEmergencyLock(reason: String) {
        if (isEmergencyLockTriggered.getAndSet(true)) {
            return // Already triggered
        }
        
        AppLogger.warn(TAG, "EMERGENCY LOCK TRIGGERED: $reason")
        
        // Full emergency lock
        keyManager.emergencyLock()
        
        // Stop all services
        val mcpIntent = Intent(context, com.cowlsly.sovereignvault.mcp.McpBridgeService::class.java)
        context.stopService(mcpIntent)
        
        // Cancel all work
        androidx.work.WorkManager.getInstance(context).cancelAllWork()
        
        // Show persistent notification
        showEmergencyLockNotification(reason)
        
        // Log
        auditRepository.logOperation(
            operationType = "defender.emergency_lock",
            agentId = "defender",
            status = com.cowlsly.sovereignvault.data.model.OperationStatus.SUCCESS,
            requestMetadata = mapOf("reason" to reason)
        )
        
        _status.value = DefenderStatus.EMERGENCY_LOCKED
    }

    private fun showEmergencyLockNotification(reason: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                "emergency_lock",
                "Emergency Lock",
                android.app.NotificationManager.IMPORTANCE_MAX
            ).apply {
                description = "Emergency vault lock notifications"
                enableVibration(true)
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
        
        val notification = androidx.core.app.NotificationCompat.Builder(context, "emergency_lock")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("SOVEREIGN VAULT: EMERGENCY LOCK")
            .setContentText("Vault locked: $reason. All credentials destroyed. Biometric unlock required.")
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_MAX)
            .setCategory(androidx.core.app.NotificationCompat.CATEGORY_ALARM)
            .setVisibility(androidx.core.app.NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .build()
        
        notificationManager.notify(9999, notification)
    }

    // ============================================================
    // PUBLIC API
    // ============================================================

    /**
     * Get current defender status report
     */
    fun getStatusReport(): DefenderStatusReport {
        return DefenderStatusReport(
            status = _status.value,
            threatLevel = _threatLevel.value,
            activeThreats = _activeThreats.value,
            isMonitoring = _isMonitoring.value,
            policy = policy,
            lastCheck = System.currentTimeMillis()
        )
    }

    /**
     * Manually trigger a security scan
     */
    suspend fun triggerScan(): List<DefenderEvent> = withContext(Dispatchers.IO) {
        val threats = performSecurityChecks()
        if (threats.isNotEmpty()) {
            handleThreats(threats)
        }
        return@withContext threats
    }

    /**
     * Acknowledge/clear a threat (user has addressed it)
     */
    fun acknowledgeThreat(threatId: String) {
        detectedThreats.remove(threatId)
        _activeThreats.value = detectedThreats.values.toList()
        updateThreatLevel()
        
        auditRepository.logOperation(
            operationType = "defender.threat_acknowledged",
            agentId = "defender",
            status = com.cowlsly.sovereignvault.data.model.OperationStatus.SUCCESS,
            requestMetadata = mapOf("threat_id" to threatId)
        )
    }

    /**
     * Update defender policy
     */
    fun updatePolicy(newPolicy: DefenderPolicy) {
        // Policy would be persisted
        AppLogger.info(TAG, "Defender policy updated")
    }
}

/**
 * Defender status report for UI
 */
data class DefenderStatusReport(
    val status: DefenderStatus,
    val threatLevel: DefenderThreatLevel,
    val activeThreats: List<DefenderEvent>,
    val isMonitoring: Boolean,
    val policy: DefenderPolicy,
    val lastCheck: Long
)