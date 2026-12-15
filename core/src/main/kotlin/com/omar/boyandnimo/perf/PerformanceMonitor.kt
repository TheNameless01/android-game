package com.omar.boyandnimo.perf

import com.omar.boyandnimo.model.GraphicsQuality

/**
 * Monitors frame times and automatically scales ambient particle density
 * so mid-range devices maintain 60 FPS and weaker devices stay at a stable 30+ FPS.
 */
class PerformanceMonitor(private var userQuality: GraphicsQuality) {
    private var accumulatedTime = 0f
    private var frameCount = 0
    var currentFps: Float = 60f
        private set

    var particleScaleFactor: Float = if (userQuality == GraphicsQuality.HIGH) 1.0f else 0.55f
        private set

    fun setUserQuality(quality: GraphicsQuality) {
        userQuality = quality
        particleScaleFactor = if (quality == GraphicsQuality.HIGH) 1.0f else 0.55f
    }

    fun update(delta: Float) {
        accumulatedTime += delta
        frameCount++
        if (accumulatedTime >= 1.0f) {
            currentFps = frameCount / accumulatedTime
            accumulatedTime = 0f
            frameCount = 0

            val base = if (userQuality == GraphicsQuality.HIGH) 1.0f else 0.55f
            particleScaleFactor = when {
                currentFps < 28f -> (base * 0.4f).coerceAtLeast(0.25f)
                currentFps < 45f -> base * 0.7f
                else -> base
            }
        }
    }
}
