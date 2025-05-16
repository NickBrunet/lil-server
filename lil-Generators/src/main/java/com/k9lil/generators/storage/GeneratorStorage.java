package com.k9lil.generators.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.k9lil.generators.generators.*;
import com.k9lil.profile.player.*;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.*;

public class GeneratorStorage {

    private final JavaPlugin plugin;
    private final File file;
    private final Gson gson;

    public GeneratorStorage(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "generators.json");
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(org.bukkit.Location.class, new LocationAdapter())
                .create();
    }

    // == SAVE ==
    public void saveAll(GeneratorManager manager) {
        List<GeneratorProfile> list = new ArrayList<>(manager.getAllGenerators());

        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(list, writer);
            plugin.getLogger().info("Saved " + list.size() + " generators to JSON.");
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to save generators: " + e.getMessage());
        }
    }

    // == LOAD ==
    public List<GeneratorProfile> loadAllRaw() {
        if (!file.exists()) return new ArrayList<>();
        try (FileReader reader = new FileReader(file)) {
            GeneratorProfile[] data = gson.fromJson(reader, GeneratorProfile[].class);
            return data != null ? Arrays.asList(data) : new ArrayList<>();
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to load generators: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void loadAll(GeneratorManager manager, ProfileManager profileManager) {
        List<GeneratorProfile> raw = loadAllRaw();
        int loaded = 0;

        // Cache to prevent redundant loads
        Map<String, PlayerProfile> profileCache = new HashMap<>();

        for (GeneratorProfile gen : raw) {
            UUID uuid = gen.getOwnerUUID();
            String profileId = gen.getProfileId();
            String key = uuid + "|" + profileId;

            PlayerProfile profile = profileCache.get(key);

            if (profile == null) {
                profile = profileManager.getProfileFromFile(uuid, profileId);
                if (profile != null) {
                    profileCache.put(key, profile);
                }
            }

            if (profile == null) {
                plugin.getLogger().warning("Skipping generator " + gen.getGeneratorId()
                        + " — could not find profile for UUID: " + uuid
                        + " / ID: " + profileId);
                continue;
            }

            gen.linkOwnerProfile(profile);
            manager.registerGenerator(gen);
            loaded++;
        }

        plugin.getLogger().info("Loaded " + loaded + " generators from storage.");
    }

}
