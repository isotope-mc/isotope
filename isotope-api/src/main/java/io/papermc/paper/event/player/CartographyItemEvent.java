package io.papermc.paper.event.player;

import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.CartographyInventory;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;

/**
 * Called when the recipe of an Item is completed inside a cartography table.
 */
public class CartographyItemEvent extends InventoryClickEvent {
    @ApiStatus.Internal
    public CartographyItemEvent(@NotNull InventoryView view, @NotNull InventoryType.SlotType type, int slot, @NotNull ClickType click, @NotNull InventoryAction action) {
        super(view, type, slot, click, action);
    }

    @ApiStatus.Internal
    public CartographyItemEvent(@NotNull InventoryView view, @NotNull InventoryType.SlotType type, int slot, @NotNull ClickType click, @NotNull InventoryAction action, int key) {
        super(view, type, slot, click, action, key);
    }

    @NotNull
    @Override
    public CartographyInventory getInventory() {
        return (CartographyInventory) super.getInventory();
    }
}
