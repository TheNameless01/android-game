package com.omar.boyandnimo.ecs

import com.badlogic.gdx.math.Vector2
import com.omar.boyandnimo.world.WalkableArea
import kotlin.math.hypot
import kotlin.math.sin

enum class BoyAnimState {
    IDLE,
    WALK,
    INTERACT,
    SLEEPING
}

/**
 * Point-and-click movement controller for the Boy.
 * Handles smooth walking, direction changes, idle breathing/blinking,
 * stopping positions, and automatic approach-then-interact callbacks.
 */
class BoyController(
    startX: Float,
    startY: Float,
    var facingRight: Boolean = true
) {
    val position = Vector2(startX, startY)
    private val target = Vector2(startX, startY)
    private var moving = false
    private var walkSpeed = 230f

    var animState: BoyAnimState = BoyAnimState.IDLE
        private set

    var stateTime: Float = 0f
        private set
    var blinkActive: Boolean = false
        private set

    private var blinkTimer = 2.6f
    private var interactTimer = 0f
    private var footstepTimer = 0f
    private var onArrival: (() -> Unit)? = null

    fun setPosition(x: Float, y: Float, facingRight: Boolean) {
        position.set(x, y)
        target.set(x, y)
        this.facingRight = facingRight
        moving = false
        animState = BoyAnimState.IDLE
        onArrival = null
    }

    fun setSleeping() {
        moving = false
        onArrival = null
        animState = BoyAnimState.SLEEPING
        stateTime = 0f
    }

    fun walkTo(
        destX: Float,
        destY: Float,
        walkableArea: WalkableArea,
        faceRightOnArrival: Boolean? = null,
        arrivalAction: (() -> Unit)? = null
    ) {
        if (animState == BoyAnimState.SLEEPING) return
        val clamped = walkableArea.clampPoint(destX, destY)
        target.set(clamped)
        onArrival = {
            if (faceRightOnArrival != null) {
                facingRight = faceRightOnArrival
            }
            arrivalAction?.invoke()
        }
        val dist = hypot((target.x - position.x).toDouble(), (target.y - position.y).toDouble())
        if (dist < 10.0) {
            moving = false
            animState = BoyAnimState.IDLE
            onArrival?.invoke()
            onArrival = null
        } else {
            moving = true
            animState = BoyAnimState.WALK
        }
    }

    fun triggerInteractGesture(duration: Float = 0.55f) {
        moving = false
        animState = BoyAnimState.INTERACT
        interactTimer = duration
        stateTime = 0f
    }

    fun update(delta: Float, onFootstep: (() -> Unit)? = null) {
        stateTime += delta

        // Natural blinking cycle during idle/interact
        blinkTimer -= delta
        if (blinkTimer <= 0f) {
            blinkActive = !blinkActive
            blinkTimer = if (blinkActive) 0.14f else (2.4f + (stateTime % 1.9f))
        }

        if (animState == BoyAnimState.SLEEPING) return

        if (animState == BoyAnimState.INTERACT) {
            interactTimer -= delta
            if (interactTimer <= 0f) {
                animState = BoyAnimState.IDLE
            }
            return
        }

        if (!moving) {
            animState = BoyAnimState.IDLE
            return
        }

        val dx = target.x - position.x
        val dy = target.y - position.y
        val dist = hypot(dx.toDouble(), dy.toDouble()).toFloat()

        if (kotlin.math.abs(dx) > 4f) {
            facingRight = dx > 0f
        }

        val step = walkSpeed * delta
        if (dist <= step || dist < 6f) {
            position.set(target)
            moving = false
            animState = BoyAnimState.IDLE
            val action = onArrival
            onArrival = null
            action?.invoke()
        } else {
            position.x += (dx / dist) * step
            position.y += (dy / dist) * step
            animState = BoyAnimState.WALK
            footstepTimer -= delta
            if (footstepTimer <= 0f) {
                footstepTimer = 0.36f
                onFootstep?.invoke()
            }
        }
    }

    /** Subtle breathing vertical scale for idle life */
    fun breathingScaleY(): Float =
        if (animState == BoyAnimState.IDLE) 1.0f + sin(stateTime * 2.6f) * 0.015f else 1.0f

    /** Depth-based perspective scale so walking deeper into the room gently scales character */
    fun depthScale(minY: Float, maxY: Float): Float {
        val t = ((position.y - minY) / (maxY - minY).coerceAtLeast(1f)).coerceIn(0f, 1f)
        return 1.04f - t * 0.14f
    }
}
