package org.ifruit.os

import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Contract between the user-facing shell and the ROM-only privileged component.
 * The receiver is intentionally not implemented in the app prototype: toggling
 * mobile data requires platform-level integration on modern Android.
 */
object ConnectivityBridge {
    private const val SYSTEM_PACKAGE = "org.ifruit.os.system"
    private const val ACTION_TOGGLE_INTERNET = "org.ifruit.os.action.TOGGLE_INTERNET"
    private const val SIGNATURE_PERMISSION = "org.ifruit.os.permission.CONTROL_CONNECTIVITY"

    fun requestInternetToggle(context: Context) {
        val request = Intent(ACTION_TOGGLE_INTERNET).setPackage(SYSTEM_PACKAGE)
        try {
            context.sendBroadcast(request, SIGNATURE_PERMISSION)
        } catch (securityException: SecurityException) {
            Log.e(
                "iFruitOS",
                "Privileged connectivity service is not installed or permission is missing.",
                securityException
            )
        }
    }
}
