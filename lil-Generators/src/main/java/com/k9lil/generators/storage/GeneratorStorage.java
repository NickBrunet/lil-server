package com.k9lil.generators.storage;

import com.google.gson.*;
import com.k9lil.core.items.CustomItemManager;
import com.k9lil.core.items.models.GeneratorItem;
import com.k9lil.core.items.template.CustomItem;
import com.k9lil.generators.LilGenerator;
import com.k9lil.generators.models.Generator;
import com.k9lil.generators.managers.GeneratorManager;
import com.k9lil.core.utils.LocationAdapter;

import java.io.*;
import java.util.*;

import org.bukkit.Location;
import org.bukkit.Material;

public class GeneratorStorage {

    private final LilGenerator plugin;
    private final GeneratorManager generatorManager;
    private final CustomItemManager customItemManager;
    private final File file;
    private final Gson gson;

    public GeneratorStorage(LilGenerator plugin, File pluginFolder) {
        this.plugin = plugin;
        this.generatorManager = plugin.getGeneratorManager();
        this.customItemManager = plugin.getCustomItemManager();
        this.file = new File(pluginFolder, "generators.json");
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(Location.class, new LocationAdapter())
                .create();
        loadGenerators();
    }

    public void saveGenerators() {
        plugin.getLogger().info("Reading Generator data from memory...");

        Collection<Generator> generators = generatorManager.getAllGenerators();
        List<Map<String, Object>> data = new ArrayList<>();

        for (Generator gen : generators) {
            GeneratorItem generatorItem = (GeneratorItem) customItemManager.getItem(gen.getCustomItemId());
            if (generatorItem == null) continue;

            Material expected = generatorItem.getMaterial();
            Material actual = gen.getMaterial();

            if (actual != expected) continue; // skip mismatches

            Map<String, Object> entry = new HashMap<>();
            entry.put("location", gen.getLocation());
            entry.put("id", gen.getCustomItemId());
            entry.put("uuid", gen.getPlayerUUID().toString());
            entry.put("profileId", gen.getProfileId());
            entry.put("material", gen.getMaterialName());
            data.add(entry);
        }

        try (Writer writer = new FileWriter(file)) {
            gson.toJson(data, writer);

            plugin.getLogger().info("Successfully saved " + generators.size() + " generator's data to storage.");
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save generators.");
            e.printStackTrace();
        }
    }


    public void loadGenerators() {
        if (!file.exists()) return;

        plugin.getLogger().info("Reading generator data from files...");

        try (Reader reader = new FileReader(file)) {
            JsonArray array = JsonParser.parseReader(reader).getAsJsonArray();
            for (JsonElement el : array) {
                JsonObject obj = el.getAsJsonObject();

                Location loc = gson.fromJson(obj.get("location"), Location.class);
                String itemId = obj.get("id").getAsString();
                UUID uuid = UUID.fromString(obj.get("uuid").getAsString());
                String profileId = obj.get("profileId").getAsString();
                Material material = Material.valueOf(obj.get("material").getAsString());

                CustomItem item = customItemManager.getItem(itemId);
                if (!(item instanceof GeneratorItem generatorItem)) continue;
                if (material != generatorItem.getMaterial()) continue;

                Generator gen = new Generator(loc, itemId, uuid, profileId, material);
                generatorManager.addGenerator(gen);
            }

            plugin.getLogger().info("Successfully loaded " + array.size() + " generator's data to memory.");

        } catch (Exception e) {
            plugin.getLogger().severe("Failed to load generators.");
            e.printStackTrace();
        }
    }

}
