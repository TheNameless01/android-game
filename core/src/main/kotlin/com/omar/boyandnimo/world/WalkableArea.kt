package com.omar.boyandnimo.world

import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2

/**
 * Defines walkable floor bounds and obstacle exclusions for 2D side-view scenes.
 */
class WalkableArea(
    val minX: Float,
    val maxX: Float,
    val minY: Float,
    val maxY: Float,
    private val blockedZones: List<Rectangle> = emptyList()
) {
    fun clampPoint(x: Float, y: Float): Vector2 {
        var cx = MathUtils.clamp(x, minX, maxX)
        var cy = MathUtils.clamp(y, minY, maxY)

        for (zone in blockedZones) {
            if (zone.contains(cx, cy)) {
                val distBottom = kotlin.math.abs(cy - zone.y)
                val distTop = kotlin.math.abs((zone.y + zone.height) - cy)
                val distLeft = kotlin.math.abs(cx - zone.x)
                val distRight = kotlin.math.abs((zone.x + zone.width) - cx)
                when (minOf(distBottom, distTop, distLeft, distRight)) {
                    distBottom -> cy = zone.y - 2f
                    distTop -> cy = zone.y + zone.height + 2f
                    distLeft -> cx = zone.x - 2f
                    else -> cx = zone.x + zone.width + 2f
                }
                cx = MathUtils.clamp(cx, minX, maxX)
                cy = MathUtils.clamp(cy, minY, maxY)
            }
        }
        return Vector2(cx, cy)
    }
}
