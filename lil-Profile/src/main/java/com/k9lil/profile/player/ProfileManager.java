package com.k9lil.profile.player;

import java.io.*;
import java.util.*;

import com.k9lil.profile.permissions.*;
import com.k9lil.profile.LilProfile;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ProfileManager {

    // == ATTRIBUTES ==
    private final LilProfile plugin;
    private final RankManager rankManager;
    private final PlayerProfileFileHandler fileHandler;
    private final HashMap<UUID, PlayerProfile> activeProfiles = new HashMap<>();

    // == CONSTRUCTOR ==
    public ProfileManager(LilProfile plugin) {
        this.plugin = plugin;
        this.rankManager = plugin.getRankManager();
        this.fileHandler = new PlayerProfileFileHandler(plugin);
    }

    // == LOAD OR CREATE DEFAULT PROFILE ==
    public PlayerProfile loadOrCreateDefault(UUID uuid) {
        PlayerProfile profile = fileHandler.load(uuid, null); // Load first or create
        activeProfiles.put(uuid, profile);

        return profile;
    }

    // == SAVE AND REMOVE ON QUIT ==
    public void unload(UUID uuid) {
        PlayerProfile profile = activeProfiles.remove(uuid);
        if (profile != null) fileHandler.save(profile);
    }

    // == SWITCH PROFILE ==
    public boolean switchProfile(Player player, String profileId) {
        UUID uuid = player.getUniqueId();

        // == Verify profile file exists ==
        File profileFile = new File(
                new File(fileHandler.getDataFolder(), uuid.toString()),
                "profile-" + profileId + ".json"
        );

        if (!profileFile.exists()) {
            player.sendMessage("§cProfile '" + profileId + "' does not exist.");
            return false;
        }

        // == Save current profile ==
        PlayerProfile oldProfile = activeProfiles.get(uuid);
        if (oldProfile != null) fileHandler.save(oldProfile);

        // == Load new profile ==
        PlayerProfile newProfile = fileHandler.load(uuid, profileId);
        activeProfiles.put(uuid, newProfile);

        player.sendMessage("§eSwitched to profile: §6" + newProfile.getProfileId());
        return true;
    }


    // == CREATE STAFF PROFILE (CONSOLE ONLY) ==
    public boolean createStaffProfile(UUID uuid) {
        String staffProfileId = fileHandler.getStaffProfileId(uuid);

        // make sure they don't have a staff profile already
        if (staffProfileId == null) {
            fileHandler.createAndSaveNewProfile(uuid, staffProfileId, "HELPER");
            return true;
        }
        return false;
    }


    // == VALIDATE SENDER IS A STAFF PROFILE ==
    public PlayerProfile validateStaffSender(CommandSender sender) {
        if (!(sender instanceof Player player)) return null;

        PlayerProfile profile = getActiveProfile(player.getUniqueId());
        if (profile != null && profile.isStaff()) {
            return profile;
        }
        return null;
    }

    public PlayerProfile profileFromId(String profileId) {
        for (PlayerProfile profile : activeProfiles.values()){
            if (profile.getProfileId().equalsIgnoreCase(profileId)) return profile;
        }

        return null;
    }

    // == GET ACTIVE PROFILES ==
    public PlayerProfile getActiveProfile(UUID uuid) {
        return activeProfiles.get(uuid);
    }
    public PlayerProfile getActiveProfile(String profileId) {
        return profileFromId(profileId);
    }
    public boolean isActiveProfile(UUID uuid){ return activeProfiles.get(uuid) != null; }
    public boolean isActiveProfile(String profileId){ return profileFromId(profileId) != null; }
    public List<String> getProfileIds(UUID uuid) {
        return fileHandler.getProfileIds(uuid);
    }

    // == GET PROFILE FROM UUID AND PROFILE ID ==
    public PlayerProfile getProfileFromFile(UUID uuid, String profileId) {
        return fileHandler.load(uuid, profileId);
    }


    // == VERIFY RANK WEIGHTS FOR PERMISSION ==
    public boolean hasRank(Player player, String requiredRankId) {
        if (player.isOp()) return true;

        Rank requiredRank = rankManager.getRank(requiredRankId);

        PlayerProfile profile = getActiveProfile(player.getUniqueId());
        return profile != null && profile.getRank().getWeight() >= requiredRank.getWeight();
    }
}
