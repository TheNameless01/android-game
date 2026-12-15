package com.omar.boyandnimo.ui

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.Rectangle
import com.omar.boyandnimo.interaction.CombineResult
import com.omar.boyandnimo.interaction.InventoryManager
import com.omar.boyandnimo.l10n.FontManager
import com.omar.boyandnimo.l10n.LocalizationManager
import com.omar.boyandnimo.model.ItemId
import com.omar.boyandnimo.model.Language

/**
 * Collapsible adventure inventory drawer anchored cleanly in the bottom-left safe zone.
 * Supports inspecting items, selecting items for hotspot use, and non-destructive item combination.
 */
class InventoryBar(private val inventory: InventoryManager) {
    var expanded = false
        private set

    val toggleBounds = Rectangle(UiTheme.SAFE_X, UiTheme.SAFE_Y, 185f, 48f)
    private val drawerBounds = Rectangle(UiTheme.SAFE_X, UiTheme.SAFE_Y + 56f, 640f, 88f)
    private val closeBounds = Rectangle(drawerBounds.x + drawerBounds.width - 42f, drawerBounds.y + drawerBounds.height - 38f, 32f, 32f)

    fun handleTap(
        x: Float,
        y: Float,
        onInspectMessage: (String) -> Unit,
        onCombineResult: (CombineResult) -> Unit,
        onUiTap: () -> Unit
    ): Boolean {
        if (toggleBounds.contains(x, y)) {
            expanded = !expanded
            onUiTap()
            return true
        }
        if (!expanded) return false

        if (closeBounds.contains(x, y)) {
            expanded = false
            onUiTap()
            return true
        }

        if (!drawerBounds.contains(x, y)) return false

        val items = inventory.items()
        val slotSize = 68f
        val startX = drawerBounds.x + 16f
        val slotY = drawerBounds.y + 10f
        items.forEachIndexed { idx, item ->
            val slotRect = Rectangle(startX + idx * (slotSize + 10f), slotY, slotSize, slotSize)
            if (slotRect.contains(x, y)) {
                val previous = inventory.selectedItem
                if (previous != null && previous != item) {
                    val result = inventory.combineItems(previous, item)
                    inventory.clearSelection()
                    onCombineResult(result)
                } else {
                    inventory.selectOrDeselect(item)
                    onInspectMessage(item.descKey)
                }
                onUiTap()
                return true
            }
        }
        return true
    }

    fun collapse() {
        expanded = false
    }

    fun draw(
        batch: SpriteBatch,
        pixel: Texture,
        fonts: FontManager,
        language: Language,
        getIconTexture: (ItemId) -> Texture?
    ) {
        val items = inventory.items()
        val label = if (items.isEmpty()) {
            LocalizationManager.text("hud.inventory_empty", language)
        } else {
            val selected = inventory.selectedItem
            if (selected != null) LocalizationManager.text(selected.nameKey, language)
            else "${items.size}"
        }

        UiDrawer.drawButton(
            batch = batch,
            pixel = pixel,
            fonts = fonts,
            bounds = toggleBounds,
            label = label,
            language = language,
            highlighted = expanded || inventory.selectedItem != null,
            scale = 0.85f
        )

        if (!expanded) return

        UiDrawer.drawPanel(
            batch, pixel,
            drawerBounds.x, drawerBounds.y, drawerBounds.width, drawerBounds.height,
            UiTheme.PANEL_NIGHT, UiTheme.BORDER_GOLD, 2f
        )

        if (items.isEmpty()) {
            fonts.drawTextLine(
                batch = batch,
                logicalText = LocalizationManager.text("hud.inventory_empty", language),
                x = drawerBounds.x + 20f,
                y = drawerBounds.y + 52f,
                width = drawerBounds.width - 70f,
                language = language,
                style = FontManager.TextStyle.UI_SMALL,
                color = UiTheme.TEXT_MUTED,
                center = false
            )
        } else {
            val slotSize = 68f
            val startX = drawerBounds.x + 16f
            val slotY = drawerBounds.y + 10f
            items.forEachIndexed { idx, item ->
                val sx = startX + idx * (slotSize + 10f)
                val isSelected = inventory.selectedItem == item
                UiDrawer.drawPanel(
                    batch, pixel,
                    sx, slotY, slotSize, slotSize,
                    if (isSelected) UiTheme.BTN_ACTIVE else UiTheme.BTN_IDLE,
                    if (isSelected) UiTheme.TEXT_GOLD else UiTheme.BORDER_SOFT,
                    2f
                )
                val tex = getIconTexture(item)
                if (tex != null) {
                    batch.setColor(1f, 1f, 1f, 1f)
                    batch.draw(tex, sx + 8f, slotY + 8f, slotSize - 16f, slotSize - 16f)
                }
            }
        }

        UiDrawer.drawButton(
            batch, pixel, fonts, closeBounds, "×", Language.EN, highlighted = false, scale = 0.9f
        )
    }
}
