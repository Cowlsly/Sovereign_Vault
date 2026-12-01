package com.cowlsly.sovereignvault.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen
import com.cowlsly.sovereignvault.R
import com.cowlsly.sovereignvault.ui.main.MainActivity
import com.cowlsly.sovereignvault.util.AppLogger

/**
 * Splash Activity
 * 
 * Displays animated Cowlsly logo and initializes core services
 * before transitioning to MainActivity.
 */
class SplashActivity : AppCompatActivity() {

    private val TAG = "SplashActivity"
    private val SPLASH_DURATION_MS = 2500L

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash screen before super.onCreate
        val splashScreen = SplashScreen.installSplashScreen(this)
        splashScreen.setKeepOnScreenCondition { 
            // Keep splash visible for minimum duration
            System.currentTimeMillis() - startTime < SPLASH_DURATION_MS
        }
        
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        
        AppLogger.info(TAG, "SplashActivity started")
        
        // Initialize core services in background
        initializeServices()
        
        // Navigate to main after delay
        Handler(Looper.getMainLooper()).postDelayed({
            navigateToMain()
        }, SPLASH_DURATION_MS)
    }

    private val startTime = System.currentTimeMillis()

    private fun initializeServices() {
        // Initialize KeyManager, Database, etc. in background
        // This happens while splash is showing
        Thread {
            try {
                // Force initialization of singletons
                com.cowlsly.sovereignvault.security.KeyManager.init(this)
                AppLogger.info(TAG, "KeyManager initialized")
                
                // Initialize WorkManager sync
                androidx.work.WorkManager.getInstance(this)
                AppLogger.info(TAG, "WorkManager initialized")
                
            } catch (e: Exception) {
                AppLogger.error(TAG, "Service initialization failed", e)
            }
        }.start()
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
}