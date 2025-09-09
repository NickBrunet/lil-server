package com.k9lil.profile.player;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.k9lil.profile.events.*;
import com.k9lil.profile.permissions.*;
import com.k9lil.profile.LilProfile;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.util.*;

public class PlayerProfileFileHandler {

    // == ATTRIBUTES ==
    private final LilProfile plugin;
    private final RankManager rankManager;
    private final ProfileManager profileManager;
    private final File dataRoot;
    private final Gson gson;

    // == CONSTRUCTOR ==
    public PlayerProfileFileHandler(LilProfile plugin) {
        this.plugin = plugin;
        this.rankManager = plugin.getRankManager();
        this.profileManager = plugin.getProfileManager();

        this.dataRoot = new File(plugin.getDataFolder(), "data/player-profiles");
        if (!dataRoot.exists()) dataRoot.mkdirs();
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    // == GET ALL PROFILE IDS OF A PLAYER ==
    public List<String> getProfileIds(UUID uuid) {
        File playerFolder = new File(dataRoot, uuid.toString());
        if (!playerFolder.exists() || !playerFolder.isDirectory()) return Collections.emptyList();

        File[] files = playerFolder.listFiles((dir, name) ->
                name.startsWith("profile-") && name.endsWith(".json")
        );

        if (files == null) return Collections.emptyList();

        List<String> profileIds = new ArrayList<>();
        for (File file : files) {
            profileIds.add(extractProfileId(file));
        }
        return profileIds;
    }

    // == LOAD PROFILE ==
    public PlayerProfile load(UUID uuid, String profileId) {
        File playerFolder = new File(dataRoot, uuid.toString());

        if (!playerFolder.exists()) {
            playerFolder.mkdirs();
        }

        // == LOAD SPECIFIC PROFILE ==
        if (profileId != null) {
            File file = new File(playerFolder, "profile-" + profileId + ".json");
            if (file.exists()) return tryLoad(file);

            plugin.getLogger().warning("Profile '" + profileId + "' not found for " + uuid + ", creating new.");
            return createAndSaveNewProfile(uuid, profileId, profileId.equals("staff") ? "HELPER" : "");
        }

        // == LOAD FIRST PROFILE FOUND ==
        File[] profiles = playerFolder.listFiles((dir, name) -> name.startsWith("profile-") && name.endsWith(".json"));
        if (profiles != null && profiles.length > 0) {
            plugin.getLogger().info("Loading first profile for " + uuid + ": " + profiles[0].getName());
            return tryLoad(profiles[0]);
        }

        // == NO PROFILES EXIST ==
        String newId = generateRandomProfileId();
        plugin.getLogger().warning("No profiles found for " + uuid + ". Creating new: " + newId);
        PlayerProfile profile = createAndSaveNewProfile(uuid, newId, "");
        plugin.getLogger().info("[LOAD] " + profileSummary(profile));

        Bukkit.getPluginManager().callEvent(new ProfileLoadEvent(profile));

        return profile;
    }

    // == SAVE PROFILE ==
    public void save(PlayerProfile profile) {

        File playerFolder = new File(dataRoot, profile.getUUID().toString());
        if (!playerFolder.exists()) playerFolder.mkdirs();

        String profileId = profile.getProfileId();

        File file = new File(playerFolder, "profile-" + profileId + ".json");

        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(profile, writer);

            plugin.getLogger().info("[SAVE] " + profileSummary(profile));

            Bukkit.getPluginManager().callEvent(new ProfileSaveEvent(profile));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // == HELPERS ==

    private PlayerProfile tryLoad(File file) {
        try (FileReader reader = new FileReader(file)) {
            PlayerProfile profile = gson.fromJson(reader, PlayerProfile.class);
            profile.setProfileId(extractProfileId(file));

            plugin.getLogger().info("[LOAD] " + profileSummary(profile));

            Bukkit.getPluginManager().callEvent(new ProfileLoadEvent(profile));

            return profile;
        } catch (IOException e) {
            plugin.getLogger().warning("Failed to load profile: " + file.getName());
            e.printStackTrace();
            return createDefaultProfile(extractUUID(file), extractProfileId(file), "");
        }
    }

    public PlayerProfile createAndSaveNewProfile(UUID uuid, String profileId, String rankId) {
        PlayerProfile profile = createDefaultProfile(uuid, profileId, rankId);

        plugin.getLogger().info("[CREATE] " + profileSummary(profile));
        save(profile);

        return profile;
    }

    private PlayerProfile createDefaultProfile(UUID uuid, String profileId, String rankId) {
        int level = plugin.getConfig().getInt("starting-level", 1);
        int xp = plugin.getConfig().getInt("starting-xp", 0);
        int coins = plugin.getConfig().getInt("starting-coins", 0);
        int souls = plugin.getConfig().getInt("starting-souls", 0);

        PlayerProfile profile = new PlayerProfile(uuid, level, xp);
        profile.setCoins(coins);
        profile.setSouls(souls);
        profile.setProfileId(profileId != null ? profileId : generateRandomProfileId());
        profile.setRank(rankManager.getRank(rankId == null || rankId.isEmpty() ? "PLAYER" : rankId));

        return profile;
    }

    private String generateRandomProfileId() {
        return UUID.randomUUID().toString().substring(0, 11).replaceAll("-", "");
    }

    private UUID extractUUID(File file) {
        try {
            return UUID.fromString(file.getParentFile().getName());
        } catch (IllegalArgumentException e) {
            return UUID.randomUUID();
        }
    }

    private String extractProfileId(File file) {
        String name = file.getName();
        if (name.startsWith("profile-") && name.endsWith(".json")) {
            return name.substring("profile-".length(), name.length() - ".json".length());
        }
        return generateRandomProfileId();
    }

    public String getStaffProfileId(UUID uuid) {
        File playerFolder = new File(dataRoot, uuid.toString());
        if (!playerFolder.exists()) return null;

        File[] files = playerFolder.listFiles((dir, name) -> name.startsWith("profile-") && name.endsWith(".json"));
        if (files == null) return null;

        for (File file : files) {
            try (Reader reader = new FileReader(file)) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();

                if (!json.has("rank")) continue;
                JsonObject rankObj = json.getAsJsonObject("rank");
                if (!rankObj.has("id")) continue;

                String rankId = rankObj.get("id").getAsString();
                Rank rank = rankManager.getRank(rankId); // use your safe lookup method here
                if (rank != null && rank.isStaffRank()) {
                    String fileName = file.getName(); // "profile-abc123.json"
                    return fileName.substring(8, fileName.length() - 5); // → "abc123"
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to scan profile file: " + file.getName());
            }
        }

        return null;
    }





    public File getDataFolder() {
        return dataRoot;
    }

    private String profileSummary(PlayerProfile profile) {
        return "Profile '" + profile.getProfileId() + "' for UUID " + profile.getUUID()
                + " | Level: " + profile.getLevel()
                + ", XP: " + profile.getCurrentXP()
                + ", Coins: " + profile.getCoins()
                + ", Souls: " + profile.getSouls()
                + ", Staff: " + profile.isStaff()
                + ", Rank: " + profile.getRank().getId();
    }

}
