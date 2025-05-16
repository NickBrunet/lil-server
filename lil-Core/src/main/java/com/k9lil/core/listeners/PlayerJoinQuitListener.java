package com.k9lil.core.listeners;

import com.k9lil.core.LilCore;
import com.k9lil.core.utils.ColorText;
import com.k9lil.profile.player.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.entity.Player;

public class PlayerJoinQuitListener implements Listener {

    // == ATTRIBUTES ==
    private final LilCore plugin;
    private final ProfileManager profileManager;

    // == CONSTRUCTOR ==
    public PlayerJoinQuitListener(LilCore plugin) {
        this.plugin = plugin;
        this.profileManager = plugin.getProfileManager();
    }

    // == ON JOIN ==
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        PlayerProfile profile = profileManager.loadOrCreateDefault(player.getUniqueId());

        String prefix = profile.getRank().getPrefix();
        event.setJoinMessage(ColorText.format("&8[&a+&8] " + prefix + player.getName()));
    }


    // == ON QUIT ==
    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        PlayerProfile profile = profileManager.getActiveProfile(player.getUniqueId());

        String prefix = profile.getRank().getPrefix();
        event.setQuitMessage(ColorText.format("&8[&c-&8] " + prefix + player.getName()));

        profileManager.unload(player.getUniqueId());
    }
}
