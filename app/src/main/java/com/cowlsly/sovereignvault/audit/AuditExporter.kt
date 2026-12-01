package com.cowlsly.sovereignvault.audit

import android.content.Context
import android.util.Log
import com.cowlsly.sovereignvault.data.model.AuditExportFormat
import com.cowlsly.sovereignvault.data.model.AuditExportRequest
import com.cowlsly.sovereignvault.data.model.AuditExportResult
import com.cowlsly.sovereignvault.data.model.AuditLog
import com.cowlsly.sovereignvault.data.model.OperationStatus
import com.cowlsly.sovereignvault.data.repository.AuditRepository
import com.cowlsly.sovereignvault.security.KeyManager
import com.cowlsly.sovereignvault.util.AppLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Audit Exporter
 * 
 * Exports audit logs in various formats:
 * - JSON (structured, machine-readable)
 * - CSV (spreadsheet compatible)
 * - CEF (Common Event Format for SIEM)
 * - Syslog (RFC 5424)
 * - HTML (human-readable report)
 * 
 * Supports encryption of exported files.
 */
@Singleton
class AuditExporter @Inject constructor(
    private val context: Context,
    private val auditRepository: AuditRepository,
    private val keyManager: KeyManager
) {

    private val TAG = "AuditExporter"
    private val DATE_FORMATTER = DateTimeFormatter.ISO_INSTANT
    private val FILE_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")

    /**
     * Export audit logs based on request parameters
     */
    suspend fun export(request: AuditExportRequest): Result<AuditExportResult> = withContext(Dispatchers.IO) {
        return@withContext try {
            AppLogger.info(TAG, "Starting audit export: ${request.format}")
            
            // Get logs for date range
            val logs = auditRepository.getLogsByDateRange(
                request.startDate,
                request.endDate
            )
            
            if (logs.isEmpty()) {
                return@withContext Result.success(AuditExportResult(
                    success = true,
                    filePath = null,
                    recordCount = 0,
                    format = request.format,
                    error = "No logs found for date range"
                ))
            }
            
            // Filter by agent if specified
            val filteredLogs = request.agentId?.let { agentId ->
                logs.filter { it.agentId == agentId }
            } ?: logs
            
            // Filter by status if specified
            val finalLogs = request.status?.let { status ->
                filteredLogs.filter { it.status == status }
            } ?: filteredLogs
            
            // Generate filename
            val timestamp = FILE_DATE_FORMATTER.format(Instant.now())
            val fileName = "audit_export_${timestamp}.${request.format.fileExtension}"
            val outputFile = File(context.getExternalFilesDir(null), fileName)
            
            // Export based on format
            val result = when (request.format) {
                AuditExportFormat.JSON -> exportJson(finalLogs, outputFile)
                AuditExportFormat.CSV -> exportCsv(finalLogs, outputFile)
                AuditExportFormat.CEF -> exportCef(finalLogs, outputFile)
                AuditExportFormat.SYSLOG -> exportSyslog(finalLogs, outputFile)
                AuditExportFormat.HTML -> exportHtml(finalLogs, outputFile, request)
            }
            
            // Encrypt if requested
            val finalFile = if (request.encrypt && result.isSuccess) {
                encryptExportFile(outputFile)
            } else {
                Result.success(outputFile)
            }
            
            finalFile.onSuccess { file ->
                AppLogger.info(TAG, "Audit export completed: ${file.absolutePath} (${finalLogs.size} records)")
            }.onFailure { e ->
                AppLogger.error(TAG, "Audit export failed", e)
            }
            
            finalFile.map { file ->
                AuditExportResult(
                    success = true,
                    filePath = file.absolutePath,
                    recordCount = finalLogs.size,
                    format = request.format,
                    error = null
                )
            }.onFailure { e ->
                AuditExportResult(
                    success = false,
                    filePath = null,
                    recordCount = 0,
                    format = request.format,
                    error = e.message
                )
            }
            
        } catch (e: Exception) {
            AppLogger.error(TAG, "Audit export failed", e)
            Result.failure(e)
        }
    }

    /**
     * Export as JSON
     */
    private fun exportJson(logs: List<AuditLog>, file: File): Result<File> {
        return try {
            val json = StringBuilder()
            json.append("[\n")
            
            for ((index, log) in logs.withIndex()) {
                val entry = log.toJsonObject()
                json.append("  ").append(entry.toString())
                if (index < logs.lastIndex) json.append(",")
                json.append("\n")
            }
            
            json.append("]")
            
            writeToFile(file, json.toString())
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Export as CSV
     */
    private fun exportCsv(logs: List<AuditLog>, file: File): Result<File> {
        return try {
            val csv = StringBuilder()
            
            // Header
            csv.append("timestamp,operation_type,agent_id,status,duration_ms,correlation_id,error_details,request_metadata\n")
            
            // Data rows
            for (log in logs) {
                csv.append(escapeCsv(DATE_FORMATTER.format(log.timestamp))).append(",")
                csv.append(escapeCsv(log.operationType)).append(",")
                csv.append(escapeCsv(log.agentId)).append(",")
                csv.append(escapeCsv(log.status.displayName)).append(",")
                csv.append(log.durationMs?.toString() ?: "").append(",")
                csv.append(escapeCsv(log.correlationId ?: "")).append(",")
                csv.append(escapeCsv(log.errorDetails ?: "")).append(",")
                csv.append(escapeCsv(log.requestMetadata?.toString() ?: "")).append("\n")
            }
            
            writeToFile(file, csv.toString())
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Export as CEF (Common Event Format)
     */
    private fun exportCef(logs: List<AuditLog>, file: File): Result<File> {
        return try {
            val cef = StringBuilder()
            
            for (log in logs) {
                // CEF format: CEF:Version|Device Vendor|Device Product|Device Version|Signature ID|Name|Severity|Extension
                val severity = when (log.status) {
                    OperationStatus.SUCCESS -> 1
                    OperationStatus.WARNING -> 3
                    OperationStatus.PARTIAL -> 5
                    OperationStatus.FAILED -> 7
                    OperationStatus.BLOCKED -> 9
                }
                
                cef.append("CEF:0|Cowlsly Labs|Sovereign Vault|1.0|")
                    .append(log.operationType).append("|")
                    .append(log.operationType).append("|")
                    .append(severity).append("|")
                    .append("rt=${log.timestamp.toEpochMilli()} ")
                    .append("dvchost=${context.packageName} ")
                    .append("act=${log.operationType} ")
                    .append("suser=${log.agentId} ")
                    .append("outcome=${log.status.displayName} ")
                    .append("cs1=${log.correlationId ?: ""} ")
                    .append("cs1Label=correlationId ")
                    .append("cs2=${log.errorDetails ?: ""} ")
                    .append("cs2Label=errorDetails ")
                    .append("cs3=${log.requestMetadata?.toString() ?: ""} ")
                    .append("cs3Label=requestMetadata\n")
            }
            
            writeToFile(file, cef.toString())
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Export as Syslog (RFC 5424)
     */
    private fun exportSyslog(logs: List<AuditLog>, file: File): Result<File> {
        return try {
            val syslog = StringBuilder()
            
            for (log in logs) {
                // RFC 5424: <PRI>VERSION TIMESTAMP HOSTNAME APP-NAME PROCID MSGID STRUCTURED-DATA MSG
                val pri = calculateSyslogPri(log.status)
                val timestamp = DATE_FORMATTER.format(log.timestamp)
                val hostname = "sovereign-vault"
                val appName = "SovereignVault"
                val procId = log.agentId
                val msgId = log.operationType
                
                syslog.append("<$pri>1 $timestamp $hostname $appName $procId $msgId - ")
                syslog.append("operationType=\"${log.operationType}\" ")
                syslog.append("agentId=\"${log.agentId}\" ")
                syslog.append("status=\"${log.status.displayName}\" ")
                if (log.durationMs != null) syslog.append("durationMs=\"${log.durationMs}\" ")
                if (log.correlationId != null) syslog.append("correlationId=\"${log.correlationId}\" ")
                if (log.errorDetails != null) syslog.append("errorDetails=\"${log.errorDetails}\" ")
                syslog.append("\n")
            }
            
            writeToFile(file, syslog.toString())
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Export as HTML report
     */
    private fun exportHtml(logs: List<AuditLog>, file: File, request: AuditExportRequest): Result<File> {
        return try {
            val html = StringBuilder()
            
            html.append("""
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <title>Sovereign Vault Audit Report</title>
                    <style>
                        body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; margin: 40px; background: #17191F; color: #F7F7F5; }
                        h1 { color: #C90016; border-bottom: 2px solid #C90016; padding-bottom: 10px; }
                        .meta { color: #888; margin-bottom: 30px; }
                        .meta span { margin-right: 20px; }
                        table { width: 100%; border-collapse: collapse; margin-top: 20px; }
                        th, td { padding: 12px; text-align: left; border-bottom: 1px solid #333; }
                        th { background: #1E2028; color: #00A86B; font-weight: 600; }
                        tr:hover { background: #1E2028; }
                        .status-success { color: #00A86B; }
                        .status-warning { color: #FFA500; }
                        .status-failed { color: #C90016; }
                        .status-blocked { color: #FF0000; font-weight: bold; }
                        .expandable { cursor: pointer; }
                        .details { display: none; font-family: monospace; font-size: 12px; background: #0D0F14; padding: 10px; margin: 5px 0; border-radius: 4px; }
                        .details.open { display: block; }
                    </style>
                    <script>
                        function toggleDetails(id) {
                            const el = document.getElementById(id);
                            el.classList.toggle('open');
                        }
                    </script>
                </head>
                <body>
                    <h1>Sovereign Vault Audit Report</h1>
                    <div class="meta">
                        <span>Generated: ${DATE_FORMATTER.format(Instant.now())}</span>
                        <span>Range: ${DATE_FORMATTER.format(request.startDate)} to ${DATE_FORMATTER.format(request.endDate)}</span>
                        <span>Records: ${logs.size}</span>
                        <span>Format: HTML</span>
                    </div>
                    <table>
                        <thead>
                            <tr>
                                <th>Timestamp</th>
                                <th>Operation</th>
                                <th>Agent</th>
                                <th>Status</th>
                                <th>Duration (ms)</th>
                                <th>Correlation ID</th>
                                <th>Details</th>
                            </tr>
                        </thead>
                        <tbody>
            """.trimIndent())
            
            for ((index, log) in logs.withIndex()) {
                val detailId = "detail_$index"
                val statusClass = when (log.status) {
                    OperationStatus.SUCCESS -> "status-success"
                    OperationStatus.WARNING -> "status-warning"
                    OperationStatus.FAILED, OperationStatus.BLOCKED -> "status-failed"
                    else -> ""
                }
                
                html.append("""
                    <tr>
                        <td>${DATE_FORMATTER.format(log.timestamp)}</td>
                        <td>${log.operationType}</td>
                        <td>${log.agentId}</td>
                        <td class="$statusClass">${log.status.displayName}</td>
                        <td>${log.durationMs?.toString() ?: "-"}</td>
                        <td>${log.correlationId ?: "-"}</td>
                        <td>
                            <button class="expandable" onclick="toggleDetails('$detailId')">View</button>
                            <div class="details" id="$detailId">
                                <strong>Error:</strong> ${log.errorDetails ?: "None"}<br>
                                <strong>Metadata:</strong> ${log.requestMetadata?.toString() ?: "None"}
                            </div>
                        </td>
                    </tr>
                """.trimIndent())
            }
            
            html.append("""
                        </tbody>
                    </table>
                </body>
                </html>
            """.trimIndent())
            
            writeToFile(file, html.toString())
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Encrypt exported file using KeyManager
     */
    private fun encryptExportFile(file: File): Result<File> {
        return try {
            val content = file.readText(StandardCharsets.UTF_8)
            val encrypted = keyManager.encryptCredential("audit_export", content)
            
            val encryptedFile = File(file.parentFile, "${file.name}.enc")
            writeToFile(encryptedFile, encrypted)
            
            // Delete unencrypted file
            file.delete()
            
            Result.success(encryptedFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Decrypt an encrypted export file
     */
    suspend fun decryptExportFile(encryptedFile: File): Result<File> = withContext(Dispatchers.IO) {
        return@withContext try {
            val encrypted = encryptedFile.readText(StandardCharsets.UTF_8)
            val decrypted = keyManager.decryptCredential("audit_export", encrypted)
            
            val decryptedFile = File(encryptedFile.parentFile, encryptedFile.name.replace(".enc", ""))
            writeToFile(decryptedFile, decrypted)
            
            Result.success(decryptedFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun writeToFile(file: File, content: String) {
        file.parentFile?.mkdirs()
        FileOutputStream(file).use { fos ->
            OutputStreamWriter(fos, StandardCharsets.UTF_8).use { writer ->
                writer.write(content)
            }
        }
    }

    private fun escapeCsv(value: String): String {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"${value.replace("\"", "\"\"")}\""
        }
        return value
    }

    private fun calculateSyslogPri(status: OperationStatus): Int {
        // Facility = 16 (local0), Severity based on status
        val severity = when (status) {
            OperationStatus.SUCCESS -> 6 // Informational
            OperationStatus.WARNING -> 4 // Warning
            OperationStatus.PARTIAL -> 4 // Warning
            OperationStatus.FAILED -> 3 // Error
            OperationStatus.BLOCKED -> 2 // Critical
        }
        return 16 * 8 + severity
    }
}