package com.cowlsly.sovereignvault.ui.audit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cowlsly.sovereignvault.audit.AuditExporter
import com.cowlsly.sovereignvault.data.model.AuditExportFormat
import com.cowlsly.sovereignvault.data.model.AuditExportRequest
import com.cowlsly.sovereignvault.data.model.AuditExportResult
import com.cowlsly.sovereignvault.data.model.AuditLog
import com.cowlsly.sovereignvault.data.model.OperationStatus
import com.cowlsly.sovereignvault.data.repository.AuditRepository
import com.cowlsly.sovereignvault.util.AppLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.inject.Inject

@HiltViewModel
class AuditViewModel @Inject constructor(
    private val auditRepository: AuditRepository,
    private val auditExporter: AuditExporter
) : ViewModel() {

    private val TAG = "AuditViewModel"

    // State
    private val _logs = MutableStateFlow<List<AuditLog>>(emptyList())
    val logs = _logs.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _isExporting = MutableStateFlow(false)
    val isExporting = _isExporting.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError = _lastError.asStateFlow()

    private val _exportResult = MutableStateFlow<AuditExportResult?>(null)
    val exportResult = _exportResult.asStateFlow()

    // Filters
    private val _selectedAgent = MutableStateFlow<String?>(null)
    val selectedAgent = _selectedAgent.asStateFlow()

    private val _selectedStatus = MutableStateFlow<OperationStatus?>(null)
    val selectedStatus = _selectedStatus.asStateFlow()

    private val _dateRangeHours = MutableStateFlow(24)
    val dateRangeHours = _dateRangeHours.asStateFlow()

    init {
        AppLogger.info(TAG, "AuditViewModel initialized")
        loadLogs()
    }

    fun loadLogs() {
        viewModelScope.launch {
            _isLoading.value = true
            _lastError.value = null
            try {
                val endDate = Instant.now()
                val startDate = endDate.minus(_dateRangeHours.value, ChronoUnit.HOURS)
                
                var logList = auditRepository.getLogsByDateRange(startDate, endDate)
                
                // Apply filters
                _selectedAgent.value?.let { agentId ->
                    logList = logList.filter { it.agentId == agentId }
                }
                
                _selectedStatus.value?.let { status ->
                    logList = logList.filter { it.status == status }
                }
                
                _logs.value = logList
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to load audit logs", e)
                _lastError.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun setAgentFilter(agentId: String?) {
        _selectedAgent.value = agentId
        loadLogs()
    }

    fun setStatusFilter(status: OperationStatus?) {
        _selectedStatus.value = status
        loadLogs()
    }

    fun setDateRangeHours(hours: Int) {
        _dateRangeHours.value = hours
        loadLogs()
    }

    fun clearFilters() {
        _selectedAgent.value = null
        _selectedStatus.value = null
        _dateRangeHours.value = 24
        loadLogs()
    }

    fun exportLogs(format: AuditExportFormat, encrypt: Boolean = true) {
        viewModelScope.launch {
            _isExporting.value = true
            _lastError.value = null
            _exportResult.value = null
            
            try {
                val endDate = Instant.now()
                val startDate = endDate.minus(_dateRangeHours.value, ChronoUnit.HOURS)
                
                val request = AuditExportRequest(
                    format = format,
                    startDate = startDate,
                    endDate = endDate,
                    agentId = _selectedAgent.value,
                    status = _selectedStatus.value,
                    encrypt = encrypt
                )
                
                val result = auditExporter.export(request)
                
                when (result) {
                    is Result.Success -> {
                        _exportResult.value = result.getOrThrow()
                        AppLogger.info(TAG, "Export completed: ${result.getOrThrow().filePath}")
                    }
                    is Result.Failure -> {
                        _lastError.value = result.exception.message
                        AppLogger.error(TAG, "Export failed", result.exception)
                    }
                }
            } catch (e: Exception) {
                AppLogger.error(TAG, "Export failed", e)
                _lastError.value = e.message
            } finally {
                _isExporting.value = false
            }
        }
    }

    fun getUniqueAgents(): List<String> {
        return _logs.value.map { it.agentId }.distinct().sorted()
    }

    val stats = _logs.map { logs ->
        val total = logs.size
        val success = logs.count { it.status == OperationStatus.SUCCESS }
        val failed = logs.count { it.status == OperationStatus.FAILED }
        val warning = logs.count { it.status == OperationStatus.WARNING }
        val blocked = logs.count { it.status == OperationStatus.BLOCKED }
        val partial = logs.count { it.status == OperationStatus.PARTIAL }
        
        AuditStats(total, success, failed, warning, blocked, partial)
    }

    data class AuditStats(
        val total: Int,
        val success: Int,
        val failed: Int,
        val warning: Int,
        val blocked: Int,
        val partial: Int
    ) {
        val successRate: Double = if (total > 0) (success.toDouble() / total * 100) else 0.0
    }
}