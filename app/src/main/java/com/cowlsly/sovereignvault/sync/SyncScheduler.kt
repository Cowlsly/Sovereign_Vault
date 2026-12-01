package com.cowlsly.sovereignvault.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import com.cowlsly.sovereignvault.util.AppLogger
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * SyncScheduler - Manages WorkManager scheduling for background sync operations.
 * 
 * Configures periodic and one-time sync workers with appropriate constraints.
 */
@Singleton
class SyncScheduler @Inject constructor(
    private val context: Context
) {

    private val TAG = "SyncScheduler"
    
    // Work tags
    private val PERIODIC_SYNC_TAG = "periodic_sync"
    private val CREDENTIAL_ROTATION_TAG = "credential_rotation"
    private val PROVIDER_HEALTH_TAG = "provider_health"
    private val AUDIT_UPLOAD_TAG = "audit_upload"
    private val EMERGENCY_LOCK_TAG = "emergency_lock_check"

    // Work intervals (in minutes)
    private val PERIODIC_SYNC_INTERVAL_MIN = 15
    private val CREDENTIAL_ROTATION_INTERVAL_HOURS = 6
    private val PROVIDER_HEALTH_INTERVAL_MIN = 30
    private val AUDIT_UPLOAD_INTERVAL_HOURS = 1
    private val EMERGENCY_LOCK_INTERVAL_MIN = 5

    /**
     * Schedule all periodic sync work.
     * Call on app startup and after boot completed.
     */
    fun scheduleAllPeriodicWork() {
        AppLogger.info(TAG, "Scheduling all periodic sync work")
        
        schedulePeriodicSync()
        scheduleCredentialRotation()
        scheduleProviderHealthChecks()
        scheduleAuditUpload()
        scheduleEmergencyLockChecks()
    }

    /**
     * Cancel all scheduled work.
     */
    fun cancelAllWork() {
        AppLogger.info(TAG, "Cancelling all scheduled work")
        WorkManager.getInstance(context).cancelAllWorkByTag(PERIODIC_SYNC_TAG)
        WorkManager.getInstance(context).cancelAllWorkByTag(CREDENTIAL_ROTATION_TAG)
        WorkManager.getInstance(context).cancelAllWorkByTag(PROVIDER_HEALTH_TAG)
        WorkManager.getInstance(context).cancelAllWorkByTag(AUDIT_UPLOAD_TAG)
        WorkManager.getInstance(context).cancelAllWorkByTag(EMERGENCY_LOCK_TAG)
    }

    /**
     * Schedule immediate one-time sync (e.g., after user action).
     */
    fun scheduleImmediateSync(): WorkRequest {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .addTag("immediate_sync")
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 5, TimeUnit.SECONDS)
            .build()
        
        WorkManager.getInstance(context).enqueue(request)
        AppLogger.info(TAG, "Scheduled immediate sync")
        return request
    }

    /**
     * Schedule credential rotation check.
     */
    fun scheduleCredentialRotation(): WorkRequest {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        
        val request = PeriodicWorkRequestBuilder<SyncWorker>(CREDENTIAL_ROTATION_INTERVAL_HOURS, TimeUnit.HOURS)
            .setConstraints(constraints)
            .addTag(CREDENTIAL_ROTATION_TAG)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.MINUTES)
            .build()
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            CREDENTIAL_ROTATION_TAG,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
        AppLogger.info(TAG, "Scheduled credential rotation check every $CREDENTIAL_ROTATION_INTERVAL_HOURS hours")
        return request
    }

    /**
     * Schedule provider health checks.
     */
    fun scheduleProviderHealthChecks(): WorkRequest {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        
        val request = PeriodicWorkRequestBuilder<SyncWorker>(PROVIDER_HEALTH_INTERVAL_MIN, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .addTag(PROVIDER_HEALTH_TAG)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 5, TimeUnit.MINUTES)
            .build()
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PROVIDER_HEALTH_TAG,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
        AppLogger.info(TAG, "Scheduled provider health checks every $PROVIDER_HEALTH_INTERVAL_MIN minutes")
        return request
    }

    /**
     * Schedule audit log upload.
     */
    fun scheduleAuditUpload(): WorkRequest {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        
        val request = PeriodicWorkRequestBuilder<SyncWorker>(AUDIT_UPLOAD_INTERVAL_HOURS, TimeUnit.HOURS)
            .setConstraints(constraints)
            .addTag(AUDIT_UPLOAD_TAG)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .build()
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            AUDIT_UPLOAD_TAG,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
        AppLogger.info(TAG, "Scheduled audit upload every $AUDIT_UPLOAD_INTERVAL_HOURS hours")
        return request
    }

    /**
     * Schedule emergency lock status checks (high frequency).
     */
    fun scheduleEmergencyLockChecks(): WorkRequest {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED) // Can run offline
            .build()
        
        val request = PeriodicWorkRequestBuilder<SyncWorker>(EMERGENCY_LOCK_INTERVAL_MIN, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .addTag(EMERGENCY_LOCK_TAG)
            .setBackoffCriteria(BackoffPolicy.LINEAR, 1, TimeUnit.MINUTES)
            .build()
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            EMERGENCY_LOCK_TAG,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
        AppLogger.info(TAG, "Scheduled emergency lock checks every $EMERGENCY_LOCK_INTERVAL_MIN minutes")
        return request
    }

    /**
     * Schedule main periodic sync.
     */
    private fun schedulePeriodicSync(): WorkRequest {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()
        
        val request = PeriodicWorkRequestBuilder<SyncWorker>(PERIODIC_SYNC_INTERVAL_MIN, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .addTag(PERIODIC_SYNC_TAG)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.MINUTES)
            .build()
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_SYNC_TAG,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
        AppLogger.info(TAG, "Scheduled periodic sync every $PERIODIC_SYNC_INTERVAL_MIN minutes")
        return request
    }

    /**
     * Get status of all scheduled work (for UI display).
     */
    suspend fun getWorkStatuses(): Map<String, String> {
        val workManager = WorkManager.getInstance(context)
        val statuses = mutableMapOf<String, String>()
        
        val tags = listOf(
            PERIODIC_SYNC_TAG,
            CREDENTIAL_ROTATION_TAG,
            PROVIDER_HEALTH_TAG,
            AUDIT_UPLOAD_TAG,
            EMERGENCY_LOCK_TAG
        )
        
        for (tag in tags) {
            val workInfos = workManager.getWorkInfosByTagLiveData(tag).value ?: emptyList()
            if (workInfos.isNotEmpty()) {
                val states = workInfos.map { it.state.name }.distinct().joinToString(", ")
                statuses[tag] = states
            } else {
                statuses[tag] = "NOT_SCHEDULED"
            }
        }
        
        return statuses
    }
}