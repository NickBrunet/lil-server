package com.k9lil.core.utils;

import com.k9lil.core.LilCore;
import org.bukkit.configuration.file.FileConfiguration;
import com.k9lil.profile.player.*;
import org.bukkit.entity.Player;

public class ChatFormat {

    private final LilCore plugin;
    private FileConfiguration config;
    private final ProfileManager profileManager;

    public ChatFormat(LilCore plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
        this.profileManager = plugin.getProfileManager();
    }

    public void reloadChatFormatConfig(){
        this.config = plugin.getConfig();
    }

    public String format(Player player, String message) {
        PlayerProfile profile = profileManager.getActiveProfile(player.getUniqueId());

        String format = config.getString("chat.format", "{rank}{player}&8: {message}");

        format = format
                .replace("{rank}", profile.getRank().getPrefix())
                .replace("{player}", player.getName())
                .replace("{message}", profile.getRank().getMessageColor() + message);

        return ColorText.format(format);
    }
}
