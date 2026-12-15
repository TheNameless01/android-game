package com.omar.boyandnimo.interaction

import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.omar.boyandnimo.model.ItemId
import com.omar.boyandnimo.model.GameSaveData

/**
 * Interactive world element with tap region, walk-to approach anchor,
 * subtle tap glow feedback (no permanent intrusive markers), and story/optional flag.
 */
data class Hotspot(
    val id: String,
    val bounds: Rectangle,
    val approachPoint: Vector2,
    val faceRightOnArrival: Boolean = true,
    val isStoryCritical: Boolean = false,
    var enabled: Boolean = true,
    var pulseTimer: Float = 0f
) {
    fun triggerTapPulse() {
        pulseTimer = 0.55f
    }

    fun update(delta: Float) {
        if (pulseTimer > 0f) {
            pulseTimer = (pulseTimer - delta).coerceAtLeast(0f)
        }
    }
}

sealed class CombineResult {
    data class Combined(val createdItem: ItemId, val messageKey: String) : CombineResult()
    data class Incompatible(val reactionKey: String) : CombineResult()
}

/**
 * Adventure inventory supporting collect, inspect, select, use-on-hotspot,
 * and tap-to-combine without ever destroying items on invalid combinations.
 */
class InventoryManager(private val saveProvider: () -> GameSaveData) {
    var selectedItem: ItemId? = null
        private set

    fun items(): List<ItemId> =
        saveProvider().inventoryItems.mapNotNull { name ->
            ItemId.entries.firstOrNull { it.name == name }
        }

    fun hasItem(item: ItemId): Boolean = saveProvider().inventoryItems.contains(item.name)

    fun addItem(item: ItemId): Boolean {
        val list = saveProvider().inventoryItems
        if (list.contains(item.name)) return false
        list.add(item.name)
        return true
    }

    fun removeItem(item: ItemId) {
        saveProvider().inventoryItems.remove(item.name)
        if (selectedItem == item) selectedItem = null
    }

    fun selectOrDeselect(item: ItemId) {
        selectedItem = if (selectedItem == item) null else item
    }

    fun clearSelection() {
        selectedItem = null
    }

    /**
     * Combines two inventory items cleanly. Never destroys items on incompatible combinations.
     * Supports canonical Doctor Stoe feather + feather collector bag pairing in Chapter 7+.
     */
    fun combineItems(a: ItemId, b: ItemId): CombineResult {
        if (a == b) return CombineResult.Incompatible("hud.incompatible_combine")
        val pair = setOf(a, b)
        return if (pair == setOf(ItemId.STOE_FEATHER, ItemId.FEATHER_BAG)) {
            // Keep collector bag in inventory; feather is stored safely inside it
            removeItem(ItemId.STOE_FEATHER)
            CombineResult.Combined(ItemId.FEATHER_BAG, "item.feather_bag.desc")
        } else {
            CombineResult.Incompatible("hud.incompatible_combine")
        }
    }
}
