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
import com.omar.boyandnimo.anim.AmbientParticles
import com.omar.boyandnimo.anim.SpriteStrip
import com.omar.boyandnimo.audio.MusicTrack
import com.omar.boyandnimo.l10n.FontManager
import com.omar.boyandnimo.l10n.LocalizationManager
import com.omar.boyandnimo.ui.ConfirmDialog
import com.omar.boyandnimo.ui.UiDrawer
import com.omar.boyandnimo.ui.UiTheme
import kotlin.math.sin

/**
 * Animated storybook Main Menu featuring the glowing jungle clearing,
 * animated Explorer Boy and Nimo companion, fireflies, and save-aware navigation.
 */
class MainMenuScreen(private val game: BoyAndNimoGame) : ScreenAdapter(), BackHandler {
    private val viewport = FitViewport(UiTheme.WIDTH, UiTheme.HEIGHT)
    private val touchVec = Vector2()
    private val confirmDialog = ConfirmDialog()
    private val particles = AmbientParticles(UiTheme.WIDTH, UiTheme.HEIGHT, 28, AmbientParticles.ParticleMode.FIREFLIES)

    private var boyStrip: SpriteStrip? = null
    private var nimoStrip: SpriteStrip? = null
    private var elapsed = 0f

    // Menu buttons placed cleanly on the left while Explorer Boy + Nimo stand in the clearing center-right
    private val newGameBtn = Rectangle(72f, 404f, 320f, 56f)
    private val continueBtn = Rectangle(72f, 332f, 320f, 56f)
    private val chaptersBtn = Rectangle(72f, 260f, 320f, 56f)
    private val settingsBtn = Rectangle(72f, 188f, 320f, 56f)
    private val creditsBtn = Rectangle(72f, 116f, 320f, 56f)

    override fun show() {
        game.assets.getTexture("generated/sprites/boy_explorer_sheet.png")?.let {
            boyStrip = SpriteStrip(it, 6, 0.16f)
        }
        game.assets.getTexture("generated/sprites/nimo_companion_sheet.png")?.let {
            nimoStrip = SpriteStrip(it, 4, 0.18f)
        }
        game.audio.playMusic(MusicTrack.MAIN_MENU, looping = true)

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
        if (confirmDialog.handleTap(x, y) { game.playUiTap() }) return

        when {
            newGameBtn.contains(x, y) -> {
                game.playUiTap()
                if (game.saveData.hasActiveSave) {
                    confirmDialog.show(
                        titleKey = "menu.confirm_new_title",
                        bodyKey = "menu.confirm_new_body",
                        confirmKey = "menu.confirm_yes"
                    ) {
                        game.startNewGame()
                    }
                } else {
                    game.startNewGame()
                }
            }
            continueBtn.contains(x, y) && game.saveData.hasActiveSave -> {
                game.playUiTap()
                game.continueGame()
            }
            chaptersBtn.contains(x, y) -> {
                game.playUiTap()
                game.openChapterSelect()
            }
            settingsBtn.contains(x, y) -> {
                game.playUiTap()
                game.openSettings(null)
            }
            creditsBtn.contains(x, y) -> {
                game.playUiTap()
                game.openCredits()
            }
        }
    }

    override fun onBackPressed(): Boolean {
        if (confirmDialog.visible) {
            confirmDialog.dismiss()
            return true
        }
        confirmDialog.show(
            titleKey = "menu.confirm_exit_title",
            bodyKey = "menu.confirm_exit_body",
            confirmKey = "menu.exit"
        ) {
            Gdx.app.exit()
        }
        return true
    }

    override fun render(delta: Float) {
        elapsed += delta
        game.performance.update(delta)
        particles.update(delta)

        ScreenUtils.clear(0.03f, 0.06f, 0.12f, 1f)
        viewport.apply()
        val batch = game.batch
        batch.projectionMatrix = viewport.camera.combined
        batch.begin()

        // Background
        game.assets.getTexture("generated/ui/menu_bg_jungle.png")?.let { bg ->
            batch.setColor(1f, 1f, 1f, 1f)
            batch.draw(bg, 0f, 0f, UiTheme.WIDTH, UiTheme.HEIGHT)
        }

        // Subtle dark atmospheric gradient on left panel side for crisp typography legibility
        batch.color = Color(0.03f, 0.05f, 0.11f, 0.56f)
        batch.draw(game.pixelTexture, 0f, 0f, 455f, UiTheme.HEIGHT)
        batch.setColor(1f, 1f, 1f, 1f)

        particles.draw(batch, game.pixelTexture, game.performance.particleScaleFactor)

        // Animated Explorer Boy (alternating gentle breathing idle and periodic cheerful wave)
        boyStrip?.let { strip ->
            val waveWindow = (elapsed % 6.5f) > 4.6f
            val frame = if (waveWindow) strip.frames[5] else strip.frames[0]
            val breathScaleY = 1.0f + sin(elapsed * 2.4f) * 0.015f
            val drawW = 240f
            val drawH = 360f * breathScaleY
            batch.setColor(1f, 1f, 1f, 1f)
            batch.draw(frame, 690f, 66f, drawW, drawH)
        }

        // Animated Nimo fluttering peacefully beside Boy's shoulder
        nimoStrip?.let { strip ->
            val hoverY = sin(elapsed * 3.1f) * 10f
            val frame = strip.frameAt(elapsed, looping = true)
            batch.draw(frame, 910f, 296f + hoverY, 132f, 132f)
        }

        // Title + Subtitle
        val lang = game.currentLanguage()
        game.fonts.drawTextLine(
            batch = batch,
            logicalText = LocalizationManager.text("game.title", lang),
            x = 58f,
            y = 635f,
            width = 360f,
            language = lang,
            style = FontManager.TextStyle.TITLE,
            color = UiTheme.TEXT_GOLD,
            center = false,
            scale = 1.0f
        )
        game.fonts.drawTextLine(
            batch = batch,
            logicalText = LocalizationManager.text("game.subtitle", lang),
            x = 60f,
            y = 556f,
            width = 360f,
            language = lang,
            style = FontManager.TextStyle.UI_BOLD,
            color = UiTheme.TEXT_CREAM,
            center = false,
            scale = 0.95f
        )

        // Buttons
        val hasSave = game.saveData.hasActiveSave
        UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, newGameBtn, LocalizationManager.text("menu.new_game", lang), lang, warmAccent = !hasSave)
        UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, continueBtn, LocalizationManager.text("menu.continue", lang), lang, enabled = hasSave, warmAccent = hasSave)
        UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, chaptersBtn, LocalizationManager.text("menu.chapters", lang), lang)
        UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, settingsBtn, LocalizationManager.text("menu.settings", lang), lang)
        UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, creditsBtn, LocalizationManager.text("menu.credits", lang), lang)

        confirmDialog.draw(batch, game.pixelTexture, game.fonts, lang)

        batch.end()
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }
}
