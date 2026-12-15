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
import com.omar.boyandnimo.model.ChapterId
import com.omar.boyandnimo.ui.UiDrawer
import com.omar.boyandnimo.ui.UiTheme

/**
 * Chapter Select screen showing all 11 canonical book chapters in sequence.
 * Unlocked implemented chapters launch cleanly; locked or next-phase chapters
 * clearly communicate status without placeholder fake gameplay.
 */
class ChapterSelectScreen(private val game: BoyAndNimoGame) : ScreenAdapter(), BackHandler {
    private val viewport = FitViewport(UiTheme.WIDTH, UiTheme.HEIGHT)
    private val touchVec = Vector2()

    private val backBtn = Rectangle(UiTheme.SAFE_X, UiTheme.HEIGHT - UiTheme.SAFE_Y - 52f, 145f, 50f)
    private val cardRects = mutableListOf<Pair<ChapterId, Rectangle>>()
    private var noticeText: String? = null
    private var noticeTimer = 0f

    init {
        // Two neat columns covering all 11 chapters comfortably within 1280x720 safe bounds
        val chapters = ChapterId.entries
        val colW = 576f
        val rowH = 74f
        val leftX = 52f
        val rightX = 652f
        val topStartY = 532f
        chapters.forEachIndexed { idx, ch ->
            val col = if (idx < 6) 0 else 1
            val row = if (idx < 6) idx else idx - 6
            val x = if (col == 0) leftX else rightX
            val y = topStartY - row * (rowH + 12f)
            cardRects.add(ch to Rectangle(x, y, colW, rowH))
        }
    }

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
        if (backBtn.contains(x, y)) {
            game.playUiTap()
            game.openMainMenu()
            return
        }

        val lang = game.currentLanguage()
        for ((chapter, rect) in cardRects) {
            if (rect.contains(x, y)) {
                game.playUiTap()
                val unlocked = game.saveData.isChapterUnlocked(chapter.number)
                when {
                    unlocked && chapter.implemented -> game.startChapter(chapter)
                    unlocked && !chapter.implemented -> {
                        noticeText = LocalizationManager.text("chapters.in_production", lang)
                        noticeTimer = 3.2f
                    }
                    else -> {
                        noticeText = LocalizationManager.text("chapters.locked", lang)
                        noticeTimer = 2.4f
                    }
                }
                return
            }
        }
    }

    override fun onBackPressed(): Boolean {
        game.openMainMenu()
        return true
    }

    override fun render(delta: Float) {
        if (noticeTimer > 0f) {
            noticeTimer = (noticeTimer - delta).coerceAtLeast(0f)
            if (noticeTimer == 0f) noticeText = null
        }

        ScreenUtils.clear(0.04f, 0.07f, 0.13f, 1f)
        viewport.apply()
        val batch = game.batch
        batch.projectionMatrix = viewport.camera.combined
        batch.begin()

        game.assets.getTexture("generated/ui/menu_bg_jungle.png")?.let { bg ->
            batch.setColor(0.35f, 0.40f, 0.48f, 1f)
            batch.draw(bg, 0f, 0f, UiTheme.WIDTH, UiTheme.HEIGHT)
            batch.setColor(1f, 1f, 1f, 1f)
        }

        val lang = game.currentLanguage()
        UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, backBtn, LocalizationManager.text("chapters.back", lang), lang, scale = 0.88f)

        game.fonts.drawTextLine(
            batch = batch,
            logicalText = LocalizationManager.text("chapters.header", lang),
            x = 240f,
            y = UiTheme.HEIGHT - UiTheme.SAFE_Y - 12f,
            width = 800f,
            language = lang,
            style = FontManager.TextStyle.TITLE,
            color = UiTheme.TEXT_GOLD,
            center = true,
            scale = 0.82f
        )

        for ((chapter, rect) in cardRects) {
            val unlocked = game.saveData.isChapterUnlocked(chapter.number)
            val completed = game.saveData.isChapterCompleted(chapter.number)
            val playable = unlocked && chapter.implemented

            val fill = when {
                playable -> UiTheme.BTN_IDLE
                unlocked -> Color(0.14f, 0.19f, 0.28f, 0.84f)
                else -> UiTheme.BTN_DISABLED
            }
            val border = when {
                completed -> UiTheme.TEXT_GOLD
                playable -> UiTheme.BORDER_GOLD
                else -> UiTheme.BORDER_SOFT
            }
            UiDrawer.drawPanel(batch, game.pixelTexture, rect.x, rect.y, rect.width, rect.height, fill, border, 2f)

            val badgeText = when {
                completed && chapter.implemented -> LocalizationManager.text("chapters.replay", lang)
                playable -> LocalizationManager.text("chapters.unlocked", lang)
                unlocked && !chapter.implemented -> LocalizationManager.text("chapters.in_production", lang)
                else -> LocalizationManager.text("chapters.locked", lang)
            }

            // Title text + status badge cleanly separated without colliding in either LTR or RTL
            val badgeW = 155f
            val titleX = if (lang.isRtl) rect.x + badgeW + 18f else rect.x + 18f
            val badgeX = if (lang.isRtl) rect.x + 14f else rect.x + rect.width - badgeW - 14f

            game.fonts.drawTextLine(
                batch = batch,
                logicalText = LocalizationManager.text(chapter.titleKey, lang),
                x = titleX,
                y = rect.y + 46f,
                width = rect.width - badgeW - 44f,
                language = lang,
                style = FontManager.TextStyle.UI_BOLD,
                color = if (unlocked) UiTheme.TEXT_CREAM else UiTheme.TEXT_MUTED,
                center = false,
                scale = 0.78f
            )

            game.fonts.drawTextLine(
                batch = batch,
                logicalText = badgeText,
                x = badgeX,
                y = rect.y + 45f,
                width = badgeW,
                language = lang,
                style = FontManager.TextStyle.UI_SMALL,
                color = if (playable) UiTheme.TEXT_GOLD else UiTheme.TEXT_MUTED,
                center = true,
                scale = 0.80f
            )
        }

        noticeText?.let { msg ->
            UiDrawer.drawPanel(batch, game.pixelTexture, 350f, 36f, 580f, 48f, UiTheme.PANEL_NIGHT, UiTheme.TEXT_GOLD, 2f)
            game.fonts.drawTextLine(
                batch = batch,
                logicalText = msg,
                x = 365f,
                y = 68f,
                width = 550f,
                language = lang,
                style = FontManager.TextStyle.UI_BOLD,
                color = UiTheme.TEXT_GOLD,
                center = true,
                scale = 0.85f
            )
        }

        batch.end()
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }
}
