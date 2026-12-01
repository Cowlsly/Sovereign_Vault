package com.cowlsly.sovereignvault.integration

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

/** Local, read-only discovery. Does not bind, launch, trust, or exchange data with Verdrone. */
object VerdroneDiscovery {
    @Suppress("DEPRECATION")
    fun availability(context: Context): VerdroneCompanion.Availability {
        val api = Build.VERSION.SDK_INT
        if (api < VerdroneCompanion.MIN_SHARED_API) {
            return VerdroneCompanion.classify(api, null, null)
        }
        return try {
            val info = context.packageManager.getApplicationInfo(VerdroneCompanion.PACKAGE_NAME, 0)
            VerdroneCompanion.classify(api, true, info.enabled)
        } catch (_: PackageManager.NameNotFoundException) {
            VerdroneCompanion.classify(api, false, null)
        } catch (_: SecurityException) {
            VerdroneCompanion.classify(api, null, null)
        }
    }
}
