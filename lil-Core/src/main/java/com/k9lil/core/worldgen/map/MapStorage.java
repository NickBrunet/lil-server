package com.k9lil.core.worldgen.map;

import com.google.gson.*;
import com.k9lil.core.LilCore;
import com.k9lil.core.worldgen.structure.StructureLayer;
import com.k9lil.core.worldgen.structure.StructureStack;
import com.k9lil.core.utils.LocationAdapter;
import org.bukkit.Location;

import java.io.*;
import java.util.*;

public class MapStorage {

    private final LilCore lilCore;
    private final File storageFile;
    private final Gson gson;

    private List<StructureStack> loadedStructures = new ArrayList<>();

    public MapStorage(LilCore lilCore) {
        this.lilCore = lilCore;
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(Location.class, new LocationAdapter())
                .create();

        File storageFolder = new File(lilCore.getDataFolder(), "map_data");
        if (!storageFolder.exists()) storageFolder.mkdirs();
        this.storageFile = new File(storageFolder, "map_data.json");

        loadStructures();
    }

    public void saveStructures(Collection<StructureStack> structures) {
        List<Map<String, Object>> data = new ArrayList<>();
        for (StructureStack stack : structures) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("baseLocation", stack.getLocation());

            List<Map<String, Object>> layers = new ArrayList<>();
            for (StructureLayer layer : stack.getLayers()) {
                Map<String, Object> layerData = new HashMap<>();
                layerData.put("id", layer.getStructureId());
                layerData.put("rotation", layer.getRotation());
                layers.add(layerData);
            }
            entry.put("layers", layers);
            data.add(entry);
        }

        try (Writer writer = new FileWriter(storageFile)) {
            gson.toJson(data, writer);
            lilCore.getLogger().info("✅ Saved " + structures.size() + " map structures to storage.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadStructures() {
        if (!storageFile.exists()) return;

        try (Reader reader = new FileReader(storageFile)) {
            JsonArray array = JsonParser.parseReader(reader).getAsJsonArray();

            for (JsonElement el : array) {
                JsonObject obj = el.getAsJsonObject();
                Location baseLocation = gson.fromJson(obj.get("baseLocation"), Location.class);

                List<StructureLayer> layers = new ArrayList<>();
                for (JsonElement layerEl : obj.getAsJsonArray("layers")) {
                    JsonObject layerObj = layerEl.getAsJsonObject();
                    String id = layerObj.get("id").getAsString();
                    int rotation = layerObj.get("rotation").getAsInt();
                    layers.add(new StructureLayer(id, rotation));
                }

                loadedStructures.add(new StructureStack(baseLocation, layers));
            }

            lilCore.getLogger().info("✅ Loaded " + loadedStructures.size() + " map structures from storage.");
        } catch (IOException | IllegalStateException e) {
            lilCore.getLogger().severe("❌ Failed to load map structures.");
            e.printStackTrace();
        }
    }

    public void deleteMap() {
        if (storageFile.exists() && storageFile.delete()) {
            lilCore.getLogger().info("🗑️ Deleted saved map data.");
            loadedStructures.clear();
        } else {
            lilCore.getLogger().warning("⚠️ Failed to delete saved map data or file did not exist.");
        }
    }

    public List<StructureStack> getLoadedStructures() {
        return loadedStructures;
    }
}
