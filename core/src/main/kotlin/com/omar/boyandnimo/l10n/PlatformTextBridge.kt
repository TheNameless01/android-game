package com.omar.boyandnimo.l10n

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.utils.Disposable

/**
 * Optional Android native HarfBuzz/StaticLayout text-to-texture bridge.
 * Guarantees crisp connected Arabic RTL shaping on Android devices while allowing
 * pure-LibGDX FreeType + ArabicShaper fallback in headless or desktop environments.
 */
interface PlatformTextBridge : Disposable {
    fun renderParagraphTexture(
        logicalText: String,
        maxWidthPx: Int,
        fontSizePx: Float,
        color: Color,
        isRtl: Boolean,
        bold: Boolean = false,
        center: Boolean = false
    ): Texture?
}
