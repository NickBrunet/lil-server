package com.k9lil.core.region;

import com.google.gson.*;
import com.k9lil.core.utils.LocationAdapter;
import org.bukkit.Location;

import java.io.*;
import java.util.*;

public class RegionStorage {

    private final File regionFolder;
    private final Gson gson;

    public RegionStorage(File pluginFolder) {
        this.regionFolder = new File(pluginFolder, "regions");
        if (!regionFolder.exists()) regionFolder.mkdirs();

        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(Location.class, new LocationAdapter())
                .create();
    }

    public void saveRegions(Collection<Region> regions) {
        File file = new File(regionFolder, "regions.json");
        List<JsonObject> serialized = new ArrayList<>();

        for (Region region : regions) {
            if (region instanceof RegionCuboid cuboid) {
                JsonObject obj = new JsonObject();
                obj.addProperty("name", cuboid.getName());
                obj.addProperty("type", cuboid.getType());
                obj.addProperty("pvp", cuboid.isPvpEnabled());
                obj.add("corner1", gson.toJsonTree(cuboid.getCorner1()));
                obj.add("corner2", gson.toJsonTree(cuboid.getCorner2()));
                serialized.add(obj);
            }
        }

        try (Writer writer = new FileWriter(file)) {
            gson.toJson(serialized, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<Region> loadRegions() {
        File file = new File(regionFolder, "regions.json");
        if (!file.exists()) return Collections.emptyList();

        try (Reader reader = new FileReader(file)) {
            JsonArray array = JsonParser.parseReader(reader).getAsJsonArray();
            List<Region> regions = new ArrayList<>();

            for (JsonElement el : array) {
                JsonObject obj = el.getAsJsonObject();
                String name = obj.get("name").getAsString();
                String type = obj.get("type").getAsString();
                boolean pvp = obj.has("pvp") && obj.get("pvp").getAsBoolean();

                if (type.equals("cuboid")) {
                    Location c1 = gson.fromJson(obj.get("corner1"), Location.class);
                    Location c2 = gson.fromJson(obj.get("corner2"), Location.class);
                    RegionCuboid cuboid = new RegionCuboid(name, c1, c2);
                    cuboid.setPvpEnabled(pvp);
                    regions.add(cuboid);
                }
            }
            return regions;
        } catch (IOException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}
