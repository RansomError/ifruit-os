package org.ifruit.os

/**
 * Pure Kotlin multi-press recognizer used by the prototype.
 * Ordinary volume changes are delayed until the gesture window closes.
 */
class KeyGestureDetector(private val gestureWindowMs: Long) {
    enum class Key { VOLUME_UP, VOLUME_DOWN }
    enum class Action { ADJUST_VOLUME_UP, ADJUST_VOLUME_DOWN, OPEN_DIALER, TOGGLE_INTERNET }

    private var pendingKey: Key? = null
    private var pendingCount: Int = 0
    private var lastPressAt: Long = 0L

    init {
        require(gestureWindowMs > 0) { "gestureWindowMs must be positive" }
    }

    fun onPress(key: Key, atMs: Long): List<Action> {
        require(atMs >= 0) { "atMs must be non-negative" }
        val actions = mutableListOf<Action>()
        val currentKey = pendingKey
        if (currentKey != null && (key != currentKey || atMs - lastPressAt > gestureWindowMs)) {
            actions += flushPendingVolume()
        }

        if (pendingKey == null) {
            pendingKey = key
            pendingCount = 0
        }
        pendingCount += 1
        lastPressAt = atMs

        when (pendingKey) {
            Key.VOLUME_DOWN -> if (pendingCount == 3) {
                reset()
                actions += Action.OPEN_DIALER
            }
            Key.VOLUME_UP -> if (pendingCount == 2) {
                reset()
                actions += Action.TOGGLE_INTERNET
            }
            null -> Unit
        }
        return actions
    }

    fun flushExpired(nowMs: Long): List<Action> {
        if (!hasPendingPress() || nowMs - lastPressAt < gestureWindowMs) return emptyList()
        return flushPendingVolume()
    }

    fun hasPendingPress(): Boolean = pendingKey != null && pendingCount > 0

    private fun flushPendingVolume(): List<Action> {
        val key = pendingKey ?: return emptyList()
        val action = when (key) {
            Key.VOLUME_UP -> Action.ADJUST_VOLUME_UP
            Key.VOLUME_DOWN -> Action.ADJUST_VOLUME_DOWN
        }
        val result = List(pendingCount) { action }
        reset()
        return result
    }

    private fun reset() {
        pendingKey = null
        pendingCount = 0
        lastPressAt = 0L
    }
}
