package org.ifruit.os

/** Dependency-free regression tests; run with tools/test-key-gesture.sh. */
fun main() {
    volumeDownTripleOpensDialerWithoutChangingVolume()
    volumeUpDoubleTogglesInternet()
    aSinglePressFallsBackToNormalVolumeAfterTimeout()
    aDifferentKeyFlushesThePreviousGesture()
    println("KeyGestureDetector tests passed")
}

private fun volumeDownTripleOpensDialerWithoutChangingVolume() {
    val detector = KeyGestureDetector(600)
    check(detector.onPress(KeyGestureDetector.Key.VOLUME_DOWN, 0).isEmpty())
    check(detector.onPress(KeyGestureDetector.Key.VOLUME_DOWN, 150).isEmpty())
    check(detector.onPress(KeyGestureDetector.Key.VOLUME_DOWN, 300) == listOf(KeyGestureDetector.Action.OPEN_DIALER))
    check(!detector.hasPendingPress())
}

private fun volumeUpDoubleTogglesInternet() {
    val detector = KeyGestureDetector(600)
    check(detector.onPress(KeyGestureDetector.Key.VOLUME_UP, 0).isEmpty())
    check(detector.onPress(KeyGestureDetector.Key.VOLUME_UP, 250) == listOf(KeyGestureDetector.Action.TOGGLE_INTERNET))
    check(!detector.hasPendingPress())
}

private fun aSinglePressFallsBackToNormalVolumeAfterTimeout() {
    val detector = KeyGestureDetector(600)
    check(detector.onPress(KeyGestureDetector.Key.VOLUME_UP, 100).isEmpty())
    check(detector.flushExpired(699).isEmpty())
    check(detector.flushExpired(700) == listOf(KeyGestureDetector.Action.ADJUST_VOLUME_UP))
}

private fun aDifferentKeyFlushesThePreviousGesture() {
    val detector = KeyGestureDetector(600)
    check(detector.onPress(KeyGestureDetector.Key.VOLUME_UP, 0).isEmpty())
    check(detector.onPress(KeyGestureDetector.Key.VOLUME_DOWN, 100) == listOf(KeyGestureDetector.Action.ADJUST_VOLUME_UP))
    check(detector.onPress(KeyGestureDetector.Key.VOLUME_DOWN, 200).isEmpty())
    check(detector.flushExpired(800) == listOf(
        KeyGestureDetector.Action.ADJUST_VOLUME_DOWN,
        KeyGestureDetector.Action.ADJUST_VOLUME_DOWN
    ))
}
