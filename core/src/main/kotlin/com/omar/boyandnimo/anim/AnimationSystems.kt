package com.omar.boyandnimo.anim

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.math.MathUtils
import kotlin.math.cos
import kotlin.math.sin

/**
 * Slices a horizontal sprite strip into TextureRegion frames and provides smooth frame selection.
 */
class SpriteStrip(texture: Texture, frameCount: Int, val frameDuration: Float = 0.14f) {
    val frames: Array<TextureRegion>

    init {
        val fw = texture.width / frameCount
        val fh = texture.height
        frames = Array(frameCount) { idx ->
            TextureRegion(texture, idx * fw, 0, fw, fh)
        }
    }

    fun frameAt(stateTime: Float, looping: Boolean = true): TextureRegion {
        val rawIdx = (stateTime / frameDuration).toInt()
        val idx = if (looping) rawIdx % frames.size else rawIdx.coerceAtMost(frames.size - 1)
        return frames[idx]
    }
}

/**
 * Ambient animated particles: floating fireflies, moonlit dust motes, and drifting trails.
 */
class AmbientParticles(
    private val worldWidth: Float,
    private val worldHeight: Float,
    maxParticles: Int,
    private val mode: ParticleMode
) {
    enum class ParticleMode { FIREFLIES, MOON_DUST }

    private data class Particle(
        var x: Float,
        var y: Float,
        var vx: Float,
        var vy: Float,
        var phase: Float,
        var radius: Float
    )

    private val particles = List(maxParticles) { idx ->
        Particle(
            x = MathUtils.random(40f, worldWidth - 40f),
            y = MathUtils.random(80f, worldHeight - 60f),
            vx = MathUtils.random(-14f, 14f),
            vy = MathUtils.random(-6f, 10f),
            phase = idx * 0.7f,
            radius = if (mode == ParticleMode.FIREFLIES) MathUtils.random(4f, 8f) else MathUtils.random(2.5f, 4.5f)
        )
    }

    private var elapsed = 0f

    fun update(delta: Float) {
        elapsed += delta
        for (p in particles) {
            p.x += (p.vx + sin(elapsed + p.phase) * 7f) * delta
            p.y += (p.vy + cos(elapsed * 0.8f + p.phase) * 5f) * delta
            if (p.x < 20f) p.x = worldWidth - 20f
            if (p.x > worldWidth - 20f) p.x = 20f
            if (p.y < 60f) p.y = worldHeight - 60f
            if (p.y > worldHeight - 50f) p.y = 60f
        }
    }

    fun draw(batch: SpriteBatch, pixelTex: Texture, densityScale: Float) {
        val count = (particles.size * densityScale).toInt().coerceAtLeast(1)
        for (i in 0 until count) {
            val p = particles[i]
            val pulse = 0.35f + 0.55f * ((sin(elapsed * 2.2f + p.phase) + 1f) * 0.5f)
            if (mode == ParticleMode.FIREFLIES) {
                batch.color = Color(1f, 0.86f, 0.38f, pulse * 0.28f)
                batch.draw(pixelTex, p.x - p.radius * 2f, p.y - p.radius * 2f, p.radius * 4f, p.radius * 4f)
                batch.color = Color(1f, 0.95f, 0.65f, pulse * 0.85f)
                batch.draw(pixelTex, p.x - p.radius * 0.6f, p.y - p.radius * 0.6f, p.radius * 1.2f, p.radius * 1.2f)
            } else {
                batch.color = Color(0.78f, 0.88f, 1f, pulse * 0.30f)
                batch.draw(pixelTex, p.x, p.y, p.radius, p.radius)
            }
        }
        batch.setColor(1f, 1f, 1f, 1f)
    }
}
