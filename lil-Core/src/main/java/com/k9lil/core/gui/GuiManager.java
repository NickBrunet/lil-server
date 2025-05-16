package com.k9lil.core.gui;

import com.k9lil.core.LilCore;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;


import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GuiManager {

    private static final Map<String, Gui> registeredGuis = new HashMap<>();
    private static final Map<UUID, GuiSession> activeSessions = new HashMap<>();

    private static LilCore plugin;
    private static FileConfiguration config;

    public static void reloadConfig(LilCore plugin){
        GuiManager.plugin = plugin;
        GuiManager.config = plugin.getGuisConfig();

        ConfigurationSection menus = config.getConfigurationSection("menus");
        if (menus != null) {
            for (String id : menus.getKeys(false)) {
                ConfigurationSection section = menus.getConfigurationSection(id);
                if (section == null) continue;

                String type = section.getString("type", "menu");
                if (type.equalsIgnoreCase("menu")) {
                    registerGui(id, new GuiMenu(plugin, section));
                }
                // future: shop, etc.
            }
        }
    }

    public static void registerGui(String name, Gui gui) {
        registeredGuis.put(name.toLowerCase(), gui);
    }

    public static void openGui(Player player, String name) {
        Gui gui = registeredGuis.get(name.toLowerCase());
        if (gui == null) {
            player.sendMessage("§cGUI not found: " + name);
            return;
        }

        GuiSession session = new GuiSession(player.getUniqueId(), gui);
        activeSessions.put(player.getUniqueId(), session);
        gui.open(player, session);
    }

    public static void closeGui(Player player) {
        activeSessions.remove(player.getUniqueId());
    }

    public static GuiSession getSession(Player player) {
        return activeSessions.get(player.getUniqueId());
    }
}
