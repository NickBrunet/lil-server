package com.k9lil.core.listeners;

import com.k9lil.core.LilCore;
import com.k9lil.profile.events.ProfileLoadEvent;
import com.k9lil.profile.player.PlayerProfile;
import com.k9lil.core.essentials.ScoreboardManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public class ProfileLoadListener implements Listener {

    private final JavaPlugin plugin;
    private ScoreboardManager scoreboardManager;

    public ProfileLoadListener(LilCore plugin) {
        this.plugin = plugin;
        this.scoreboardManager = plugin.getScoreboardManager();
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
