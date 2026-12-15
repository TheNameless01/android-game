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
import com.omar.boyandnimo.anim.SpriteStrip
import com.omar.boyandnimo.audio.MusicTrack
import com.omar.boyandnimo.audio.SfxCue
import com.omar.boyandnimo.l10n.FontManager
import com.omar.boyandnimo.l10n.LocalizationManager
import com.omar.boyandnimo.model.ChapterId
import com.omar.boyandnimo.model.SceneId
import com.omar.boyandnimo.ui.DialogueBox
import com.omar.boyandnimo.ui.DialogueLine
import com.omar.boyandnimo.ui.PauseOverlay
import com.omar.boyandnimo.ui.UiDrawer
import com.omar.boyandnimo.ui.UiTheme
import kotlin.math.cos
import kotlin.math.sin

/**
 * Chapter 1 Scene 2: The Ravens' Dream Transition.
 * Shows mysterious red-eyed black ravens flying in slow circles above the sleeping boy,
 * leaving faded-red trails of light before transporting the story into the jungle world,
 * unlocking Chapter 2 while staying cleanly skippable.
 */
class Chapter1DreamScreen(
    private val game: BoyAndNimoGame,
    private val startPaused: Boolean = false
) : ScreenAdapter(), BackHandler {

    private data class RavenAgent(
        val phaseOffset: Float,
        val orbitRadiusX: Float,
        val orbitRadiusY: Float,
        val speed: Float,
        val scale: Float,
        val trail: ArrayDeque<Vector2> = ArrayDeque()
    )

    private val viewport = FitViewport(UiTheme.WIDTH, UiTheme.HEIGHT)
    private val touchVec = Vector2()

    private val dialogueBox = DialogueBox()
    private val pauseOverlay = PauseOverlay()

    private val pauseBtn = Rectangle(UiTheme.WIDTH - UiTheme.SAFE_X - 128f, UiTheme.HEIGHT - UiTheme.SAFE_Y - 52f, 128f, 50f)
    private val skipBtn = Rectangle(UiTheme.SAFE_X, UiTheme.HEIGHT - UiTheme.SAFE_Y - 52f, 175f, 50f)

    // Chapter 1 Complete overlay controls
    private val completePanel = Rectangle(270f, 155f, 740f, 410f)
    private val replayCh1Btn = Rectangle(330f, 200f, 285f, 56f)
    private val chapterSelectBtn = Rectangle(665f, 200f, 285f, 56f)

    private var ravenStrip: SpriteStrip? = null
    private val ravens = listOf(
        RavenAgent(0.0f, 195f, 82f, 1.05f, 0.56f),
        RavenAgent(2.1f, 240f, 95f, 0.92f, 0.48f),
        RavenAgent(4.2f, 165f, 70f, 1.18f, 0.52f)
    )

    private var elapsed = 0f
    private var fadeInAlpha = 1f
    private var cawCooldown = 1.6f
    private var completedShown = false

    override fun show() {
        game.assets.getTexture("generated/sprites/ravens_red_eyes_sheet.png")?.let {
            ravenStrip = SpriteStrip(it, 4, 0.13f)
        }
        game.audio.playMusic(MusicTrack.CH1_RAVENS_DREAM, looping = true)

        if (startPaused) {
            pauseOverlay.visible = true
        }

        dialogueBox.show(
            listOf(
                DialogueLine("ch1.speaker.narrator", "ch1.dream.ravens_1"),
                DialogueLine("ch1.speaker.narrator", "ch1.dream.ravens_2"),
                DialogueLine("ch1.speaker.narrator", "ch1.dream.ravens_3")
            )
        ) {
            finishChapter1()
        }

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
        if (pauseOverlay.visible) {
            when (pauseOverlay.handleTap(x, y)) {
                PauseOverlay.Action.RESUME -> {
                    game.playUiTap()
                    pauseOverlay.visible = false
                }
                PauseOverlay.Action.SETTINGS -> {
                    game.playUiTap()
                    game.openSettings(SceneId.CH1_RAVENS_DREAM)
                }
                PauseOverlay.Action.RESTART_SCENE -> {
                    game.playUiTap()
                    game.openScene(SceneId.CH1_RAVENS_DREAM)
                }
                PauseOverlay.Action.MAIN_MENU -> {
                    game.playUiTap()
                    game.openMainMenu()
                }
                PauseOverlay.Action.NONE -> Unit
            }
            return
        }

        if (completedShown) {
            when {
                replayCh1Btn.contains(x, y) -> {
                    game.playUiTap()
                    game.startChapter(ChapterId.CH1_MYSTERIOUS_NIGHT)
                }
                chapterSelectBtn.contains(x, y) -> {
                    game.playUiTap()
                    game.openChapterSelect()
                }
            }
            return
        }

        if (pauseBtn.contains(x, y)) {
            game.playUiTap()
            pauseOverlay.visible = true
            return
        }

        if (skipBtn.contains(x, y)) {
            game.playUiTap()
            dialogueBox.clear()
            finishChapter1()
            return
        }

        if (dialogueBox.isActive) {
            game.playUiTap()
            dialogueBox.handleTap(game.currentLanguage())
        }
    }

    private fun finishChapter1() {
        if (completedShown) return
        completedShown = true
        game.saveData.markChapterCompleted(1)
        game.saveData.unlockChapter(2)
        game.saveData.markObjective("ch1_complete")
        game.autoSave()
        game.audio.playSfx(SfxCue.CHAPTER_COMPLETE)
    }

    override fun onBackPressed(): Boolean {
        if (completedShown) {
            game.openChapterSelect()
            return true
        }
        pauseOverlay.visible = !pauseOverlay.visible
        return true
    }

    override fun render(delta: Float) {
        val dt = delta.coerceAtMost(0.05f)
        game.performance.update(dt)

        if (!pauseOverlay.visible) {
            elapsed += dt
            if (fadeInAlpha > 0f) fadeInAlpha = (fadeInAlpha - dt * 1.2f).coerceAtLeast(0f)

            dialogueBox.update(dt, game.currentLanguage())

            cawCooldown -= dt
            if (cawCooldown <= 0f && !completedShown) {
                game.audio.playSfx(SfxCue.RAVEN_CAW, pitch = 0.92f + (elapsed % 0.14f))
                cawCooldown = 4.6f
            }

            // Ravens spiral slowly above the sleeping boy and drift toward the misty jungle canopy on the right
            val driftT = ((elapsed - 4.0f) / 14f).coerceIn(0f, 1f)
            val centerX = 360f + driftT * 420f
            val centerY = 435f + sin(elapsed * 0.6f) * 28f

            for (r in ravens) {
                val angle = elapsed * r.speed + r.phaseOffset
                val rx = centerX + cos(angle) * r.orbitRadiusX
                val ry = centerY + sin(angle) * r.orbitRadiusY
                r.trail.addFirst(Vector2(rx, ry))
                if (r.trail.size > 14) r.trail.removeLast()
            }
        }

        ScreenUtils.clear(0.04f, 0.06f, 0.12f, 1f)
        viewport.apply()
        val batch = game.batch
        batch.projectionMatrix = viewport.camera.combined
        batch.begin()

        game.assets.getTexture("generated/backgrounds/ch1_ravens_dream_bg.png")?.let { bg ->
            batch.setColor(1f, 1f, 1f, 1f)
            batch.draw(bg, 0f, 0f, UiTheme.WIDTH, UiTheme.HEIGHT)
        }

        // Sleeping boy tucked safely onto left-side pillow matching ch1_ravens_dream_bg.png
        game.assets.getTexture("generated/sprites/boy_pajama_sleeping.png")?.let { sleepTex ->
            batch.color = Color(0.84f, 0.90f, 1.0f, 1f)
            batch.draw(sleepTex, 48f, 48f, 245f, 190f)
            batch.setColor(1f, 1f, 1f, 1f)
        }

        // Faded-red glowing light trails + circling red-eyed ravens
        for (r in ravens) {
            r.trail.forEachIndexed { idx, pt ->
                val fade = (1f - idx / 14f)
                val size = 10f * fade * game.performance.particleScaleFactor.coerceAtLeast(0.5f)
                batch.color = Color(0.95f, 0.22f, 0.28f, fade * 0.34f)
                batch.draw(game.pixelTexture, pt.x - size * 0.5f, pt.y - size * 0.5f, size, size)
            }
            batch.setColor(1f, 1f, 1f, 1f)

            ravenStrip?.let { strip ->
                val angle = elapsed * r.speed + r.phaseOffset
                val vx = -sin(angle)
                val head = r.trail.firstOrNull() ?: Vector2(360f, 435f)
                val frame = strip.frameAt(elapsed + r.phaseOffset, looping = true)
                val rw = 256f * r.scale
                val rh = 256f * r.scale
                val flip = vx < 0f
                val drawX = if (flip) head.x + rw / 2f else head.x - rw / 2f
                val drawW = if (flip) -rw else rw
                batch.draw(frame, drawX, head.y - rh / 2f, drawW, rh)
            }
        }

        val lang = game.currentLanguage()

        if (!completedShown) {
            UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, skipBtn, LocalizationManager.text("hud.skip_cutscene", lang), lang, scale = 0.82f)
            UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, pauseBtn, LocalizationManager.text("hud.pause", lang), lang, scale = 0.88f)
            dialogueBox.draw(batch, game.pixelTexture, game.fonts, lang, game.settings.currentTextSize())
        } else {
            batch.color = UiTheme.SCRIM
            batch.draw(game.pixelTexture, 0f, 0f, UiTheme.WIDTH, UiTheme.HEIGHT)
            batch.setColor(1f, 1f, 1f, 1f)

            UiDrawer.drawPanel(batch, game.pixelTexture, completePanel.x, completePanel.y, completePanel.width, completePanel.height, UiTheme.PANEL_NIGHT, UiTheme.TEXT_GOLD, 2.5f)
            game.fonts.drawTextLine(batch, LocalizationManager.text("ch1.complete.title", lang), completePanel.x + 24f, completePanel.y + completePanel.height - 34f, completePanel.width - 48f, lang, FontManager.TextStyle.TITLE, UiTheme.TEXT_GOLD, center = true, scale = 0.82f)
            game.fonts.drawTextLine(batch, LocalizationManager.text("ch1.complete.subtitle", lang), completePanel.x + 28f, completePanel.y + completePanel.height - 118f, completePanel.width - 56f, lang, FontManager.TextStyle.UI_BOLD, UiTheme.TEXT_CREAM, center = true, scale = 0.96f)
            game.fonts.drawWrappedParagraph(batch, LocalizationManager.text("ch1.complete.note", lang), completePanel.x + 42f, completePanel.y + completePanel.height - 170f, completePanel.width - 84f, lang, FontManager.TextStyle.STORY, UiTheme.TEXT_MUTED, center = true)

            UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, replayCh1Btn, LocalizationManager.text("ch1.complete.replay", lang), lang, scale = 0.88f)
            UiDrawer.drawButton(batch, game.pixelTexture, game.fonts, chapterSelectBtn, LocalizationManager.text("ch1.complete.chapters", lang), lang, warmAccent = true, scale = 0.88f)
        }

        pauseOverlay.draw(batch, game.pixelTexture, game.fonts, lang)

        if (fadeInAlpha > 0f) {
            batch.color = Color(0f, 0f, 0f, fadeInAlpha)
            batch.draw(game.pixelTexture, 0f, 0f, UiTheme.WIDTH, UiTheme.HEIGHT)
            batch.setColor(1f, 1f, 1f, 1f)
        }

        batch.end()
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }

    override fun pause() {
        if (!completedShown) {
            pauseOverlay.visible = true
        }
    }
}
