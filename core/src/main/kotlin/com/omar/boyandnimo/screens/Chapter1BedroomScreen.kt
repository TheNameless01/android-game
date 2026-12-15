package com.omar.boyandnimo.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.FitViewport
import com.omar.boyandnimo.BackHandler
import com.omar.boyandnimo.BoyAndNimoGame
import com.omar.boyandnimo.anim.AmbientParticles
import com.omar.boyandnimo.anim.SpriteStrip
import com.omar.boyandnimo.audio.MusicTrack
import com.omar.boyandnimo.audio.SfxCue
import com.omar.boyandnimo.ecs.BoyAnimState
import com.omar.boyandnimo.ecs.BoyController
import com.omar.boyandnimo.interaction.CombineResult
import com.omar.boyandnimo.interaction.Hotspot
import com.omar.boyandnimo.l10n.FontManager
import com.omar.boyandnimo.l10n.LocalizationManager
import com.omar.boyandnimo.model.SceneId
import com.omar.boyandnimo.ui.DialogueBox
import com.omar.boyandnimo.ui.HudOverlay
import com.omar.boyandnimo.ui.InventoryBar
import com.omar.boyandnimo.ui.PauseOverlay
import com.omar.boyandnimo.ui.UiDrawer
import com.omar.boyandnimo.ui.UiTheme
import com.omar.boyandnimo.world.CameraController
import com.omar.boyandnimo.world.WalkableArea
import kotlin.math.sin

/**
 * Playable Chapter 1 Scene 1: The Boy's Bedroom at Night.
 * Demonstrates full tap-to-walk, obstacle clamping, animated sprite states,
 * side-view deadzone camera, subtle hotspot exploration, lamp lighting state,
 * dialogue progression, progressive hints, inventory bar, pause, and auto-saving.
 */
class Chapter1BedroomScreen(
    private val game: BoyAndNimoGame,
    private val startPaused: Boolean = false
) : ScreenAdapter(), BackHandler {

    private companion object {
        const val WORLD_W = 1600f
        const val WORLD_H = 900f
    }

    private val uiViewport = FitViewport(UiTheme.WIDTH, UiTheme.HEIGHT)
    private val worldViewport = FitViewport(UiTheme.WIDTH, UiTheme.HEIGHT)
    private val cameraCtrl = CameraController(UiTheme.WIDTH, UiTheme.HEIGHT)

    private val uiTouch = Vector2()
    private val worldTouch = Vector2()

    private val walkableArea = WalkableArea(
        minX = 205f,
        maxX = 1320f,
        minY = 72f,
        maxY = 175f,
        blockedZones = listOf(
            // Wooden bed footprint & right nightstand footprint
            Rectangle(845f, 92f, 470f, 110f),
            Rectangle(1360f, 68f, 180f, 120f)
        )
    )

    private val boy = BoyController(
        startX = game.saveData.boyX,
        startY = game.saveData.boyY,
        facingRight = game.saveData.boyFacingRight
    )

    private var pajamaStrip: SpriteStrip? = null
    private val moonDust = AmbientParticles(WORLD_W, WORLD_H, 24, AmbientParticles.ParticleMode.MOON_DUST)

    private val dialogueBox = DialogueBox()
    private val hudOverlay = HudOverlay(game.hints)
    private val inventoryBar = InventoryBar(game.inventory)
    private val pauseOverlay = PauseOverlay()

    private val hotspots = listOf(
        Hotspot("window", Rectangle(215f, 415f, 290f, 430f), Vector2(360f, 155f), faceRightOnArrival = false),
        Hotspot("chair", Rectangle(25f, 95f, 280f, 395f), Vector2(265f, 128f), faceRightOnArrival = false),
        Hotspot("chest", Rectangle(285f, 165f, 290f, 225f), Vector2(435f, 150f), faceRightOnArrival = true),
        Hotspot("lamp", Rectangle(1200f, 410f, 145f, 145f), Vector2(1290f, 92f), faceRightOnArrival = true),
        Hotspot("bear", Rectangle(1345f, 70f, 175f, 200f), Vector2(1305f, 90f), faceRightOnArrival = true),
        Hotspot("bed", Rectangle(840f, 105f, 680f, 370f), Vector2(825f, 128f), faceRightOnArrival = true, isStoryCritical = true)
    )

    private var lampLit = game.saveData.getFlag("ch1_lamp_on")
    private var goingToSleep = false
    private var sleepWaitTimer = 0f
    private var fadeOutAlpha = 0f
    private var introBannerTimer = if (game.saveData.getFlag("ch1_intro_seen")) 0f else 4.2f
    private var walkTapIndicatorPos: Vector2? = null
    private var walkTapTimer = 0f

    override fun show() {
        cameraCtrl.setWorldBounds(WORLD_W, WORLD_H)
        // Zoom slightly out to keep full moon window (top) and wooden floorboards (bottom) framed cleanly
        cameraCtrl.setCutsceneFocus(null, 445f, 1.15f)
        cameraCtrl.snapTo(boy.position.x, 445f)
        worldViewport.camera = cameraCtrl.camera

        game.assets.getTexture("generated/sprites/boy_pajama_sheet.png")?.let {
            pajamaStrip = SpriteStrip(it, 6, 0.14f)
        }

        game.audio.playMusic(MusicTrack.CH1_BEDROOM, looping = true)

        if (startPaused) {
            pauseOverlay.visible = true
        } else if (!game.saveData.getFlag("ch1_intro_seen")) {
            game.saveData.setFlag("ch1_intro_seen", true)
            game.autoSave()
            dialogueBox.showSingle("ch1.speaker.narrator", "ch1.bedroom.intro_1")
        }

        Gdx.input.inputProcessor = object : InputAdapter() {
            override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                uiViewport.unproject(uiTouch.set(screenX.toFloat(), screenY.toFloat()))
                handleUiAndWorldTap(screenX.toFloat(), screenY.toFloat(), uiTouch.x, uiTouch.y)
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

    private fun handleUiAndWorldTap(rawX: Float, rawY: Float, uiX: Float, uiY: Float) {
        if (fadeOutAlpha > 0.05f) return

        if (pauseOverlay.visible) {
            when (pauseOverlay.handleTap(uiX, uiY)) {
                PauseOverlay.Action.RESUME -> {
                    game.playUiTap()
                    pauseOverlay.visible = false
                }
                PauseOverlay.Action.SETTINGS -> {
                    game.playUiTap()
                    persistBoyPosition()
                    game.openSettings(SceneId.CH1_BEDROOM)
                }
                PauseOverlay.Action.RESTART_SCENE -> {
                    game.playUiTap()
                    game.saveData.boyX = 560f
                    game.saveData.boyY = 148f
                    game.saveData.boyFacingRight = true
                    game.saveData.setFlag("ch1_intro_seen", false)
                    game.openScene(SceneId.CH1_BEDROOM)
                }
                PauseOverlay.Action.MAIN_MENU -> {
                    game.playUiTap()
                    persistBoyPosition()
                    game.openMainMenu()
                }
                PauseOverlay.Action.NONE -> Unit
            }
            return
        }

        // Top HUD (Hint & Pause)
        if (hudOverlay.handleTap(
                x = uiX,
                y = uiY,
                scene = SceneId.CH1_BEDROOM,
                save = game.saveData,
                language = game.currentLanguage(),
                hintsEnabled = game.settings.hintsEnabled,
                onPauseTapped = {
                    game.playUiTap()
                    persistBoyPosition()
                    pauseOverlay.visible = true
                },
                onHintTapped = {
                    game.audio.playSfx(SfxCue.HINT_PING)
                }
            )
        ) return

        // Dialogue advance if visible
        if (dialogueBox.isActive) {
            game.playUiTap()
            dialogueBox.handleTap(game.currentLanguage())
            return
        }

        if (goingToSleep) return

        // Inventory drawer interaction
        if (inventoryBar.handleTap(
                x = uiX,
                y = uiY,
                onInspectMessage = { descKey ->
                    dialogueBox.showSingle("ch1.speaker.boy", descKey)
                },
                onCombineResult = { result ->
                    when (result) {
                        is CombineResult.Combined -> dialogueBox.showSingle("ch1.speaker.boy", result.messageKey)
                        is CombineResult.Incompatible -> dialogueBox.showSingle("ch1.speaker.boy", result.reactionKey)
                    }
                },
                onUiTap = { game.playUiTap() }
            )
        ) return

        inventoryBar.collapse()

        // World coordinates touch
        worldViewport.unproject(worldTouch.set(rawX, rawY))
        val wx = worldTouch.x
        val wy = worldTouch.y

        // Prioritize hotspots over empty floor taps
        val hit = hotspots.firstOrNull { it.enabled && it.bounds.contains(wx, wy) }
        if (hit != null) {
            hit.triggerTapPulse()
            game.playUiTap()
            walkTapIndicatorPos = Vector2(hit.approachPoint)
            walkTapTimer = 0.55f
            boy.walkTo(hit.approachPoint.x, hit.approachPoint.y, walkableArea, hit.faceRightOnArrival) {
                onHotspotReached(hit.id)
            }
            return
        }

        // Tap floor -> walk naturally to clamped destination
        val clamped = walkableArea.clampPoint(wx, wy)
        walkTapIndicatorPos = clamped
        walkTapTimer = 0.55f
        boy.walkTo(clamped.x, clamped.y, walkableArea) {
            persistBoyPosition()
        }
    }

    private fun onHotspotReached(hotspotId: String) {
        persistBoyPosition()
        boy.triggerInteractGesture(0.55f)
        when (hotspotId) {
            "window" -> {
                game.audio.playSfx(SfxCue.CURIO_CHIME)
                dialogueBox.showSingle("ch1.speaker.narrator", "ch1.bedroom.obj_window")
            }
            "chair" -> {
                game.audio.playSfx(SfxCue.CURIO_CHIME)
                dialogueBox.showSingle("ch1.speaker.narrator", "ch1.bedroom.obj_chair")
            }
            "chest" -> {
                game.audio.playSfx(SfxCue.CURIO_CHIME)
                dialogueBox.showSingle("ch1.speaker.narrator", "ch1.bedroom.obj_chest")
            }
            "bear" -> {
                game.audio.playSfx(SfxCue.CURIO_CHIME)
                dialogueBox.showSingle("ch1.speaker.narrator", "ch1.bedroom.obj_bear")
            }
            "lamp" -> {
                lampLit = !lampLit
                game.audio.playSfx(SfxCue.LAMP_CLICK)
                game.saveData.setFlag("ch1_lamp_on", lampLit)
                game.autoSave()
                hudOverlay.showSavedToast()
                val key = if (lampLit) "ch1.bedroom.obj_lamp_on" else "ch1.bedroom.obj_lamp_off"
                dialogueBox.showSingle("ch1.speaker.narrator", key)
            }
            "bed" -> {
                goingToSleep = true
                boy.setSleeping()
                cameraCtrl.setCutsceneFocus(1180f, 355f, 0.96f)
                game.saveData.markObjective("ch1_went_to_bed")
                game.saveData.currentSceneName = SceneId.CH1_RAVENS_DREAM.name
                game.autoSave()
                hudOverlay.showSavedToast()
                dialogueBox.showSingle("ch1.speaker.narrator", "ch1.bedroom.sleep_1") {
                    sleepWaitTimer = 0.85f
                }
            }
        }
    }

    private fun persistBoyPosition() {
        game.saveData.boyX = boy.position.x
        game.saveData.boyY = boy.position.y
        game.saveData.boyFacingRight = boy.facingRight
        game.autoSave()
    }

    override fun onBackPressed(): Boolean {
        if (pauseOverlay.visible) {
            pauseOverlay.visible = false
        } else {
            persistBoyPosition()
            pauseOverlay.visible = true
        }
        return true
    }

    override fun render(delta: Float) {
        val clampedDelta = delta.coerceAtMost(0.05f)
        game.performance.update(clampedDelta)
        hudOverlay.update(clampedDelta)
        if (introBannerTimer > 0f) introBannerTimer = (introBannerTimer - clampedDelta).coerceAtLeast(0f)
        if (walkTapTimer > 0f) walkTapTimer = (walkTapTimer - clampedDelta).coerceAtLeast(0f)

        if (!pauseOverlay.visible) {
            moonDust.update(clampedDelta)
            hotspots.forEach { it.update(clampedDelta) }
            dialogueBox.update(clampedDelta, game.currentLanguage())

            if (!goingToSleep) {
                boy.update(clampedDelta) {
                    game.audio.playSfx(SfxCue.FOOTSTEP_WOOD, pitch = 0.94f + (boy.stateTime % 0.12f))
                }
            } else if (!dialogueBox.isActive) {
                if (sleepWaitTimer > 0f) {
                    sleepWaitTimer = (sleepWaitTimer - clampedDelta).coerceAtLeast(0f)
                } else {
                    fadeOutAlpha = (fadeOutAlpha + clampedDelta * 1.15f).coerceAtMost(1f)
                    if (fadeOutAlpha >= 1f) {
                        game.openScene(SceneId.CH1_RAVENS_DREAM)
                        return
                    }
                }
            }
            cameraCtrl.update(clampedDelta, boy.position.x, boy.position.y)
        }

        ScreenUtils.clear(0.03f, 0.05f, 0.11f, 1f)

        // 1. World Pass
        worldViewport.apply()
        val batch = game.batch
        batch.projectionMatrix = cameraCtrl.camera.combined
        batch.begin()

        game.assets.getTexture("generated/backgrounds/ch1_bedroom_bg.png")?.let { bg ->
            batch.setColor(1f, 1f, 1f, 1f)
            batch.draw(bg, 0f, 0f, WORLD_W, WORLD_H)
        }

        // Optional bedside lamp warm light pool
        if (lampLit) {
            batch.color = Color(1.0f, 0.80f, 0.42f, 0.24f)
            batch.draw(game.pixelTexture, 1085f, 270f, 385f, 300f)
            batch.color = Color(1.0f, 0.90f, 0.62f, 0.34f)
            batch.draw(game.pixelTexture, 1218f, 415f, 120f, 115f)
            batch.setColor(1f, 1f, 1f, 1f)
        }

        // Subtle tap-feedback outline glow when a hotspot is tapped (never permanent UI clutter)
        for (spot in hotspots) {
            if (spot.pulseTimer > 0f) {
                val a = (spot.pulseTimer / 0.55f) * 0.30f
                batch.color = Color(0.98f, 0.85f, 0.48f, a)
                batch.draw(game.pixelTexture, spot.bounds.x, spot.bounds.y, spot.bounds.width, 3f)
                batch.draw(game.pixelTexture, spot.bounds.x, spot.bounds.y + spot.bounds.height - 3f, spot.bounds.width, 3f)
                batch.draw(game.pixelTexture, spot.bounds.x, spot.bounds.y, 3f, spot.bounds.height)
                batch.draw(game.pixelTexture, spot.bounds.x + spot.bounds.width - 3f, spot.bounds.y, 3f, spot.bounds.height)
                batch.setColor(1f, 1f, 1f, 1f)
            }
        }

        // Gentle floor ripple ring where user tapped
        walkTapIndicatorPos?.let { p ->
            if (walkTapTimer > 0f && !goingToSleep) {
                val progress = 1f - (walkTapTimer / 0.55f)
                val w = 22f + progress * 34f
                val h = 9f + progress * 14f
                batch.color = Color(0.75f, 0.88f, 1f, (1f - progress) * 0.55f)
                batch.draw(game.pixelTexture, p.x - w / 2f, p.y - h / 2f, w, h)
                batch.setColor(1f, 1f, 1f, 1f)
            }
        }

        moonDust.draw(batch, game.pixelTexture, game.performance.particleScaleFactor)

        // Draw Boy: walking/standing/interacting OR sleeping snugly on the bed pillow
        if (boy.animState == BoyAnimState.SLEEPING) {
            game.assets.getTexture("generated/sprites/boy_pajama_sleeping.png")?.let { sleepTex ->
                val sleepRegion = TextureRegion(sleepTex)
                sleepRegion.flip(true, false) // Head rests on right-side pillow matching ch1_bedroom_bg.png
                batch.color = Color(0.84f, 0.89f, 1.0f, 1f)
                batch.draw(sleepRegion, 1140f, 200f, 340f, 262f)
                batch.setColor(1f, 1f, 1f, 1f)
            }
        } else {
            pajamaStrip?.let { strip ->
                val region = when (boy.animState) {
                    BoyAnimState.IDLE -> strip.frames[0]
                    BoyAnimState.WALK -> {
                        val walkIdx = 1 + ((boy.stateTime / 0.14f).toInt() % 4)
                        strip.frames[walkIdx]
                    }
                    BoyAnimState.INTERACT -> strip.frames[5]
                    BoyAnimState.SLEEPING -> strip.frames[0]
                }
                val depth = boy.depthScale(walkableArea.minY, walkableArea.maxY)
                val drawW = 176f * depth
                val drawH = 264f * depth * boy.breathingScaleY()

                // Soft grounding shadow on wooden floorboards
                batch.color = Color(0f, 0f, 0f, 0.28f)
                batch.draw(game.pixelTexture, boy.position.x - drawW * 0.26f, boy.position.y - 6f, drawW * 0.52f, 12f)

                // Slight blue night shading so barefoot pajama sprite sits naturally inside the dark-blue room
                batch.color = if (lampLit) Color(0.95f, 0.94f, 0.98f, 1f) else Color(0.82f, 0.88f, 1.0f, 1f)
                val xDraw = if (boy.facingRight) boy.position.x - drawW / 2f else boy.position.x + drawW / 2f
                val wDraw = if (boy.facingRight) drawW else -drawW
                batch.draw(region, xDraw, boy.position.y, wDraw, drawH)
                batch.setColor(1f, 1f, 1f, 1f)
            }
        }

        batch.end()

        // 2. UI HUD Pass
        uiViewport.apply()
        batch.projectionMatrix = uiViewport.camera.combined
        batch.begin()

        val lang = game.currentLanguage()

        // Epigraph card briefly shown at chapter opening
        if (introBannerTimer > 0f && !pauseOverlay.visible) {
            val alpha = (introBannerTimer / 0.8f).coerceIn(0f, 1f)
            UiDrawer.drawPanel(
                batch, game.pixelTexture, 270f, 592f, 740f, 92f,
                Color(0.05f, 0.08f, 0.16f, 0.88f * alpha),
                Color(0.91f, 0.75f, 0.42f, 0.85f * alpha),
                2f
            )
            game.fonts.drawTextLine(
                batch, LocalizationManager.text("ch1.title", lang),
                290f, 668f, 700f, lang, FontManager.TextStyle.UI_BOLD,
                Color(0.98f, 0.84f, 0.48f, alpha), center = true, scale = 0.95f
            )
            game.fonts.drawTextLine(
                batch, LocalizationManager.text("ch1.epigraph", lang),
                290f, 630f, 700f, lang, FontManager.TextStyle.STORY,
                Color(0.96f, 0.94f, 0.88f, alpha), center = true, scale = 0.86f
            )
        }

        if (!dialogueBox.isActive && !goingToSleep) {
            inventoryBar.draw(batch, game.pixelTexture, game.fonts, lang) { item ->
                game.assets.getTexture(item.iconPath)
            }
        }

        hudOverlay.draw(batch, game.pixelTexture, game.fonts, lang, game.settings.hintsEnabled)
        dialogueBox.draw(batch, game.pixelTexture, game.fonts, lang, game.settings.currentTextSize())
        pauseOverlay.draw(batch, game.pixelTexture, game.fonts, lang)

        if (fadeOutAlpha > 0f) {
            batch.color = Color(0f, 0f, 0f, fadeOutAlpha)
            batch.draw(game.pixelTexture, 0f, 0f, UiTheme.WIDTH, UiTheme.HEIGHT)
            batch.setColor(1f, 1f, 1f, 1f)
        }

        batch.end()
    }

    override fun resize(width: Int, height: Int) {
        worldViewport.update(width, height, false)
        uiViewport.update(width, height, true)
    }

    override fun pause() {
        if (game.saveData.hasActiveSave && !goingToSleep) {
            persistBoyPosition()
            pauseOverlay.visible = true
        }
    }
}
