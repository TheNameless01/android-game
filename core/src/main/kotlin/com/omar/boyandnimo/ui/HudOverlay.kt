package com.omar.boyandnimo.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.Rectangle
import com.omar.boyandnimo.hint.HintManager
import com.omar.boyandnimo.l10n.FontManager
import com.omar.boyandnimo.l10n.LocalizationManager
import com.omar.boyandnimo.model.GameSaveData
import com.omar.boyandnimo.model.Language
import com.omar.boyandnimo.model.SceneId
import com.omar.boyandnimo.model.TextSizeOption

/**
 * Top safe-area HUD overlay: Pause button, progressive Lightbulb Hint button,
 * floating clue banner, and subtle auto-save confirmation toast.
 */
class HudOverlay(private val hintManager: HintManager) {
    val pauseBounds = Rectangle(UiTheme.WIDTH - UiTheme.SAFE_X - 128f, UiTheme.HEIGHT - UiTheme.SAFE_Y - 52f, 128f, 50f)
    val hintBounds = Rectangle(UiTheme.WIDTH - UiTheme.SAFE_X - 270f, UiTheme.HEIGHT - UiTheme.SAFE_Y - 52f, 128f, 50f)

    private var activeHintText: String? = null
    private var activeHintHeader: String? = null
    private var hintBannerTimer = 0f
    private var savedToastTimer = 0f

    fun showSavedToast() {
        savedToastTimer = 2.1f
    }

    fun clearHintBanner() {
        hintBannerTimer = 0f
        activeHintText = null
        activeHintHeader = null
    }

    fun update(delta: Float) {
        if (hintBannerTimer > 0f) {
            hintBannerTimer = (hintBannerTimer - delta).coerceAtLeast(0f)
            if (hintBannerTimer == 0f) {
                activeHintText = null
                activeHintHeader = null
            }
        }
        if (savedToastTimer > 0f) {
            savedToastTimer = (savedToastTimer - delta).coerceAtLeast(0f)
        }
    }

    fun handleTap(
        x: Float,
        y: Float,
        scene: SceneId,
        save: GameSaveData,
        language: Language,
        hintsEnabled: Boolean,
        onPauseTapped: () -> Unit,
        onHintTapped: () -> Unit
    ): Boolean {
        if (pauseBounds.contains(x, y)) {
            onPauseTapped()
            return true
        }
        if (hintsEnabled && hintBounds.contains(x, y)) {
            val (level, key) = hintManager.nextHintKey(scene, save)
            activeHintHeader = LocalizationManager.format("hud.hint_level", language, level)
            activeHintText = LocalizationManager.text(key, language)
            hintBannerTimer = 6.5f
            onHintTapped()
            return true
        }
        return false
    }

    fun draw(
        batch: SpriteBatch,
        pixel: Texture,
        fonts: FontManager,
        language: Language,
        hintsEnabled: Boolean
    ) {
        if (hintsEnabled) {
            UiDrawer.drawButton(
                batch = batch,
                pixel = pixel,
                fonts = fonts,
                bounds = hintBounds,
                label = LocalizationManager.text("hud.hint", language),
                language = language,
                highlighted = hintBannerTimer > 0f,
                scale = 0.88f
            )
        }

        UiDrawer.drawButton(
            batch = batch,
            pixel = pixel,
            fonts = fonts,
            bounds = pauseBounds,
            label = LocalizationManager.text("hud.pause", language),
            language = language,
            scale = 0.88f
        )

        if (savedToastTimer > 0f) {
            val alpha = (savedToastTimer / 0.5f).coerceIn(0f, 1f)
            val toastX = UiTheme.SAFE_X
            val toastY = UiTheme.HEIGHT - UiTheme.SAFE_Y - 46f
            UiDrawer.drawPanel(
                batch, pixel, toastX, toastY, 215f, 40f,
                Color(0.08f, 0.14f, 0.22f, 0.82f * alpha),
                Color(0.91f, 0.75f, 0.42f, 0.75f * alpha),
                1.5f
            )
            fonts.drawTextLine(
                batch = batch,
                logicalText = LocalizationManager.text("hud.saved", language),
                x = toastX + 10f,
                y = toastY + 28f,
                width = 195f,
                language = language,
                style = FontManager.TextStyle.UI_SMALL,
                color = Color(0.98f, 0.90f, 0.62f, alpha),
                center = true,
                scale = 0.86f
            )
        }

        val hintMsg = activeHintText
        val hintHead = activeHintHeader
        if (hintBannerTimer > 0f && hintMsg != null && hintHead != null) {
            val bw = 720f
            val bh = 112f
            val bx = (UiTheme.WIDTH - bw) / 2f
            val by = UiTheme.HEIGHT - UiTheme.SAFE_Y - 172f
            UiDrawer.drawPanel(batch, pixel, bx, by, bw, bh, UiTheme.PANEL_NIGHT, UiTheme.TEXT_GOLD, 2f)
            fonts.drawTextLine(
                batch = batch,
                logicalText = hintHead,
                x = bx + 20f,
                y = by + bh - 16f,
                width = bw - 40f,
                language = language,
                style = FontManager.TextStyle.UI_BOLD,
                color = UiTheme.TEXT_GOLD,
                center = true,
                scale = 0.85f
            )
            fonts.drawWrappedParagraph(
                batch = batch,
                logicalText = hintMsg,
                x = bx + 22f,
                topY = by + bh - 46f,
                maxWidth = bw - 44f,
                language = language,
                style = FontManager.TextStyle.STORY,
                color = UiTheme.TEXT_CREAM,
                textSize = TextSizeOption.SMALL,
                center = true
            )
        }
    }
}
