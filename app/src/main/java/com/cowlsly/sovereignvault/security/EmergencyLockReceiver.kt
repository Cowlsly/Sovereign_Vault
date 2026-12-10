package com.cowlsly.sovereignvault.security

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.cowlsly.sovereignvault.util.AppLogger
import javax.inject.Inject

/**
 * Emergency Lock Receiver
 * 
 * Handles emergency lock broadcasts from:
 * - User-triggered emergency lock (settings, widget, shortcut)
 * - Boot completed (re-apply lock if it was active)
 * - Remote wipe command (future)
 * - Watchdog timeout (future)
 * 
 * Default is non-destructive lock (reversible flag). Destructive wipe is opt-in via extra.
 */
class EmergencyLockReceiver : BroadcastReceiver() {

    private val TAG = "EmergencyLockReceiver"

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        AppLogger.info(TAG, "Received broadcast: $action")
        
        when (action) {
            "com.cowlsly.sovereignvault.EMERGENCY_LOCK" -> {
                handleEmergencyLock(context, intent)
            }
            "android.intent.action.BOOT_COMPLETED" -> {
                handleBootCompleted(context)
            }
            else -> {
                AppLogger.warn(TAG, "Unknown action: $action")
            }
        }
    }

    private fun handleEmergencyLock(context: Context, intent: Intent) {
        val reason = intent.getStringExtra("reason") ?: "user_requested"
        val destructive = intent.getBooleanExtra("destructive", false)
        val immediate = intent.getBooleanExtra("immediate", true)
        
        AppLogger.warn(TAG, "EMERGENCY LOCK TRIGGERED: $reason (destructive=$destructive)")
        
        // Get KeyManager instance and trigger emergency lock
        // Note: In a real implementation, we'd get this from Hilt/DI
        // For now, we'll use a static accessor or start a service
        val keyManager = KeyManager.getInstance(context)
        val success = keyManager.emergencyLock(destructive = destructive)
        
        if (success) {
            AppLogger.warn(TAG, "Emergency lock applied successfully")
            
            // Show notification to user
            showEmergencyLockNotification(context, reason, destructive)
            
            // Stop MCP Bridge Service
            val stopIntent = Intent(context, com.cowlsly.sovereignvault.mcp.McpBridgeService::class.java)
            context.stopService(stopIntent)
            
            // Cancel all WorkManager jobs
            androidx.work.WorkManager.getInstance(context).cancelAllWork()
        } else {
            AppLogger.error(TAG, "Emergency lock failed!")
        }
    }

    private fun handleBootCompleted(context: Context) {
        AppLogger.info(TAG, "Boot completed - checking emergency lock state")
        
        val keyManager = KeyManager.getInstance(context)
        if (keyManager.isEmergencyLocked()) {
            AppLogger.warn(TAG, "Emergency lock was active, re-applying")
            
            // Re-apply lock (non-destructive by default)
            keyManager.emergencyLock(destructive = false)
            
            // Show persistent notification
            showEmergencyLockNotification(context, "boot_reapply", false)
        }
        
        // Reschedule sync work
        val syncScheduler = com.cowlsly.sovereignvault.sync.SyncScheduler(context)
        syncScheduler.scheduleAllPeriodicWork()
    }

    private fun showEmergencyLockNotification(context: Context, reason: String, destructive: Boolean) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        
        // Create notification channel for Android O+
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                "emergency_lock",
                "Emergency Lock",
                android.app.NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for emergency vault lock events"
                enableVibration(true)
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
        
        val body = if (destructive) {
            "Vault locked: $reason. All credentials destroyed. Biometric unlock required."
        } else {
            "Vault locked: $reason. Access blocked (keys preserved). Unlock to restore."
        }
        
        val notification = androidx.core.app.NotificationCompat.Builder(context, "emergency_lock")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("Sovereign Vault: EMERGENCY LOCK ACTIVE")
            .setContentText(body)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_MAX)
            .setCategory(androidx.core.app.NotificationCompat.CATEGORY_ALARM)
            .setVisibility(androidx.core.app.NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .build()
        
        notificationManager.notify(9999, notification)
    }
}