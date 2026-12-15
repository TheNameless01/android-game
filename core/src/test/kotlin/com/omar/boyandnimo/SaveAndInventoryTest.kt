package com.omar.boyandnimo

import com.badlogic.gdx.files.FileHandle
import com.omar.boyandnimo.interaction.CombineResult
import com.omar.boyandnimo.interaction.InventoryManager
import com.omar.boyandnimo.model.GameSaveData
import com.omar.boyandnimo.model.ItemId
import com.omar.boyandnimo.model.Language
import com.omar.boyandnimo.model.SceneId
import com.omar.boyandnimo.save.SaveManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SaveAndInventoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun saveAndLoadRoundTripAndRecoverFromBackup() {
        val dir = tempFolder.newFolder("save")
        val mgr = SaveManager { FileHandle(dir) }

        val data = GameSaveData(
            currentChapterNumber = 1,
            currentSceneName = SceneId.CH1_BEDROOM.name,
            boyX = 712f,
            boyY = 140f,
            boyFacingRight = false
        )
        data.addInventoryItemForTest(ItemId.GOLDEN_EGG)
        data.setFlag("ch1_lamp_on", true)
        mgr.saveGame(data)

        // Second save creates primary + backup
        data.boyX = 815f
        mgr.saveGame(data)

        val loaded = mgr.loadGame()
        assertTrue(loaded.hasActiveSave)
        assertEquals(815f, loaded.boyX, 0.01f)
        assertTrue(loaded.getFlag("ch1_lamp_on"))

        // Corrupt primary JSON to verify backup recovery
        dir.resolve("save_slot.json").writeText("{corrupted")
        val recovered = mgr.loadGame()
        assertTrue(recovered.hasActiveSave)
        assertEquals(SceneId.CH1_BEDROOM, recovered.currentScene())
    }

    @Test
    fun changingLanguageSettingDoesNotResetSaveProgress() {
        val dir = tempFolder.newFolder("save_lang")
        val mgr = SaveManager { FileHandle(dir) }
        val save = GameSaveData(boyX = 600f).apply { unlockChapter(2) }
        mgr.saveGame(save)

        val settings = mgr.loadSettings().apply { language = Language.AR.code }
        mgr.saveSettings(settings)

        assertTrue(mgr.loadGame().isChapterUnlocked(2))
        assertEquals(Language.AR, mgr.loadSettings().currentLanguage())
    }

    @Test
    fun incompatibleItemCombineDoesNotDestroyItems() {
        val save = GameSaveData()
        val inv = InventoryManager { save }
        inv.addItem(ItemId.GOLDEN_EGG)
        inv.addItem(ItemId.ROSE)

        val bad = inv.combineItems(ItemId.GOLDEN_EGG, ItemId.ROSE)
        assertTrue(bad is CombineResult.Incompatible)
        assertTrue(inv.hasItem(ItemId.GOLDEN_EGG))
        assertTrue(inv.hasItem(ItemId.ROSE))

        inv.addItem(ItemId.STOE_FEATHER)
        inv.addItem(ItemId.FEATHER_BAG)
        val good = inv.combineItems(ItemId.STOE_FEATHER, ItemId.FEATHER_BAG)
        assertTrue(good is CombineResult.Combined)
        assertTrue(inv.hasItem(ItemId.FEATHER_BAG))
        assertFalse(inv.hasItem(ItemId.STOE_FEATHER))
    }

    private fun GameSaveData.addInventoryItemForTest(item: ItemId) {
        if (!inventoryItems.contains(item.name)) inventoryItems.add(item.name)
    }
}
