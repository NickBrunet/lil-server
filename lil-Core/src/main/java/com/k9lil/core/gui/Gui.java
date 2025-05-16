package com.k9lil.core.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;

import java.util.Map;

public interface Gui {

    /**
     * Called when the GUI is first opened.
     */
    void open(Player player, GuiSession session);

    /**
     * Called when a player clicks inside the GUI.
     */
    default void handleClick(InventoryClickEvent event, GuiSession session) {
        int slot = event.getRawSlot();
        GuiSlot guiSlot = getGuiSlots().get(slot);
        if (guiSlot != null) {
            guiSlot.handleClick((Player) event.getWhoClicked(), event);
        }
    }

    /**
     * Return the inventory to be shown.
     */
    Inventory getInventory();

    /**
     * Returns the layout of clickable slots.
     */
    Map<Integer, GuiSlot> getGuiSlots();

    /**
     * Optional: GUI to go back to when pressing a back button.
     */
    default String getBackGui() {
        return null;
    }
}