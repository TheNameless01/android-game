package com.omar.boyandnimo.ui

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.Rectangle
import com.omar.boyandnimo.l10n.FontManager
import com.omar.boyandnimo.l10n.LocalizationManager
import com.omar.boyandnimo.model.Language
import com.omar.boyandnimo.model.TextSizeOption

/**
 * Reusable Pause menu overlay for active gameplay scenes.
 */
class PauseOverlay {
    var visible = false

    private val panel = Rectangle(420f, 150f, 440f, 420f)
    private val resumeBtn = Rectangle(465f, 422f, 350f, 56f)
    private val settingsBtn = Rectangle(465f, 352f, 350f, 56f)
    private val restartBtn = Rectangle(465f, 282f, 350f, 56f)
    private val mainMenuBtn = Rectangle(465f, 212f, 350f, 56f)

    enum class Action { NONE, RESUME, SETTINGS, RESTART_SCENE, MAIN_MENU }

    fun handleTap(x: Float, y: Float): Action {
        if (!visible) return Action.NONE
        return when {
            resumeBtn.contains(x, y) -> Action.RESUME
            settingsBtn.contains(x, y) -> Action.SETTINGS
            restartBtn.contains(x, y) -> Action.RESTART_SCENE
            mainMenuBtn.contains(x, y) -> Action.MAIN_MENU
            !panel.contains(x, y) -> Action.RESUME
            else -> Action.NONE
        }
    }

    fun draw(batch: SpriteBatch, pixel: Texture, fonts: FontManager, language: Language) {
        if (!visible) return
        batch.color = UiTheme.SCRIM
        batch.draw(pixel, 0f, 0f, UiTheme.WIDTH, UiTheme.HEIGHT)
        batch.setColor(1f, 1f, 1f, 1f)

        UiDrawer.drawPanel(batch, pixel, panel.x, panel.y, panel.width, panel.height, UiTheme.PANEL_NIGHT, UiTheme.BORDER_GOLD, 2.5f)
        fonts.drawTextLine(
            batch = batch,
            logicalText = LocalizationManager.text("pause.header", language),
            x = panel.x + 20f,
            y = panel.y + panel.height - 28f,
            width = panel.width - 40f,
            language = language,
            style = FontManager.TextStyle.TITLE,
            color = UiTheme.TEXT_GOLD,
            center = true,
            scale = 0.78f
        )

        UiDrawer.drawButton(batch, pixel, fonts, resumeBtn, LocalizationManager.text("pause.resume", language), language, warmAccent = true)
        UiDrawer.drawButton(batch, pixel, fonts, settingsBtn, LocalizationManager.text("pause.settings", language), language)
        UiDrawer.drawButton(batch, pixel, fonts, restartBtn, LocalizationManager.text("pause.restart_scene", language), language)
        UiDrawer.drawButton(batch, pixel, fonts, mainMenuBtn, LocalizationManager.text("pause.main_menu", language), language)
    }
}

/**
 * Reusable confirmation modal for destructive or exit actions (New Game overwrite, Reset Save, Exit).
 */
class ConfirmDialog {
    var visible = false
        private set
    private var titleKey = ""
    private var bodyKey = ""
    private var confirmKey = ""
    private var cancelKey = "menu.confirm_cancel"
    private var onConfirmAction: (() -> Unit)? = null

    private val panel = Rectangle(330f, 190f, 620f, 320f)
    private val confirmBtn = Rectangle(370f, 222f, 245f, 56f)
    private val cancelBtn = Rectangle(665f, 222f, 245f, 56f)

    fun show(
        titleKey: String,
        bodyKey: String,
        confirmKey: String,
        cancelKey: String = "menu.confirm_cancel",
        onConfirm: () -> Unit
    ) {
        this.titleKey = titleKey
        this.bodyKey = bodyKey
        this.confirmKey = confirmKey
        this.cancelKey = cancelKey
        this.onConfirmAction = onConfirm
        visible = true
    }

    fun dismiss() {
        visible = false
        onConfirmAction = null
    }

    fun handleTap(x: Float, y: Float, onUiTap: () -> Unit): Boolean {
        if (!visible) return false
        when {
            confirmBtn.contains(x, y) -> {
                onUiTap()
                val action = onConfirmAction
                dismiss()
                action?.invoke()
            }
            cancelBtn.contains(x, y) || !panel.contains(x, y) -> {
                onUiTap()
                dismiss()
            }
        }
        return true
    }

    fun draw(batch: SpriteBatch, pixel: Texture, fonts: FontManager, language: Language) {
        if (!visible) return
        batch.color = UiTheme.SCRIM
        batch.draw(pixel, 0f, 0f, UiTheme.WIDTH, UiTheme.HEIGHT)
        batch.setColor(1f, 1f, 1f, 1f)

        UiDrawer.drawPanel(batch, pixel, panel.x, panel.y, panel.width, panel.height, UiTheme.PANEL_NIGHT, UiTheme.BORDER_GOLD, 2.5f)
        fonts.drawTextLine(
            batch = batch,
            logicalText = LocalizationManager.text(titleKey, language),
            x = panel.x + 24f,
            y = panel.y + panel.height - 32f,
            width = panel.width - 48f,
            language = language,
            style = FontManager.TextStyle.UI_BOLD,
            color = UiTheme.TEXT_GOLD,
            center = true,
            scale = 1.05f
        )
        fonts.drawWrappedParagraph(
            batch = batch,
            logicalText = LocalizationManager.text(bodyKey, language),
            x = panel.x + 34f,
            topY = panel.y + panel.height - 96f,
            maxWidth = panel.width - 68f,
            language = language,
            style = FontManager.TextStyle.STORY,
            color = UiTheme.TEXT_CREAM,
            textSize = TextSizeOption.MEDIUM,
            center = true
        )

        UiDrawer.drawButton(batch, pixel, fonts, confirmBtn, LocalizationManager.text(confirmKey, language), language, warmAccent = true, scale = 0.9f)
        UiDrawer.drawButton(batch, pixel, fonts, cancelBtn, LocalizationManager.text(cancelKey, language), language, scale = 0.9f)
    }
}
