package com.cowlsly.sovereignvault.ui.providers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cowlsly.sovereignvault.data.model.ProviderConfig
import com.cowlsly.sovereignvault.data.model.ProviderType
import com.cowlsly.sovereignvault.data.repository.ProviderRepository
import com.cowlsly.sovereignvault.util.AppLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProvidersViewModel @Inject constructor(
    private val providerRepository: ProviderRepository
) : ViewModel() {

    private val TAG = "ProvidersViewModel"

    // State
    private val _providers = MutableStateFlow<List<ProviderConfig>>(emptyList())
    val providers = _providers.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError = _lastError.asStateFlow()

    init {
        AppLogger.info(TAG, "ProvidersViewModel initialized")
        loadProviders()
    }

    fun loadProviders() {
        viewModelScope.launch {
            _isLoading.value = true
            _lastError.value = null
            try {
                val providerList = providerRepository.getAllProviders().first()
                _providers.value = providerList
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to load providers", e)
                _lastError.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleProvider(provider: ProviderConfig) {
        viewModelScope.launch {
            try {
                val updated = provider.copy(isEnabled = !provider.isEnabled)
                providerRepository.updateProvider(updated)
                loadProviders()
                AppLogger.info(TAG, "Provider ${provider.providerType} ${if (updated.isEnabled) "enabled" else "disabled"}")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to toggle provider", e)
                _lastError.value = e.message
            }
        }
    }

    fun updateProviderConfig(provider: ProviderConfig, configJson: String) {
        viewModelScope.launch {
            try {
                val updated = provider.copy(configJson = com.google.gson.JsonParser.parseString(configJson).asJsonObject)
                providerRepository.updateProvider(updated)
                loadProviders()
                AppLogger.info(TAG, "Provider ${provider.providerType} config updated")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Failed to update provider config", e)
                _lastError.value = e.message
            }
        }
    }

    fun testProviderConnection(provider: ProviderConfig) {
        viewModelScope.launch {
            _isLoading.value = true
            _lastError.value = null
            try {
                // Test connection would call provider-specific health check
                val health = providerRepository.checkProviderHealth(provider.id!!).first()
                providerRepository.updateProviderHealthStatus(provider.id!!, if (health) "healthy" else "unhealthy")
                loadProviders()
                AppLogger.info(TAG, "Provider ${provider.providerType} health check: ${if (health) "healthy" else "unhealthy"}")
            } catch (e: Exception) {
                AppLogger.error(TAG, "Health check failed", e)
                _lastError.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun getProvider(providerType: ProviderType): ProviderConfig? {
        return _providers.value.find { it.providerType == providerType }
    }

    val gcpProvider = _providers.map { it.find { it.providerType == ProviderType.GOOGLE_CLOUD } }
    val awsProvider = _providers.map { it.find { it.providerType == ProviderType.AWS } }
    val githubProvider = _providers.map { it.find { it.providerType == ProviderType.GITHUB } }
    val cloudflareProvider = _providers.map { it.find { it.providerType == ProviderType.CLOUDFLARE } }
    val ionosProvider = _providers.map { it.find { it.providerType == ProviderType.IONOS } }
    val supabaseProvider = _providers.map { it.find { it.providerType == ProviderType.SUPABASE } }
}