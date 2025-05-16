package com.k9lil.core.essentials;

import com.k9lil.core.LilCore;
import com.k9lil.profile.permissions.Rank;
import com.k9lil.profile.player.*;
import org.bukkit.entity.Player;

import java.util.*;

public class ScoreboardManager {

    private final LilCore plugin;
    private final ProfileManager profileManager;
    private final Map<String, ScoreboardProfile> profilesById = new HashMap<>();
    private final Map<UUID, String> activeProfileIdByPlayer = new HashMap<>();

    public ScoreboardManager(LilCore plugin) {
        this.plugin = plugin;
        this.profileManager = plugin.getProfileManager();
    }

    public void reloadScoreboardConfig() {
        // Reload config values inside each ScoreboardProfile
        for (ScoreboardProfile scoreboardProfile : getAllScoreboardProfiles()) {
            scoreboardProfile.reloadScoreboardConfig();
        }
    }

    public void loadProfile(Player player, PlayerProfile profile) {
        String profileId = profile.getProfileId();

        // Stop old loop if exists
        String oldProfileId = activeProfileIdByPlayer.get(player.getUniqueId());
        if (oldProfileId != null && !oldProfileId.equals(profileId)) {
            ScoreboardProfile oldProfile = profilesById.get(oldProfileId);
            if (oldProfile != null) {
                oldProfile.stopSidebarLoop();
            }
        }

        // Create if not cached
        profilesById.computeIfAbsent(profileId, id -> new ScoreboardProfile(plugin, id));
        activeProfileIdByPlayer.put(player.getUniqueId(), profileId);

        ScoreboardProfile profileBoard = profilesById.get(profileId);
        player.setScoreboard(profileBoard.getScoreboard());

        // Assign everyone else to this board
        for (Player other : player.getServer().getOnlinePlayers()) {
            if (other.equals(player)) continue;
            PlayerProfile otherProfile = profileManager.getActiveProfile(other.getUniqueId());
            if (otherProfile != null) {
                profileBoard.assignPlayerToRank(other, otherProfile.getRank());
            }
        }

        // Assign this player to all other boards
        for (ScoreboardProfile otherBoard : profilesById.values()) {
            otherBoard.assignPlayerToRank(player, profile.getRank());
        }

        profileBoard.startSidebarLoop(player, profile);
    }

    public void updatePlayerRank(Player player, Rank newRank) {
        for (ScoreboardProfile board : profilesById.values()) {
            if (!board.isPlayerAssignedToRank(player, newRank)) {
                board.assignPlayerToRank(player, newRank);
            }
        }
    }

    public ScoreboardProfile getProfile(Player player) {
        String profileId = activeProfileIdByPlayer.get(player.getUniqueId());
        return profileId != null ? profilesById.get(profileId) : null;
    }

    public Collection<ScoreboardProfile> getAllScoreboardProfiles() {
        return profilesById.values();
    }
}
