package com.k9lil.core.listeners;

import com.k9lil.core.LilCore;
import com.k9lil.core.scoreboard.ScoreboardManager;
import com.k9lil.core.utils.ColorUtil;
import com.k9lil.profile.events.ProfileLevelUpEvent;
import com.k9lil.profile.events.ProfileLoadEvent;
import com.k9lil.profile.player.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.entity.Player;

public class ProfileListener implements Listener {

    // == ATTRIBUTES ==
    private final LilCore plugin;
    private final ProfileManager profileManager;
    private ScoreboardManager scoreboardManager;

    // == CONSTRUCTOR ==
    public ProfileListener(LilCore plugin) {
        this.plugin = plugin;
        this.profileManager = plugin.getProfileManager();
        this.scoreboardManager = plugin.getScoreboardManager();
    }

    // == ON JOIN ==
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        PlayerProfile profile = profileManager.loadOrCreateDefault(player.getUniqueId());

        String prefix = profile.getRank().getPrefix();
        event.setJoinMessage(ColorUtil.format("&8[&a+&8] " + prefix + player.getName()));
    }


    // == ON QUIT ==
    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        PlayerProfile profile = profileManager.getActiveProfile(player.getUniqueId());

        String prefix = profile.getRank().getPrefix();
        event.setQuitMessage(ColorUtil.format("&8[&c-&8] " + prefix + player.getName()));

        profileManager.unload(player.getUniqueId());
    }

    @EventHandler
    public void onProfileLevelUp(ProfileLevelUpEvent event) {
        PlayerProfile profile = event.getProfile();
        Player player = profile.getPlayer();
        int newLevel = event.getNewLevel();

        if (player != null && player.isOnline()) {
            plugin.sendTitle(player, plugin.getCorePrefix(), "&7You leveled up to &bLevel " + newLevel, 3);
        }
    }

    @EventHandler
    public void onProfileLoad(ProfileLoadEvent event) {
        PlayerProfile profile = event.getProfile();
        Player player = profile.getPlayer();

        if (player != null) {
            scoreboardManager.loadProfile(player, profile);
        }
    }
}
