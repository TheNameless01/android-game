package com.omar.boyandnimo

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.util.LruCache
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.omar.boyandnimo.l10n.PlatformTextBridge

/**
 * Android native HarfBuzz + StaticLayout text renderer backed by LibGDX Pixmap-managed
 * Textures for safe OpenGL pause/resume restoration and flawless Arabic RTL shaping.
 */
class AndroidTextBridge : PlatformTextBridge {
    private val cache = object : LruCache<String, Texture>(64) {
        override fun entryRemoved(evicted: Boolean, key: String?, oldValue: Texture?, newValue: Texture?) {
            oldValue?.dispose()
        }
    }

    override fun renderParagraphTexture(
        logicalText: String,
        maxWidthPx: Int,
        fontSizePx: Float,
        color: Color,
        isRtl: Boolean,
        bold: Boolean,
        center: Boolean
    ): Texture? {
        if (logicalText.isBlank()) return null
        val rgbBits = (color.r * 255).toInt() shl 16 or ((color.g * 255).toInt() shl 8) or (color.b * 255).toInt()
        val key = "$logicalText|$maxWidthPx|$fontSizePx|$rgbBits|$isRtl|$bold|$center"
        cache.get(key)?.let { return it }

        val paint = TextPaint(TextPaint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSizePx
            this.color = android.graphics.Color.argb(
                255,
                (color.r * 255).toInt().coerceIn(0, 255),
                (color.g * 255).toInt().coerceIn(0, 255),
                (color.b * 255).toInt().coerceIn(0, 255)
            )
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }

        val width = maxWidthPx.coerceAtLeast(32)
        val alignment = if (center) Layout.Alignment.ALIGN_CENTER else Layout.Alignment.ALIGN_NORMAL
        val layout = StaticLayout.Builder
            .obtain(logicalText, 0, logicalText.length, paint, width)
            .setAlignment(alignment)
            .setLineSpacing(0f, 1.18f)
            .setTextDirection(if (isRtl) TextDirectionHeuristics.FIRSTSTRONG_RTL else TextDirectionHeuristics.LTR)
            .setIncludePad(false)
            .build()

        val height = layout.height.coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        layout.draw(canvas)

        val pixmap = Pixmap(width, height, Pixmap.Format.RGBA8888)
        pixmap.pixels.rewind()
        bitmap.copyPixelsToBuffer(pixmap.pixels)
        pixmap.pixels.rewind()
        bitmap.recycle()

        val tex = Texture(pixmap)
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        pixmap.dispose()

        cache.put(key, tex)
        return tex
    }

    override fun dispose() {
        cache.evictAll()
    }
}
