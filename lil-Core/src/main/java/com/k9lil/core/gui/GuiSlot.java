package com.k9lil.core.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.function.BiConsumer;

public class GuiSlot {

    private final int slot;
    private final ItemStack item;
    private final BiConsumer<Player, InventoryClickEvent> onClick;

    public GuiSlot(int slot, ItemStack item, BiConsumer<Player, InventoryClickEvent> onClick) {
        this.slot = slot;
        this.item = item;
        this.onClick = onClick;
    }

    public int getSlot() {
        return slot;
    }

    public ItemStack getItem() {
        return item;
    }

    public void handleClick(Player player, InventoryClickEvent event) {
        if (onClick != null) {
            onClick.accept(player, event);
        }
    }
}
