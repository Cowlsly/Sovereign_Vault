package com.cowlsly.sovereignvault.di

import android.app.Application
import android.content.Context
import com.cowlsly.sovereignvault.security.KeyManager
import com.cowlsly.sovereignvault.util.AppLogger
import io.insert.koin.android.ext.koin.androidContext
import io.insert.koin.core.context.module

/**
 * Application-level dependency injection module.
 * Provides singletons for application-wide services.
 */
val AppModule = module {
    // Application context
    single { androidContext() }

    // KeyManager for Android Keystore operations
    single { KeyManager.getInstance() ?: KeyManager.init(androidContext()) }

    // AppLogger is an object, no need to provide
}