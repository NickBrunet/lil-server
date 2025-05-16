package com.k9lil.factions.managers;

import com.google.gson.*;
import com.k9lil.factions.helpers.ReflectionHelper;
import com.k9lil.factions.utils.LocationAdapter;
import com.k9lil.profile.player.*;
import com.k9lil.factions.LilFactions;
import com.k9lil.factions.models.*;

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

        List<Map<String, String>> members = new ArrayList<>();
        for (FactionMember member : faction.getMembers().values()) {
            Map<String, String> entry = new HashMap<>();
            entry.put("profileId", member.getProfileId());
            entry.put("uuid", member.getPlayerUUID().toString());
            entry.put("rank", member.getRank().name());
            members.add(entry);
        }
        data.put("members", members);

        try (Writer writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveFactions(Collection<Faction> factions) {
        for (Faction faction : factions) {
            saveFaction(faction);
        }
    }

    public void loadFactions(FactionManager factionManager, ProfileManager profileManager) {
        File[] files = factionFolder.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null) return;

        for (File file : files) {
            try (Reader reader = new FileReader(file)) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();

                UUID id = UUID.fromString(json.get("id").getAsString());
                String name = json.get("name").getAsString();

                Faction faction = new Faction(name);
                ReflectionHelper.setPrivateField(Faction.class, faction, "id", id);

                JsonArray members = json.getAsJsonArray("members");
                for (JsonElement el : members) {
                    JsonObject obj = el.getAsJsonObject();
                    String profileId = obj.get("profileId").getAsString();
                    FactionRank rank = FactionRank.valueOf(obj.get("rank").getAsString());
                    UUID playerUuid = UUID.fromString(obj.get("uuid").getAsString());

                    PlayerProfile profile = profileManager.getProfileFromFile(playerUuid, profileId);;
                    if (profile != null) {
                        factionManager.addMemberToFaction(profile, faction, rank);
                        factionManager.linkProfileToFaction(profileId, faction);
                    }
                }

                // Register the faction
                factionManager.registerFaction(faction);

            } catch (Exception e) {
                System.err.println("Failed to load faction from file: " + file.getName());
                e.printStackTrace();
            }
        }
    }
}
