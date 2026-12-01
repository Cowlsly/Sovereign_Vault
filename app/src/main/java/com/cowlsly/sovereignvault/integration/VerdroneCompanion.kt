package com.cowlsly.sovereignvault.integration

/** Discovery is a UI hint, never caller authentication or permission to use the vault. */
object VerdroneCompanion {
    const val PACKAGE_NAME = "com.cowlsly.verdrone"
    const val MIN_SHARED_API = 30

    enum class Availability { UNSUPPORTED_ANDROID, NOT_VISIBLE, DISABLED, AVAILABLE, UNKNOWN }

    fun classify(androidApi: Int, installedAndVisible: Boolean?, enabled: Boolean?): Availability = when {
        androidApi < MIN_SHARED_API -> Availability.UNSUPPORTED_ANDROID
        installedAndVisible == null -> Availability.UNKNOWN
        !installedAndVisible -> Availability.NOT_VISIBLE
        enabled == null -> Availability.UNKNOWN
        !enabled -> Availability.DISABLED
        else -> Availability.AVAILABLE
    }
}
