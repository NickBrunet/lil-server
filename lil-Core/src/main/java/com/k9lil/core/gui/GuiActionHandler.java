package com.k9lil.core.gui;

import org.bukkit.entity.Player;

public class GuiActionHandler {

    public static void handle(Player player, String action) {
        if (action == null || action.isEmpty()) return;

        if (action.equalsIgnoreCase("close")) {
            player.closeInventory();
        }
        else if (action.toLowerCase().startsWith("command:")) {
            String cmd = action.substring("command:".length());
            player.performCommand(cmd);
        }
        else if (action.toLowerCase().startsWith("open:")) {
            String gui = action.substring("open:".length());
            GuiManager.openGui(player, gui);
        }
        else {
            player.sendMessage("§cUnknown GUI action: " + action);
        }
    }
}
