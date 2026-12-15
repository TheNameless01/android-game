package com.omar.boyandnimo.ui

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.Rectangle
import com.omar.boyandnimo.l10n.FontManager
import com.omar.boyandnimo.l10n.LocalizationManager
import com.omar.boyandnimo.model.Language
import com.omar.boyandnimo.model.TextSizeOption

data class DialogueLine(
    val speakerKey: String,
    val textKey: String
)

/**
 * Storybook dialogue and narration box with speaker badge, typewriter reveal,
 * tap-to-complete/advance, adjustable text size, and LTR/RTL layout support.
 */
class DialogueBox {
    private val queue = ArrayDeque<DialogueLine>()
    private var current: DialogueLine? = null
    private var revealedChars = 0f
    private var fullyRevealed = false
    private var onQueueFinished: (() -> Unit)? = null

    val boxBounds = Rectangle(
        UiTheme.SAFE_X + 60f,
        UiTheme.SAFE_Y + 12f,
        UiTheme.WIDTH - (UiTheme.SAFE_X + 60f) * 2f,
        158f
    )

    val isActive: Boolean get() = current != null

    fun show(lines: List<DialogueLine>, onFinished: (() -> Unit)? = null) {
        queue.clear()
        queue.addAll(lines)
        onQueueFinished = onFinished
        advanceToNext()
    }

    fun showSingle(speakerKey: String, textKey: String, onFinished: (() -> Unit)? = null) {
        show(listOf(DialogueLine(speakerKey, textKey)), onFinished)
    }

    fun clear() {
        queue.clear()
        current = null
        onQueueFinished = null
    }

    fun update(delta: Float, language: Language) {
        val active = current ?: return
        val fullText = LocalizationManager.text(active.textKey, language)
        if (!fullyRevealed) {
            revealedChars += delta * 52f
            if (revealedChars >= fullText.length) {
                revealedChars = fullText.length.toFloat()
                fullyRevealed = true
            }
        }
    }

    fun handleTap(language: Language): Boolean {
        val active = current ?: return false
        val fullText = LocalizationManager.text(active.textKey, language)
        if (!fullyRevealed) {
            revealedChars = fullText.length.toFloat()
            fullyRevealed = true
            return true
        }
        advanceToNext()
        return true
    }

    private fun advanceToNext() {
        if (queue.isEmpty()) {
            current = null
            val callback = onQueueFinished
            onQueueFinished = null
            callback?.invoke()
        } else {
            current = queue.removeFirst()
            revealedChars = 0f
            fullyRevealed = false
        }
    }

    fun draw(
        batch: SpriteBatch,
        pixel: Texture,
        fonts: FontManager,
        language: Language,
        textSize: TextSizeOption
    ) {
        val active = current ?: return
        val speakerName = LocalizationManager.text(active.speakerKey, language)
        val fullText = LocalizationManager.text(active.textKey, language)
        val visibleChars = revealedChars.toInt().coerceIn(0, fullText.length)

        UiDrawer.drawPanel(
            batch, pixel,
            boxBounds.x, boxBounds.y, boxBounds.width, boxBounds.height,
            UiTheme.PANEL_NIGHT, UiTheme.BORDER_GOLD, 2.5f
        )

        // Speaker nameplate pinned above top-left (EN) or top-right (AR)
        val badgeW = 210f
        val badgeH = 38f
        val badgeX = if (language.isRtl) {
            boxBounds.x + boxBounds.width - badgeW - 18f
        } else {
            boxBounds.x + 18f
        }
        val badgeY = boxBounds.y + boxBounds.height - 14f
        UiDrawer.drawPanel(
            batch, pixel,
            badgeX, badgeY, badgeW, badgeH,
            UiTheme.BTN_WARM, UiTheme.TEXT_GOLD, 2f
        )
        fonts.drawTextLine(
            batch = batch,
            logicalText = speakerName,
            x = badgeX + 8f,
            y = badgeY + badgeH * 0.5f + 9f,
            width = badgeW - 16f,
            language = language,
            style = FontManager.TextStyle.UI_BOLD,
            color = UiTheme.TEXT_CREAM,
            center = true,
            scale = 0.88f
        )

        // Story / dialogue body text: use smooth fade reveal on RTL Arabic to keep shaping/cache intact
        val textPadX = 28f
        val bodyColor = if (language.isRtl && !fullyRevealed) {
            val alpha = (revealedChars / 18f).coerceIn(0.18f, 1f)
            com.badlogic.gdx.graphics.Color(UiTheme.TEXT_CREAM.r, UiTheme.TEXT_CREAM.g, UiTheme.TEXT_CREAM.b, alpha)
        } else {
            UiTheme.TEXT_CREAM
        }
        val charsToRender = if (language.isRtl) fullText.length else visibleChars
        fonts.drawWrappedParagraph(
            batch = batch,
            logicalText = fullText,
            x = boxBounds.x + textPadX,
            topY = boxBounds.y + boxBounds.height - 32f,
            maxWidth = boxBounds.width - textPadX * 2f,
            language = language,
            style = FontManager.TextStyle.STORY,
            color = bodyColor,
            textSize = textSize,
            center = false,
            maxCharsVisible = charsToRender
        )

        if (fullyRevealed) {
            val prompt = LocalizationManager.text("hud.tap_to_continue", language)
            val promptX = if (language.isRtl) boxBounds.x + 22f else boxBounds.x + boxBounds.width - 280f
            fonts.drawTextLine(
                batch = batch,
                logicalText = prompt,
                x = promptX,
                y = boxBounds.y + 24f,
                width = 256f,
                language = if (language.isRtl) Language.AR else Language.EN,
                style = FontManager.TextStyle.UI_SMALL,
                color = UiTheme.TEXT_GOLD,
                center = false,
                scale = 0.85f
            )
        }
    }
}
