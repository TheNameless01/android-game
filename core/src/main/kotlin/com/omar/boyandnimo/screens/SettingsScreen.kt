package com.omar.boyandnimo.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.FitViewport
import com.omar.boyandnimo.BackHandler
import com.omar.boyandnimo.BoyAndNimoGame
import com.omar.boyandnimo.l10n.FontManager
import com.omar.boyandnimo.l10n.LocalizationManager
import com.omar.boyandnimo.model.GraphicsQuality
import com.omar.boyandnimo.model.Language
import com.omar.boyandnimo.model.SceneId
import com.omar.boyandnimo.model.TextSizeOption
import com.omar.boyandnimo.ui.ConfirmDialog
import com.omar.boyandnimo.ui.UiDrawer
import com.omar.boyandnimo.ui.UiTheme

/**
 * Settings screen providing live EN/AR language switching (without affecting save progress),
 * volume sliders, dialogue text size, hint toggle, graphics quality, and reset save with confirmation.
 */
class SettingsScreen(
    private val game: BoyAndNimoGame,
    private val returnToPauseScene: SceneId? = null
) : ScreenAdapter(), BackHandler {

    private val viewport = FitViewport(UiTheme.WIDTH, UiTheme.HEIGHT)
    private val touchVec = Vector2()
    private val confirmDialog = ConfirmDialog()

    private val backBtn = Rectangle(UiTheme.SAFE_X, UiTheme.HEIGHT - UiTheme.SAFE_Y - 52f, 145f, 50f)

    // Language row
    private val langEnBtn = Rectangle(640f, 535f, 180f, 46f)
    private val langArBtn = Rectangle(840f, 535f, 180f, 46f)

    // Volume sliders
    private val masterSlider = Rectangle(640f, 470f, 380f, 36f)
    private val musicSlider = Rectangle(640f, 412f, 380f, 36f)
    private val sfxSlider = Rectangle(640f, 354f, 380f, 36f)

    // Dialogue Text Size
    private val sizeSmallBtn = Rectangle(640f, 286f, 118f, 44f)
    private val sizeMedBtn = Rectangle(771f, 286f, 118f, 44f)
    private val sizeLargeBtn = Rectangle(902f, 286f, 118f, 44f)

    // Hint Toggle
    private val hintsOnBtn = Rectangle(640f, 222f, 180f, 44f)
    private val hintsOffBtn = Rectangle(840f, 222f, 180f, 44f)

    // Graphics Quality
    private val gfxHighBtn = Rectangle(640f, 158f, 180f, 44f)
    private val gfxBalBtn = Rectangle(840f, 158f, 180f, 44f)

    // Reset Saved Progress
    private val resetBtn = Rectangle(430f, 64f, 420f, 52f)

    private var activeSlider = 0
    private var statusToast: String? = null
    private var toastTimer = 0f

    override fun show() {
        Gdx.input.inputProcessor = object : InputAdapter() {
            override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                viewport.unproject(touchVec.set(screenX.toFloat(), screenY.toFloat()))
                handleTouchDown(touchVec.x, touchVec.y)
                return true
            }

            override fun touchDragged(screenX: Int, screenY: Int, pointer: Int): Boolean {
                if (activeSlider == 0) return false
                viewport.unproject(touchVec.set(screenX.toFloat(), screenY.toFloat()))
                updateSliderDrag(touchVec.x)
                return true
            }

            override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                activeSlider = 0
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

    private fun handleTouchDown(x: Float, y: Float) {
        if (confirmDialog.handleTap(x, y) { game.playUiTap() }) return

        if (backBtn.contains(x, y)) {
            game.playUiTap()
            goBack()
            return
        }

        when {
            langEnBtn.contains(x, y) -> {
                game.updateSettings { it.language = Language.EN.code }
                game.playUiTap()
            }
            langArBtn.contains(x, y) -> {
                game.updateSettings { it.language = Language.AR.code }
                game.playUiTap()
            }
            masterSlider.contains(x, y) -> {
                activeSlider = 1
                updateSliderDrag(x)
            }
            musicSlider.contains(x, y) -> {
                activeSlider = 2
                updateSliderDrag(x)
            }
            sfxSlider.contains(x, y) -> {
                activeSlider = 3
                updateSliderDrag(x)
            }
            sizeSmallBtn.contains(x, y) -> {
                game.updateSettings { it.textSize = TextSizeOption.SMALL.name }
                game.playUiTap()
            }
            sizeMedBtn.contains(x, y) -> {
                game.updateSettings { it.textSize = TextSizeOption.MEDIUM.name }
                game.playUiTap()
            }
            sizeLargeBtn.contains(x, y) -> {
                game.updateSettings { it.textSize = TextSizeOption.LARGE.name }
                game.playUiTap()
            }
            hintsOnBtn.contains(x, y) -> {
                game.updateSettings { it.hintsEnabled = true }
                game.playUiTap()
            }
            hintsOffBtn.contains(x, y) -> {
                game.updateSettings { it.hintsEnabled = false }
                game.playUiTap()
            }
            gfxHighBtn.contains(x, y) -> {
                game.updateSettings { it.graphicsQuality = GraphicsQuality.HIGH.name }
                game.playUiTap()
            }
            gfxBalBtn.contains(x, y) -> {
                game.updateSettings { it.graphicsQuality = GraphicsQuality.BALANCED.name }
                game.playUiTap()
            }
            resetBtn.contains(x, y) -> {
                game.playUiTap()
                confirmDialog.show(
                    titleKey = "settings.reset_progress",
                    bodyKey = "settings.reset_confirm",
                    confirmKey = "menu.confirm_yes"
                ) {
                    game.resetSavedProgress()
                    statusToast = LocalizationManager.text("settings.reset_done", game.currentLanguage())
                    toastTimer = 2.6f
                }
            }
        }
    }

    private fun updateSliderDrag(x: Float) {
        val norm = ((x - masterSlider.x) / masterSlider.width).coerceIn(0f, 1f)
        when (activeSlider) {
            1 -> game.updateSettings { it.masterVolume = norm }
            2 -> game.updateSettings { it.musicVolume = norm }
            3 -> game.updateSettings { it.sfxVolume = norm }
        }
    }

    private fun goBack() {
        val resumeScene = returnToPauseScene
        if (resumeScene != null) {
            game.openScene(resumeScene, startPaused = true)
        } else {
            game.openMainMenu()
        }
    }

    override fun onBackPressed(): Boolean {
        if (confirmDialog.visible) {
            confirmDialog.dismiss()
            return true
        }
        goBack()
        return true
    }

    override fun render(delta: Float) {
        if (toastTimer > 0f) {
            toastTimer = (toastTimer - delta).coerceAtLeast(0f)
            if (toastTimer == 0f) statusToast = null
        }

        ScreenUtils.clear(0.04f, 0.07f, 0.13f, 1f)
        viewport.apply()
        val batch = game.batch
        batch.projectionMatrix = viewport.camera.combined
        batch.begin()

        game.assets.getTexture("generated/ui/menu_bg_jungle.png")?.let { bg ->
            batch.setColor(0.32f, 0.36f, 0.45f, 1f)
            batch.draw(bg, 0f, 0f, UiTheme.WIDTH, UiTheme.HEIGHT)
            batch.setColor(1f, 1f, 1f, 1f)
        }

        UiDrawer.drawPanel(batch, game.pixelTexture, 200f, 44f, 880f, 576f, UiTheme.PANEL_DARK, UiTheme.BORDER_GOLD, 2f)

        val lang = game.currentLanguage()
        val s = game.settings

        UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, backBtn, LocalizationManager.text("chapters.back", lang), lang, scale = 0.88f)

        game.fonts.drawTextLine(
            batch = batch,
            logicalText = LocalizationManager.text("settings.header", lang),
            x = 240f,
            y = 678f,
            width = 800f,
            language = lang,
            style = FontManager.TextStyle.TITLE,
            color = UiTheme.TEXT_GOLD,
            center = true,
            scale = 0.84f
        )

        drawSettingLabel(batch, LocalizationManager.text("settings.language", lang), 566f, lang)
        UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, langEnBtn, LocalizationManager.text("settings.lang_en", Language.EN), Language.EN, highlighted = lang == Language.EN, scale = 0.86f)
        UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, langArBtn, LocalizationManager.text("settings.lang_ar", Language.AR), Language.AR, highlighted = lang == Language.AR, scale = 0.86f)

        drawSettingLabel(batch, LocalizationManager.text("settings.master_vol", lang), 498f, lang)
        UiDrawer.drawSlider(batch, game.pixelTexture, masterSlider, s.masterVolume)

        drawSettingLabel(batch, LocalizationManager.text("settings.music_vol", lang), 440f, lang)
        UiDrawer.drawSlider(batch, game.pixelTexture, musicSlider, s.musicVolume)

        drawSettingLabel(batch, LocalizationManager.text("settings.sfx_vol", lang), 382f, lang)
        UiDrawer.drawSlider(batch, game.pixelTexture, sfxSlider, s.sfxVolume)

        drawSettingLabel(batch, LocalizationManager.text("settings.text_size", lang), 316f, lang)
        val ts = s.currentTextSize()
        UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, sizeSmallBtn, LocalizationManager.text("settings.size_small", lang), lang, highlighted = ts == TextSizeOption.SMALL, scale = 0.8f)
        UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, sizeMedBtn, LocalizationManager.text("settings.size_medium", lang), lang, highlighted = ts == TextSizeOption.MEDIUM, scale = 0.8f)
        UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, sizeLargeBtn, LocalizationManager.text("settings.size_large", lang), lang, highlighted = ts == TextSizeOption.LARGE, scale = 0.8f)

        drawSettingLabel(batch, LocalizationManager.text("settings.hints", lang), 252f, lang)
        UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, hintsOnBtn, LocalizationManager.text("settings.on", lang), lang, highlighted = s.hintsEnabled, scale = 0.84f)
        UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, hintsOffBtn, LocalizationManager.text("settings.off", lang), lang, highlighted = !s.hintsEnabled, scale = 0.84f)

        drawSettingLabel(batch, LocalizationManager.text("settings.graphics", lang), 188f, lang)
        val gq = s.currentGraphicsQuality()
        UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, gfxHighBtn, LocalizationManager.text("settings.gfx_high", lang), lang, highlighted = gq == GraphicsQuality.HIGH, scale = 0.84f)
        UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, gfxBalBtn, LocalizationManager.text("settings.gfx_balanced", lang), lang, highlighted = gq == GraphicsQuality.BALANCED, scale = 0.84f)

        UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, resetBtn, LocalizationManager.text("settings.reset_progress", lang), lang, warmAccent = true, scale = 0.88f)

        statusToast?.let { toast ->
            UiDrawer.drawPanel(batch, game.pixelTexture, 390f, 122f, 500f, 44f, UiTheme.PANEL_NIGHT, UiTheme.TEXT_GOLD, 2f)
            game.fonts.drawTextLine(batch, toast, 405f, 152f, 470f, lang, FontManager.TextStyle.UI_BOLD, UiTheme.TEXT_GOLD, center = true, scale = 0.85f)
        }

        confirmDialog.draw(batch, game.pixelTexture, game.fonts, lang)

        batch.end()
    }

    private fun drawSettingLabel(batch: com.badlogic.gdx.graphics.g2d.SpriteBatch, text: String, y: Float, lang: Language) {
        game.fonts.drawTextLine(
            batch = batch,
            logicalText = text,
            x = 240f,
            y = y,
            width = 365f,
            language = lang,
            style = FontManager.TextStyle.UI_BOLD,
            color = UiTheme.TEXT_CREAM,
            center = false,
            scale = 0.88f
        )
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }
}
