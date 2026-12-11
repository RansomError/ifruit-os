package org.ifruit.os

import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Same-package broadcast to the non-exported ROM-only connectivity receiver.
 * The receiver is included only by the platform Soong build.
 */
object ConnectivityBridge {
    private const val SYSTEM_PACKAGE = "org.ifruit.os"
    private const val ACTION_TOGGLE_INTERNET = "org.ifruit.os.action.TOGGLE_INTERNET"

    fun requestInternetToggle(context: Context) {
        val request = Intent(ACTION_TOGGLE_INTERNET).setPackage(SYSTEM_PACKAGE)
        try {
            context.sendBroadcast(request)
        } catch (securityException: SecurityException) {
            Log.e("iFruitOS", "Cannot reach the ROM connectivity component.", securityException)
        }
    }
}
