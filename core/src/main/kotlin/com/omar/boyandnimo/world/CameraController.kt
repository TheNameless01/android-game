package com.omar.boyandnimo.world

import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.math.MathUtils

/**
 * Smooth cinematic 2D side-view camera supporting deadzone following,
 * world-bound clamping, and gentle cutscene zoom/pan interpolation.
 */
class CameraController(
    val viewportWidth: Float = 1280f,
    val viewportHeight: Float = 720f
) {
    val camera = OrthographicCamera(viewportWidth, viewportHeight)

    private var worldWidth = 1920f
    private var worldHeight = 720f
    private var targetZoom = 1.0f
    private var manualFocusX: Float? = null
    private var manualFocusY: Float? = null

    fun setWorldBounds(width: Float, height: Float) {
        worldWidth = width.coerceAtLeast(viewportWidth)
        worldHeight = height.coerceAtLeast(viewportHeight)
        camera.position.set(viewportWidth / 2f, viewportHeight / 2f, 0f)
        camera.zoom = 1.0f
        targetZoom = 1.0f
        manualFocusX = null
        manualFocusY = null
        camera.update()
    }

    fun snapTo(focusX: Float, focusY: Float = viewportHeight / 2f) {
        val halfW = (viewportWidth * camera.zoom) / 2f
        val halfH = (viewportHeight * camera.zoom) / 2f
        camera.position.x = MathUtils.clamp(focusX, halfW, (worldWidth - halfW).coerceAtLeast(halfW))
        camera.position.y = MathUtils.clamp(focusY, halfH, (worldHeight - halfH).coerceAtLeast(halfH))
        camera.update()
    }

    fun setCutsceneFocus(focusX: Float?, focusY: Float?, zoom: Float = 1.0f) {
        manualFocusX = focusX
        manualFocusY = focusY
        targetZoom = zoom.coerceIn(0.75f, 1.15f)
    }

    fun update(delta: Float, boyX: Float, boyY: Float) {
        camera.zoom = MathUtils.lerp(camera.zoom, targetZoom, (delta * 3.0f).coerceAtMost(1f))

        val halfW = (viewportWidth * camera.zoom) / 2f
        val halfH = (viewportHeight * camera.zoom) / 2f

        val desiredX = manualFocusX ?: run {
            val dx = boyX - camera.position.x
            val deadzone = 110f
            when {
                dx > deadzone -> boyX - deadzone
                dx < -deadzone -> boyX + deadzone
                else -> camera.position.x
            }
        }

        val desiredY = manualFocusY ?: (viewportHeight / 2f)

        val clampedX = MathUtils.clamp(desiredX, halfW, (worldWidth - halfW).coerceAtLeast(halfW))
        val clampedY = MathUtils.clamp(desiredY, halfH, (worldHeight - halfH).coerceAtLeast(halfH))

        val followLerp = (delta * 4.5f).coerceAtMost(1f)
        camera.position.x = MathUtils.lerp(camera.position.x, clampedX, followLerp)
        camera.position.y = MathUtils.lerp(camera.position.y, clampedY, followLerp)
        camera.update()
    }
}
