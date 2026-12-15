package com.omar.boyandnimo.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.FitViewport
import com.omar.boyandnimo.BackHandler
import com.omar.boyandnimo.BoyAndNimoGame
import com.omar.boyandnimo.l10n.FontManager
import com.omar.boyandnimo.l10n.LocalizationManager
import com.omar.boyandnimo.model.Language
import com.omar.boyandnimo.model.TextSizeOption
import com.omar.boyandnimo.ui.UiDrawer
import com.omar.boyandnimo.ui.UiTheme

/**
 * Credits & StarB Dedication screen faithfully attributing MOUSSAOUI OMAR,
 * AI assistance, and preserving the exact English dedication to StarB.
 */
class CreditsScreen(private val game: BoyAndNimoGame) : ScreenAdapter(), BackHandler {
    private val viewport = FitViewport(UiTheme.WIDTH, UiTheme.HEIGHT)
    private val touchVec = Vector2()

    private val backBtn = Rectangle(UiTheme.SAFE_X, UiTheme.HEIGHT - UiTheme.SAFE_Y - 52f, 250f, 50f)
    private val dedicationToggleBtn = Rectangle(450f, 70f, 380f, 54f)
    private var showDedication = false

    override fun show() {
        Gdx.input.inputProcessor = object : InputAdapter() {
            override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                viewport.unproject(touchVec.set(screenX.toFloat(), screenY.toFloat()))
                handleTap(touchVec.x, touchVec.y)
                return true
            }

            override fun keyDown(keycode: Int): Boolean {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    return onBackPressed()
                }
                return false
            }
        }
    }

    private fun handleTap(x: Float, y: Float) {
        when {
            backBtn.contains(x, y) -> {
                game.playUiTap()
                if (showDedication) showDedication = false else game.openMainMenu()
            }
            dedicationToggleBtn.contains(x, y) -> {
                game.playUiTap()
                showDedication = !showDedication
            }
        }
    }

    override fun onBackPressed(): Boolean {
        if (showDedication) {
            showDedication = false
            return true
        }
        game.openMainMenu()
        return true
    }

    override fun render(delta: Float) {
        ScreenUtils.clear(0.03f, 0.05f, 0.11f, 1f)
        viewport.apply()
        val batch = game.batch
        batch.projectionMatrix = viewport.camera.combined
        batch.begin()

        game.assets.getTexture("generated/ui/credits_boy_nimo_finale.png")?.let { bg ->
            batch.setColor(0.55f, 0.58f, 0.65f, 1f)
            batch.draw(bg, 0f, 0f, UiTheme.WIDTH, UiTheme.HEIGHT)
            batch.setColor(1f, 1f, 1f, 1f)
        }

        val lang = game.currentLanguage()
        val backLabel = if (showDedication) {
            LocalizationManager.text("chapters.back", lang)
        } else {
            LocalizationManager.text("credits.back_menu", lang)
        }
        UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, backBtn, backLabel, lang, scale = 0.82f)

        if (!showDedication) {
            UiDrawer.drawPanel(batch, game.pixelTexture, 270f, 148f, 740f, 456f, Color(0.05f, 0.08f, 0.16f, 0.88f), UiTheme.BORDER_GOLD, 2.5f)
            game.fonts.drawTextLine(batch, LocalizationManager.text("credits.header", lang), 290f, 568f, 700f, lang, FontManager.TextStyle.TITLE, UiTheme.TEXT_GOLD, center = true, scale = 0.82f)
            game.fonts.drawTextLine(batch, LocalizationManager.text("credits.role_creator", lang), 290f, 476f, 700f, lang, FontManager.TextStyle.STORY, UiTheme.TEXT_CREAM, center = true, scale = 1.0f)
            game.fonts.drawTextLine(batch, LocalizationManager.text("credits.author", lang), 290f, 424f, 700f, Language.EN, FontManager.TextStyle.TITLE, UiTheme.TEXT_GOLD, center = true, scale = 0.86f)
            game.fonts.drawTextLine(batch, LocalizationManager.text("credits.ai_note", lang), 290f, 344f, 700f, lang, FontManager.TextStyle.STORY, UiTheme.TEXT_MUTED, center = true, scale = 0.96f)
            game.fonts.drawTextLine(batch, LocalizationManager.text("credits.special_thanks", lang), 290f, 278f, 700f, lang, FontManager.TextStyle.STORY, UiTheme.TEXT_CREAM, center = true, scale = 0.98f)
            game.fonts.drawTextLine(batch, LocalizationManager.text("credits.starb", lang), 290f, 224f, 700f, Language.EN, FontManager.TextStyle.TITLE, Color(1f, 0.72f, 0.78f, 1f), center = true, scale = 0.78f)

            UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, dedicationToggleBtn, LocalizationManager.text("credits.dedication_btn", lang), lang, warmAccent = true, scale = 0.88f)
        } else {
            // Preserved StarB dedication — strictly displayed in English regardless of selected UI language
            UiDrawer.drawPanel(batch, game.pixelTexture, 210f, 138f, 860f, 495f, Color(0.06f, 0.08f, 0.15f, 0.93f), UiTheme.TEXT_GOLD, 2.5f)
            game.fonts.drawWrappedParagraph(
                batch = batch,
                logicalText = LocalizationManager.STARB_DEDICATION_ENGLISH,
                x = 250f,
                topY = 602f,
                maxWidth = 780f,
                language = Language.EN,
                style = FontManager.TextStyle.STORY,
                color = UiTheme.TEXT_CREAM,
                textSize = TextSizeOption.SMALL,
                center = true
            )
            UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, dedicationToggleBtn, LocalizationManager.text("chapters.back", lang), lang, scale = 0.88f)
        }

        batch.end()
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }
}
