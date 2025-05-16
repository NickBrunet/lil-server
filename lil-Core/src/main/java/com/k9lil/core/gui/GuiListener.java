package com.k9lil.core.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;

public class GuiListener implements Listener {

    @EventHandler
    public void onGuiClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        GuiSession session = GuiManager.getSession(player);
        if (session == null) return;

        if (event.getView().getTopInventory().equals(session.getCurrentGui().getInventory())) {
            session.handleClick(event); // Delegates to current Gui
        }
    }

    @EventHandler
    public void onGuiClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;

        GuiSession session = GuiManager.getSession(player);
        if (session != null) {
            GuiManager.closeGui(player); // Session cleanup
        }
    }
}
