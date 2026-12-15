package com.omar.boyandnimo.assets

import com.badlogic.gdx.assets.AssetManager
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.utils.Disposable
import com.omar.boyandnimo.model.ChapterId

/**
 * Manages shared permanent textures and chapter-scoped textures so heavy assets
 * from unopened chapters are never held in memory simultaneously (4 GB RAM target).
 */
class GameAssetManager : Disposable {
    private val sharedManager = AssetManager()
    private val chapterManager = AssetManager()
    private var loadedChapter: ChapterId? = null
    private val loadedChapterPaths = mutableListOf<String>()

    fun preloadShared() {
        val sharedTextures = listOf(
            "generated/ui/menu_bg_jungle.png",
            "generated/ui/credits_boy_nimo_finale.png",
            "generated/sprites/boy_explorer_sheet.png",
            "generated/sprites/nimo_companion_sheet.png"
        )
        for (path in sharedTextures) {
            if (com.badlogic.gdx.Gdx.files.internal(path).exists()) {
                sharedManager.load(path, Texture::class.java)
            }
        }
        sharedManager.finishLoading()
        applyLinearFilter(sharedManager)
    }

    fun loadChapterAssets(chapter: ChapterId) {
        if (loadedChapter == chapter) return

        // Unload previous chapter's heavy assets before loading next
        for (path in loadedChapterPaths) {
            if (chapterManager.isLoaded(path)) {
                chapterManager.unload(path)
            }
        }
        loadedChapterPaths.clear()

        val paths = when (chapter) {
            ChapterId.CH1_MYSTERIOUS_NIGHT -> listOf(
                "generated/backgrounds/ch1_bedroom_bg.png",
                "generated/backgrounds/ch1_ravens_dream_bg.png",
                "generated/sprites/boy_pajama_sheet.png",
                "generated/sprites/boy_pajama_sleeping.png",
                "generated/sprites/ravens_red_eyes_sheet.png"
            )
            else -> emptyList()
        }

        for (path in paths) {
            if (com.badlogic.gdx.Gdx.files.internal(path).exists()) {
                chapterManager.load(path, Texture::class.java)
                loadedChapterPaths.add(path)
            }
        }
        chapterManager.finishLoading()
        applyLinearFilter(chapterManager)
        loadedChapter = chapter
    }

    fun getTexture(path: String): Texture? {
        if (sharedManager.isLoaded(path, Texture::class.java)) {
            return sharedManager.get(path, Texture::class.java)
        }
        if (chapterManager.isLoaded(path, Texture::class.java)) {
            return chapterManager.get(path, Texture::class.java)
        }
        return null
    }

    private fun applyLinearFilter(manager: AssetManager) {
        val textures = com.badlogic.gdx.utils.Array<Texture>()
        manager.getAll(Texture::class.java, textures)
        for (i in 0 until textures.size) {
            textures[i].setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        }
    }

    override fun dispose() {
        chapterManager.dispose()
        sharedManager.dispose()
    }
}
