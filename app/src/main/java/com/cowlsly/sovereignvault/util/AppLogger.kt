package com.cowlsly.sovereignvault.util

import android.content.Context
import android.util.Log
import java.io.File
import java.io.FileWriter
import java.io.PrintWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/**
 * Application-wide logger with file persistence for audit trails.
 * Logs are written to internal storage for security.
 */
object AppLogger {

    private const val LOG_DIR = "logs"
    private const val LOG_FILE_PREFIX = "sovereign_vault_"
    private const val LOG_FILE_EXT = ".log"
    private const val MAX_LOG_SIZE_BYTES = 5 * 1024 * 1024 // 5MB
    private const val MAX_LOG_FILES = 7

    private var context: Context? = null
    private var logFile: File? = null
    private val logExecutor = Executors.newSingleThreadExecutor()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
    private val fileDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun init(appContext: Context) {
        context = appContext.applicationContext
        rotateLogsIfNeeded()
    }

    private fun getLogFile(): File? {
        if (context == null) return null
        val logDir = File(context!!.filesDir, LOG_DIR)
        if (!logDir.exists()) {
            logDir.mkdirs()
        }
        val fileName = "$LOG_FILE_PREFIX${fileDateFormat.format(Date())}$LOG_FILE_EXT"
        return File(logDir, fileName)
    }

    private fun rotateLogsIfNeeded() {
        logExecutor.execute {
            try {
                val logDir = context?.filesDir?.let { File(it, LOG_DIR) }
                logDir?.let { dir ->
                    val files = dir.listFiles { _, name -> name.startsWith(LOG_FILE_PREFIX) && name.endsWith(LOG_FILE_EXT) }
                        ?.sortedByDescending { it.lastModified() } ?: emptyArray()
                    
                    // Delete old log files beyond MAX_LOG_FILES
                    if (files.size > MAX_LOG_FILES) {
                        for (i in MAX_LOG_FILES until files.size) {
                            files[i].delete()
                        }
                    }

                    // Check current log file size
                    val currentFile = getLogFile()
                    currentFile?.let { file ->
                        if (file.exists() && file.length() > MAX_LOG_SIZE_BYTES) {
                            // Rotate: rename current file with timestamp
                            val timestamp = System.currentTimeMillis()
                            val rotatedName = "${LOG_FILE_PREFIX}${fileDateFormat.format(Date())}_$timestamp$LOG_FILE_EXT"
                            val rotatedFile = File(file.parentFile, rotatedName)
                            file.renameTo(rotatedFile)
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("AppLogger", "Log rotation failed", e)
            }
        }
    }

    private fun writeToFile(level: String, tag: String, message: String, throwable: Throwable? = null) {
        logExecutor.execute {
            try {
                val file = getLogFile() ?: return@execute
                val timestamp = dateFormat.format(Date())
                val throwableStr = throwable?.let { "\n    " + Log.getStackTraceString(it).replace("\n", "\n    ") } ?: ""
                val logEntry = "[$timestamp] [$level] [$tag] $message$throwableStr\n"
                
                FileWriter(file, true).use { writer ->
                    writer.write(logEntry)
                }
            } catch (e: Exception) {
                android.util.Log.e("AppLogger", "Failed to write log to file", e)
            }
        }
    }

    fun verbose(tag: String, message: String) {
        Log.v(tag, message)
        writeToFile("VERBOSE", tag, message)
    }

    fun debug(tag: String, message: String) {
        Log.d(tag, message)
        writeToFile("DEBUG", tag, message)
    }

    fun info(tag: String, message: String) {
        Log.i(tag, message)
        writeToFile("INFO", tag, message)
    }

    fun warn(tag: String, message: String) {
        Log.w(tag, message)
        writeToFile("WARN", tag, message)
    }

    fun error(tag: String, message: String, throwable: Throwable? = null) {
        Log.e(tag, message, throwable)
        writeToFile("ERROR", tag, message, throwable)
    }

    fun wtf(tag: String, message: String, throwable: Throwable? = null) {
        Log.wtf(tag, message, throwable)
        writeToFile("ASSERT", tag, message, throwable)
    }

    /**
     * Get recent log entries for debugging/diagnostics
     */
    fun getRecentLogs(lines: Int = 100): List<String> {
        val file = getLogFile() ?: return emptyList()
        if (!file.exists()) return emptyList()
        
        return try {
            file.readLines().takeLast(lines)
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Export logs for support/debugging
     */
    fun exportLogs(destination: File): Boolean {
        val file = getLogFile() ?: return false
        return try {
            file.copyTo(destination, true)
            true
        } catch (e: Exception) {
            error("AppLogger", "Failed to export logs", e)
            false
        }
    }

    /**
     * Clear all logs (for testing or user request)
     */
    fun clearLogs() {
        logExecutor.execute {
            try {
                val logDir = context?.filesDir?.let { File(it, LOG_DIR) }
                logDir?.listFiles()?.forEach { it.delete() }
            } catch (e: Exception) {
                android.util.Log.e("AppLogger", "Failed to clear logs", e)
            }
        }
    }
}