package com.omar.boyandnimo

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.omar.boyandnimo.assets.GameAssetManager
import com.omar.boyandnimo.audio.AudioManager
import com.omar.boyandnimo.audio.SfxCue
import com.omar.boyandnimo.hint.HintManager
import com.omar.boyandnimo.interaction.InventoryManager
import com.omar.boyandnimo.l10n.FontManager
import com.omar.boyandnimo.l10n.PlatformTextBridge
import com.omar.boyandnimo.model.ChapterId
import com.omar.boyandnimo.model.GameSaveData
import com.omar.boyandnimo.model.Language
import com.omar.boyandnimo.model.SceneId
import com.omar.boyandnimo.model.SettingsData
import com.omar.boyandnimo.perf.PerformanceMonitor
import com.omar.boyandnimo.puzzle.PuzzleSystem
import com.omar.boyandnimo.save.SaveManager
import com.omar.boyandnimo.screens.Chapter1BedroomScreen
import com.omar.boyandnimo.screens.Chapter1DreamScreen
import com.omar.boyandnimo.screens.ChapterSelectScreen
import com.omar.boyandnimo.screens.CreditsScreen
import com.omar.boyandnimo.screens.MainMenuScreen
import com.omar.boyandnimo.screens.SettingsScreen

interface BackHandler {
    /** Return true if consumed by screen/modal; false triggers exit confirmation on Main Menu. */
    fun onBackPressed(): Boolean
}

/**
 * Root LibGDX Game engine orchestrating shared managers, persistence,
 * localization, audio lifecycle, chapter asset loading, and scene navigation.
 */
class BoyAndNimoGame(
    private val platformTextBridge: PlatformTextBridge? = null
) : Game() {

    lateinit var batch: SpriteBatch
        private set
    lateinit var pixelTexture: Texture
        private set
    lateinit var saveManager: SaveManager
        private set
    lateinit var assets: GameAssetManager
        private set
    lateinit var fonts: FontManager
        private set
    lateinit var audio: AudioManager
        private set
    lateinit var inventory: InventoryManager
        private set
    lateinit var puzzles: PuzzleSystem
        private set
    lateinit var hints: HintManager
        private set
    lateinit var performance: PerformanceMonitor
        private set

    var settings: SettingsData = SettingsData()
        private set
    var saveData: GameSaveData = GameSaveData()
        private set

    override fun create() {
        Gdx.input.setCatchKey(com.badlogic.gdx.Input.Keys.BACK, true)

        batch = SpriteBatch()
        pixelTexture = createPixelTexture()
        saveManager = SaveManager()
        settings = saveManager.loadSettings()
        saveData = saveManager.loadGame()

        assets = GameAssetManager()
        assets.preloadShared()

        fonts = FontManager(platformTextBridge)
        fonts.init()

        audio = AudioManager { settings }
        inventory = InventoryManager { saveData }
        puzzles = PuzzleSystem { saveData }
        hints = HintManager()
        performance = PerformanceMonitor(settings.currentGraphicsQuality())

        openMainMenu()
    }

    fun currentLanguage(): Language = settings.currentLanguage()

    fun updateSettings(mutator: (SettingsData) -> Unit) {
        mutator(settings)
        saveManager.saveSettings(settings)
        audio.updateVolumes()
        performance.setUserQuality(settings.currentGraphicsQuality())
    }

    fun autoSave() {
        saveManager.saveGame(saveData)
    }

    fun resetSavedProgress() {
        saveData = saveManager.resetProgress()
        inventory.clearSelection()
    }

    fun playUiTap() {
        audio.playSfx(SfxCue.UI_TAP)
    }

    fun openMainMenu() {
        switchScreen(MainMenuScreen(this))
    }

    fun openChapterSelect() {
        switchScreen(ChapterSelectScreen(this))
    }

    fun openSettings(returnToPauseScene: SceneId? = null) {
        switchScreen(SettingsScreen(this, returnToPauseScene))
    }

    fun openCredits() {
        switchScreen(CreditsScreen(this))
    }

    fun startNewGame() {
        val unlocked = ArrayList(saveData.unlockedChapters)
        val completed = ArrayList(saveData.completedChapters)
        saveData = GameSaveData(
            hasActiveSave = true,
            currentChapterNumber = 1,
            currentSceneName = SceneId.CH1_BEDROOM.name,
            boyX = 560f,
            boyY = 148f,
            boyFacingRight = true,
            unlockedChapters = if (unlocked.isEmpty()) arrayListOf(1) else unlocked,
            completedChapters = completed
        )
        inventory.clearSelection()
        autoSave()
        openScene(SceneId.CH1_BEDROOM)
    }

    fun startChapter(chapter: ChapterId) {
        if (!chapter.implemented) return
        when (chapter) {
            ChapterId.CH1_MYSTERIOUS_NIGHT -> {
                saveData.currentChapterNumber = 1
                saveData.currentSceneName = SceneId.CH1_BEDROOM.name
                saveData.boyX = 560f
                saveData.boyY = 148f
                saveData.boyFacingRight = true
                saveData.setFlag("ch1_intro_seen", false)
                autoSave()
                openScene(SceneId.CH1_BEDROOM)
            }
            else -> Unit
        }
    }

    fun continueGame() {
        if (!saveData.hasActiveSave) {
            startNewGame()
            return
        }
        val target = saveData.currentScene()
        openScene(target)
    }

    fun openScene(scene: SceneId, startPaused: Boolean = false) {
        assets.loadChapterAssets(scene.chapter)
        hints.resetForScene()
        saveData.currentChapterNumber = scene.chapter.number
        saveData.currentSceneName = scene.name
        autoSave()

        val next: Screen = when (scene) {
            SceneId.CH1_BEDROOM -> Chapter1BedroomScreen(this, startPaused)
            SceneId.CH1_RAVENS_DREAM -> Chapter1DreamScreen(this, startPaused)
        }
        switchScreen(next)
    }

    fun handleAndroidBack(): Boolean {
        val current = getScreen()
        if (current is BackHandler) {
            return current.onBackPressed()
        }
        return false
    }

    private fun switchScreen(next: Screen) {
        val previous = getScreen()
        setScreen(next)
        previous?.dispose()
    }

    override fun pause() {
        super.pause()
        audio.onAppPause()
        if (saveData.hasActiveSave) {
            saveManager.saveGame(saveData)
        }
    }

    override fun resume() {
        super.resume()
        audio.onAppResume()
    }

    override fun dispose() {
        getScreen()?.dispose()
        audio.dispose()
        fonts.dispose()
        assets.dispose()
        pixelTexture.dispose()
        batch.dispose()
    }

    private fun createPixelTexture(): Texture {
        val pixmap = Pixmap(1, 1, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color.WHITE)
        pixmap.fill()
        val tex = Texture(pixmap)
        pixmap.dispose()
        return tex
    }
}
