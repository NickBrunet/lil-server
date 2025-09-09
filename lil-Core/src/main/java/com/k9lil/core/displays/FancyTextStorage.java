package com.k9lil.core.displays;

import com.google.gson.*;
import com.k9lil.core.LilCore;
import com.k9lil.core.utils.LocationAdapter;
import org.bukkit.Location;

import java.io.*;
import java.util.*;

public class FancyTextStorage {

    private final LilCore lilCore;
    private final File storageFolder;
    private final Gson gson;

    public FancyTextStorage(LilCore lilCore) {
        this.lilCore = lilCore;
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(Location.class, new LocationAdapter())
                .create();

        File displaysRoot = new File(lilCore.getDataFolder(), "displays");
        this.storageFolder = new File(displaysRoot, "fancy-text");
        if (!storageFolder.exists()) storageFolder.mkdirs();
    }

    public void save(FancyTextDisplay display) {
        File file = new File(storageFolder, display.getId().toString() + ".json");

        JsonObject obj = new JsonObject();
        obj.addProperty("id", display.getId().toString());
        obj.addProperty("name", display.getName()); // ✅ NEW
        obj.add("location", gson.toJsonTree(display.getLocation()));
        obj.addProperty("titleScale", display.getTitleScale());
        obj.addProperty("bodyScale", display.getBodyScale());
        obj.addProperty("opacity", display.getBackgroundOpacity());

        if (display.getClickCommand().isPresent())
            obj.addProperty("clickCommand", display.getClickCommand().get());

        JsonArray title = new JsonArray();
        display.getTitleLines().forEach(title::add);
        obj.add("titleLines", title);

        JsonArray body = new JsonArray();
        display.getBodyLines().forEach(body::add);
        obj.add("bodyLines", body);

        try (Writer writer = new FileWriter(file)) {
            gson.toJson(obj, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<FancyTextDisplay> loadAll() {
        List<FancyTextDisplay> loaded = new ArrayList<>();
        File[] files = storageFolder.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null) return loaded;

        for (File file : files) {
            try (Reader reader = new FileReader(file)) {
                JsonObject obj = JsonParser.parseReader(reader).getAsJsonObject();

                UUID id = UUID.fromString(obj.get("id").getAsString());
                String name = obj.has("name") ? obj.get("name").getAsString() : "unnamed-" + id; // ✅ NEW
                Location loc = gson.fromJson(obj.get("location"), Location.class);
                FancyTextDisplay display = new FancyTextDisplay(id, name, loc); // ✅ name injected

                if (obj.has("titleScale")) display.setTitleScale(obj.get("titleScale").getAsFloat());
                if (obj.has("bodyScale")) display.setBodyScale(obj.get("bodyScale").getAsFloat());
                if (obj.has("opacity")) display.setBackgroundOpacity(obj.get("opacity").getAsFloat());
                if (obj.has("clickCommand")) display.setClickCommand(obj.get("clickCommand").getAsString());


                if (obj.has("titleLines")) {
                    for (JsonElement line : obj.getAsJsonArray("titleLines")) {
                        display.addTitleLine(line.getAsString());
                    }
                }
                if (obj.has("bodyLines")) {
                    for (JsonElement line : obj.getAsJsonArray("bodyLines")) {
                        display.addBodyLine(line.getAsString());
                    }
                }

                loaded.add(display);
            } catch (Exception e) {
                lilCore.getLogger().warning("[Displays] Failed to load fancy text display: " + file.getName());
                e.printStackTrace();
            }
        }

        int failed = (files != null ? files.length : 0) - loaded.size();
        lilCore.getLogger().info("[Displays] ✅ Loaded " + loaded.size() + " fancy text displays. ❌ Failed: " + failed);
        return loaded;
    }


    public void delete(UUID id) {
        File file = new File(storageFolder, id.toString() + ".json");
        if (file.exists()) file.delete();
    }
}
