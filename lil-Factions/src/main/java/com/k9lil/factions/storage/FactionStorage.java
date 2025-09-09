package com.k9lil.factions.storage;

import com.google.gson.*;
import com.k9lil.factions.helpers.ReflectionHelper;
import com.k9lil.factions.managers.FactionManager;
import com.k9lil.factions.utils.LocationAdapter;
import com.k9lil.profile.player.*;
import com.k9lil.factions.LilFactions;
import com.k9lil.factions.models.*;
import org.bukkit.Location;

import java.io.*;
import java.util.*;

public class FactionStorage {

    private final LilFactions plugin;
    private final ProfileManager profileManager;
    private final FactionManager factionManager;

    private final File factionFolder;
    private final Gson gson;

    public FactionStorage(LilFactions plugin, File pluginFolder) {
        this.plugin = plugin;
        this.profileManager = plugin.getProfileManager();
        this.factionManager = plugin.getFactionManager();

        this.factionFolder = new File(pluginFolder, "factions");
        if (!factionFolder.exists()) factionFolder.mkdirs();

        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(org.bukkit.Location.class, new LocationAdapter())
                .create();

        loadFactions(factionManager, profileManager);
    }

    public void saveFaction(Faction faction) {
        File file = new File(factionFolder, faction.getId().toString() + ".json");

        Map<String, Object> data = new HashMap<>();
        data.put("id", faction.getId().toString());
        data.put("name", faction.getName());

        // Save members
        List<Map<String, String>> members = new ArrayList<>();
        for (FactionMember member : faction.getMembers().values()) {
            Map<String, String> entry = new HashMap<>();
            entry.put("profileId", member.getProfileId());
            entry.put("uuid", member.getPlayerUUID().toString());
            entry.put("rank", member.getRank().name());
            members.add(entry);
        }
        data.put("members", members);

        // Save claims
        List<Map<String, Object>> claims = new ArrayList<>();
        for (Claim claim : faction.getClaims()) {
            Map<String, Object> claimData = new HashMap<>();
            claimData.put("world", claim.getWorldName());
            claimData.put("x", claim.getX());
            claimData.put("z", claim.getZ());
            claims.add(claimData);
        }
        data.put("claims", claims);

        // Save defenses
        List<Map<String, Object>> defenses = new ArrayList<>();
        for (Defense defense : faction.getDefenses()) {
            Map<String, Object> defData = new HashMap<>();
            defData.put("location", defense.getLocation());
            defData.put("id", defense.getCustomItemId());
            defData.put("health", defense.getCurrentHealth());
            defenses.add(defData);
        }
        data.put("defenses", defenses);


        try (Writer writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public void saveFactions(Collection<Faction> factions) {
        plugin.getLogger().info("Reading faction data from memory...");

        File[] files = factionFolder.listFiles((dir, name) -> name.endsWith(".json"));
        if (files != null) {
            for (File file : files) {
                file.delete();
            }
        }

        for (Faction faction : factions) {
            saveFaction(faction);
        }
        plugin.getLogger().info("Successfully saved " + factions.size() + " faction's data to storage.");
    }

    public void loadFactions(FactionManager factionManager, ProfileManager profileManager) {
        File[] files = factionFolder.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null) return;

        plugin.getLogger().info("Reading faction data from files...");

        int errorsCount = 0;
        int claimsCount = 0;
        int defensesCount = 0;
        int membersCount = 0;
        int factionCount = files.length;
        for (File file : files) {
            try (Reader reader = new FileReader(file)) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();

                // Load core faction info
                UUID id = UUID.fromString(json.get("id").getAsString());
                String name = json.get("name").getAsString();

                Faction faction = new Faction(name);
                ReflectionHelper.setPrivateField(Faction.class, faction, "id", id);

                // Load members
                JsonArray members = json.getAsJsonArray("members");
                membersCount += members.size();
                for (JsonElement el : members) {
                    JsonObject obj = el.getAsJsonObject();

                    String profileId = obj.get("profileId").getAsString();
                    FactionRank rank = FactionRank.valueOf(obj.get("rank").getAsString());
                    UUID playerUUID = UUID.fromString(obj.get("uuid").getAsString());

                    factionManager.addMemberToFaction(profileId, playerUUID, faction, rank);
                    factionManager.linkProfileToFaction(profileId, faction);
                }

                // Register the faction before claims are loaded
                factionManager.registerFaction(faction);

                // Load claims
                if (json.has("claims")) {
                    JsonArray claims = json.getAsJsonArray("claims");
                    claimsCount += claims.size();
                    for (JsonElement el : claims) {
                        JsonObject claimObj = el.getAsJsonObject();
                        String world = claimObj.get("world").getAsString();
                        int x = claimObj.get("x").getAsInt();
                        int z = claimObj.get("z").getAsInt();

                        Claim claim = new Claim(world, x, z);
                        factionManager.claimChunk(faction, claim.getChunk());
                    }
                }

                // Load Defenses
                if (json.has("defenses")) {
                    JsonArray defenses = json.getAsJsonArray("defenses");
                    defensesCount += defenses.size();
                    for (JsonElement el : defenses) {
                        JsonObject obj = el.getAsJsonObject();

                        Location loc = gson.fromJson(obj.get("location"), Location.class);
                        String itemId = obj.get("id").getAsString();
                        int health = obj.get("health").getAsInt();

                        Defense defense = new Defense(loc, itemId, health);
                        factionManager.getDefenseAssistant().addDefense(faction, defense);
                    }
                }


            } catch (Exception e) {
                errorsCount += 1;
                System.err.println("Failed to load faction from file: " + file.getName());
                e.printStackTrace();
            }
        }
        plugin.getLogger().info("Successfully loaded " + (factionCount - errorsCount) + " factions with " + membersCount + " members across " + claimsCount + " claims with " + defensesCount + " defenses to memory." );
    }

}
