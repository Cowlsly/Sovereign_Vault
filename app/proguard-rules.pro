# ProGuard rules for Sovereign Vault

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class com.cowlsly.sovereignvault.** { *; }

# Keep Room entities and DAOs
-keep class com.cowlsly.sovereignvault.data.local.** { *; }
-keep class * extends androidx.room.Entity { *; }
-keep class * extends androidx.room.Dao { *; }
-keep class * extends androidx.room.Database { *; }

# Keep Kotlin serialization
-keep class kotlinx.serialization.** { *; }
-keep @kotlinx.serialization.Serializable class * { *; }

# Keep OkHttp and Retrofit
-keep class okhttp3.** { *; }
-keep class retrofit2.** { *; }
-keep interface retrofit2.* { *; }
-keep class com.google.gson.** { *; }
-keep class com.squareup.okhttp3.** { *; }

# Keep WorkManager
-keep class androidx.work.** { *; }

# Keep Biometric
-keep class androidx.biometric.** { *; }

# Keep Security Crypto
-keep class androidx.security.crypto.** { *; }

# Keep Google Play Services Auth
-keep class com.google.android.gms.auth.** { *; }
-keep class com.google.android.gms.common.** { *; }
-keep class com.google.android.gms.tasks.** { *; }

# Keep Google Auth Library
-keep class com.google.auth.** { *; }
-keep class com.google.api.client.** { *; }
-keep class com.google.api.services.** { *; }

# Keep Coroutines
-keep class kotlinx.coroutines.** { *; }

# Keep Coil
-keep class coil.** { *; }

# Keep Accompanist
-keep class com.google.accompanist.** { *; }

# Keep Koin
-keep class io.insert.koin.** { *; }

# Keep Timber
-keep class timber.log.** { *; }

# Keep Kotlinx Datetime (if used)
-keep class kotlinx.datetime.** { *; }

# Keep Gson annotations
-keepattributes *Annotation*
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName *;
}

# Keep Enum values
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Don't obfuscate model classes (for JSON serialization)
-keep class com.cowlsly.sovereignvault.data.model.** { *; }

# Keep ViewModel classes
-keep class * extends androidx.lifecycle.ViewModel { *; }

# Keep Hilt ViewModel
-keep class * extends dagger.hilt.android.lifecycle.HiltViewModel { *; }

# Keep Application class
-keep class com.cowlsly.sovereignvault.SovereignVaultApplication { *; }

# Keep Service classes
-keep class com.cowlsly.sovereignvault.mcp.McpBridgeService { *; }
-keep class com.cowlsly.sovereignvault.sync.SyncWorker { *; }

# Keep BroadcastReceiver
-keep class com.cowlsly.sovereignvault.security.EmergencyLockReceiver { *; }

# Keep Defender classes
-keep class com.cowlsly.sovereignvault.defender.** { *; }

# Keep Integration classes
-keep class com.cowlsly.sovereignvault.integration.** { *; }

# Keep Audit classes
-keep class com.cowlsly.sovereignvault.audit.** { *; }

# Keep Security classes
-keep class com.cowlsly.sovereignvault.security.** { *; }

# Keep UI classes
-keep class com.cowlsly.sovereignvault.ui.** { *; }

# Keep Repository classes
-keep class com.cowlsly.sovereignvault.data.repository.** { *; }

# Suppress warnings for unused classes
-dontwarn kotlinx.coroutines.**
-dontwarn kotlinx.serialization.**
-dontwarn okhttp3.**
-dontwarn retrofit2.**
-dontwarn com.google.android.gms.**
-dontwarn com.google.auth.**
-dontwarn com.google.api.client.**
-dontwarn com.google.api.services.**
-dontwarn androidx.work.**
-dontwarn androidx.biometric.**
-dontwarn androidx.security.crypto.**
-dontwarn coil.**
-dontwarn com.google.accompanist.**
-dontwarn io.insert.koin.**
-dontwarn timber.log.**