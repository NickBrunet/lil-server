package com.k9lil.core.listeners;

import com.k9lil.profile.events.ProfileLevelUpEvent;
import com.k9lil.profile.player.PlayerProfile;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class ProfileLevelUpListener implements Listener {

    @EventHandler
    public void onProfileLevelUp(ProfileLevelUpEvent event) {
        PlayerProfile profile = event.getProfile();
        Player player = profile.getPlayer();
        int newLevel = event.getNewLevel();

        if (player != null && player.isOnline()) {
            player.sendMessage("§6⤴ You leveled up to §bLevel " + newLevel + "§6!");
        }
    }
}
