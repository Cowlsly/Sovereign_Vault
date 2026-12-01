package com.cowlsly.sovereignvault.ui.auth

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.cowlsly.sovereignvault.security.GcpAuthModule
import com.cowlsly.sovereignvault.util.AppLogger
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * OAuth2 Callback Activity
 * 
 * Handles the redirect from Google's OAuth2 authorization server.
 * Exchanges the authorization code for access/refresh tokens.
 */
@AndroidEntryPoint
class OAuth2CallbackActivity : AppCompatActivity() {

    private val TAG = "OAuth2CallbackActivity"

    @Inject lateinit var gcpAuthModule: GcpAuthModule

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val intent = intent
        val uri = intent.data
        
        if (uri == null) {
            AppLogger.error(TAG, "No callback URI received")
            finishWithError("No callback URI")
            return
        }
        
        AppLogger.info(TAG, "OAuth2 callback received: $uri")
        
        // Extract authorization code from redirect URI
        val authCode = uri.getQueryParameter("code")
        val error = uri.getQueryParameter("error")
        val errorDescription = uri.getQueryParameter("error_description")
        val state = uri.getQueryParameter("state")
        
        if (error != null) {
            AppLogger.error(TAG, "OAuth2 error: $error - $errorDescription")
            finishWithError("OAuth2 error: $errorDescription")
            return
        }
        
        if (authCode == null || authCode.isBlank()) {
            AppLogger.error(TAG, "No authorization code in callback")
            finishWithError("No authorization code")
            return
        }
        
        // Exchange code for tokens
        exchangeCodeForTokens(authCode)
    }

    private fun exchangeCodeForTokens(authCode: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val result = gcpAuthModule.exchangeCodeForToken(authCode)
            
            runOnUiThread {
                when (result) {
                    is Result.Success -> {
                        AppLogger.info(TAG, "Token exchange successful")
                        finishWithSuccess()
                    }
                    is Result.Failure -> {
                        AppLogger.error(TAG, "Token exchange failed", result.exception)
                        finishWithError("Token exchange failed: ${result.exception.message}")
                    }
                }
            }
        }
    }

    private fun finishWithSuccess() {
        val resultIntent = Intent().putExtra("success", true)
        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }

    private fun finishWithError(message: String) {
        val resultIntent = Intent().putExtra("success", false).putExtra("error", message)
        setResult(Activity.RESULT_CANCELED, resultIntent)
        finish()
    }
}