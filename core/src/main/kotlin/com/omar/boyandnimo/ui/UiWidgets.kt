package com.omar.boyandnimo.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.Rectangle
import com.omar.boyandnimo.l10n.FontManager
import com.omar.boyandnimo.model.Language

/**
 * Storybook UI primitives built on a crisp 1x1 white pixel texture + FreeType BitmapFonts.
 * Coordinates operate in 1280x720 virtual landscape space with safe-area margins for Android cutouts.
 */
object UiTheme {
    const val WIDTH = 1280f
    const val HEIGHT = 720f
    const val SAFE_X = 36f
    const val SAFE_Y = 24f

    val PANEL_DARK = Color(0.08f, 0.12f, 0.22f, 0.90f)
    val PANEL_NIGHT = Color(0.05f, 0.08f, 0.16f, 0.94f)
    val BORDER_GOLD = Color(0.91f, 0.75f, 0.42f, 0.92f)
    val BORDER_SOFT = Color(0.45f, 0.58f, 0.78f, 0.55f)
    val BTN_IDLE = Color(0.14f, 0.20f, 0.34f, 0.92f)
    val BTN_ACTIVE = Color(0.24f, 0.36f, 0.52f, 0.96f)
    val BTN_WARM = Color(0.65f, 0.34f, 0.18f, 0.95f)
    val BTN_DISABLED = Color(0.11f, 0.14f, 0.21f, 0.65f)
    val TEXT_CREAM = Color(0.98f, 0.95f, 0.87f, 1f)
    val TEXT_GOLD = Color(0.98f, 0.84f, 0.48f, 1f)
    val TEXT_MUTED = Color(0.70f, 0.76f, 0.86f, 0.9f)
    val SCRIM = Color(0.02f, 0.04f, 0.09f, 0.72f)
}

object UiDrawer {

    fun drawPanel(
        batch: SpriteBatch,
        pixel: Texture,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        fill: Color = UiTheme.PANEL_DARK,
        border: Color = UiTheme.BORDER_GOLD,
        borderPx: Float = 2f
    ) {
        batch.color = fill
        batch.draw(pixel, x, y, w, h)

        batch.color = border
        batch.draw(pixel, x, y + h - borderPx, w, borderPx) // top
        batch.draw(pixel, x, y, w, borderPx)                  // bottom
        batch.draw(pixel, x, y, borderPx, h)                  // left
        batch.draw(pixel, x + w - borderPx, y, borderPx, h)   // right
        batch.setColor(1f, 1f, 1f, 1f)
    }

    fun drawButton(
        batch: SpriteBatch,
        pixel: Texture,
        fonts: FontManager,
        bounds: Rectangle,
        label: String,
        language: Language,
        enabled: Boolean = true,
        highlighted: Boolean = false,
        warmAccent: Boolean = false,
        scale: Float = 1.0f
    ) {
        val fill = when {
            !enabled -> UiTheme.BTN_DISABLED
            warmAccent -> UiTheme.BTN_WARM
            highlighted -> UiTheme.BTN_ACTIVE
            else -> UiTheme.BTN_IDLE
        }
        val border = when {
            !enabled -> UiTheme.BORDER_SOFT
            highlighted || warmAccent -> UiTheme.TEXT_GOLD
            else -> UiTheme.BORDER_GOLD
        }
        drawPanel(batch, pixel, bounds.x, bounds.y, bounds.width, bounds.height, fill, border, 2f)

        val textColor = if (enabled) UiTheme.TEXT_CREAM else UiTheme.TEXT_MUTED
        val lineY = bounds.y + bounds.height * 0.5f + 10f * scale
        fonts.drawTextLine(
            batch = batch,
            logicalText = label,
            x = bounds.x + 12f,
            y = lineY,
            width = bounds.width - 24f,
            language = language,
            style = FontManager.TextStyle.UI_BOLD,
            color = textColor,
            center = true,
            scale = scale
        )
    }

    fun drawSlider(
        batch: SpriteBatch,
        pixel: Texture,
        bounds: Rectangle,
        value: Float
    ) {
        val clamped = value.coerceIn(0f, 1f)
        val trackH = 10f
        val trackY = bounds.y + (bounds.height - trackH) / 2f

        batch.color = Color(0.18f, 0.24f, 0.36f, 0.95f)
        batch.draw(pixel, bounds.x, trackY, bounds.width, trackH)

        batch.color = UiTheme.BORDER_GOLD
        batch.draw(pixel, bounds.x, trackY, bounds.width * clamped, trackH)

        val knobW = 20f
        val knobH = 30f
        val knobX = (bounds.x + bounds.width * clamped - knobW / 2f)
            .coerceIn(bounds.x, bounds.x + bounds.width - knobW)
        val knobY = bounds.y + (bounds.height - knobH) / 2f

        batch.color = UiTheme.TEXT_CREAM
        batch.draw(pixel, knobX, knobY, knobW, knobH)
        batch.setColor(1f, 1f, 1f, 1f)
    }
}
