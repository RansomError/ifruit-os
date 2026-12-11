package org.ifruit.os

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.wifi.WifiManager
import android.telephony.TelephonyManager
import android.util.Log

/**
 * ROM-only privileged bridge for the Internet hardware-key gesture.
 *
 * This source is included by the platform Soong build, not by the standalone
 * Android SDK/Gradle prototype, because setDataEnabledForReason is a platform API.
 */
class ConnectivityToggleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ACTION_TOGGLE_INTERNET) return

        val wifi = context.getSystemService(WifiManager::class.java)
        val telephony = context.getSystemService(TelephonyManager::class.java)
        if (wifi == null || telephony == null) {
            Log.e(TAG, "Required connectivity service is unavailable.")
            return
        }

        val enableInternet = try {
            !(wifi.isWifiEnabled || telephony.isDataEnabled)
        } catch (error: RuntimeException) {
            Log.e(TAG, "Could not read the current connectivity state.", error)
            return
        }

        try {
            val accepted = wifi.setWifiEnabled(enableInternet)
            if (!accepted) {
                Log.e(TAG, "WifiManager rejected the requested Wi-Fi state: $enableInternet")
            }
        } catch (error: RuntimeException) {
            Log.e(TAG, "Could not change Wi-Fi state.", error)
        }

        try {
            telephony.setDataEnabledForReason(
                TelephonyManager.DATA_ENABLED_REASON_USER,
                enableInternet
            )
        } catch (error: RuntimeException) {
            Log.e(TAG, "Could not change mobile-data state.", error)
        }
    }

    private companion object {
        const val TAG = "iFruitConnectivity"
        const val ACTION_TOGGLE_INTERNET = "org.ifruit.os.action.TOGGLE_INTERNET"
    }
}
