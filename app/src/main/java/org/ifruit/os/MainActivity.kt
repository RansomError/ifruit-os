package org.ifruit.os

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONArray

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var audioManager: AudioManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private val gestureDetector = KeyGestureDetector(GESTURE_WINDOW_MS)

    private val flushGesture = Runnable {
        runActions(gestureDetector.flushExpired(SystemClock.elapsedRealtime()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
        hideSystemUi()
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
            setBackgroundColor(android.graphics.Color.BLACK)
        }
        setContentView(webView)
        loadFirstConfiguredSite()
    }

    private fun loadFirstConfiguredSite() {
        val raw = assets.open("sites.json").bufferedReader().use { it.readText() }
        val sites = JSONArray(raw)
        for (i in 0 until sites.length()) {
            val url = sites.getJSONObject(i).optString("url").trim()
            if (url.startsWith("https://", ignoreCase = true)) {
                webView.loadUrl(url)
                return
            }
        }
        // URLs stay empty until the exact canonical addresses are confirmed.
        // No replacement pages or additional UI are shown.
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val key = when (event.keyCode) {
            KeyEvent.KEYCODE_VOLUME_DOWN -> KeyGestureDetector.Key.VOLUME_DOWN
            KeyEvent.KEYCODE_VOLUME_UP -> KeyGestureDetector.Key.VOLUME_UP
            else -> null
        } ?: return super.dispatchKeyEvent(event)

        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            mainHandler.removeCallbacks(flushGesture)
            runActions(gestureDetector.onPress(key, SystemClock.elapsedRealtime()))
            if (gestureDetector.hasPendingPress()) {
                mainHandler.postDelayed(flushGesture, GESTURE_WINDOW_MS)
            }
        }
        // Consume DOWN/UP/repeat events here so the delayed gesture recognizer,
        // rather than Android's immediate volume handler, decides what happens.
        return true
    }

    private fun runActions(actions: List<KeyGestureDetector.Action>) {
        actions.forEach { action ->
            when (action) {
                KeyGestureDetector.Action.ADJUST_VOLUME_UP ->
                    audioManager.adjustSuggestedStreamVolume(
                        AudioManager.ADJUST_RAISE,
                        AudioManager.USE_DEFAULT_STREAM_TYPE,
                        0
                    )
                KeyGestureDetector.Action.ADJUST_VOLUME_DOWN ->
                    audioManager.adjustSuggestedStreamVolume(
                        AudioManager.ADJUST_LOWER,
                        AudioManager.USE_DEFAULT_STREAM_TYPE,
                        0
                    )
                KeyGestureDetector.Action.OPEN_DIALER ->
                    startActivity(Intent(Intent.ACTION_DIAL))
                KeyGestureDetector.Action.TOGGLE_INTERNET ->
                    ConnectivityBridge.requestInternetToggle(this)
            }
        }
    }

    private fun hideSystemUi() {
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            window.insetsController?.let { controller ->
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                )
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemUi()
    }

    override fun onDestroy() {
        mainHandler.removeCallbacks(flushGesture)
        if (::webView.isInitialized) webView.destroy()
        super.onDestroy()
    }

    private companion object {
        const val GESTURE_WINDOW_MS = 600L
    }
}
