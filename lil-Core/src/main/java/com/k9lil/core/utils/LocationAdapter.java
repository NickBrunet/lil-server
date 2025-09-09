package com.k9lil.core.utils;

import com.google.gson.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class LocationAdapter implements JsonSerializer<Location>, JsonDeserializer<Location> {

    private static final List<UnresolvedLocation> pendingLocations = new ArrayList<>();

    private static class UnresolvedLocation {
        public final JsonObject json;
        public final Location location;

        public UnresolvedLocation(JsonObject json, Location location) {
            this.json = json;
            this.location = location;
        }
    }

    @Override
    public JsonElement serialize(Location loc, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject obj = new JsonObject();
        obj.addProperty("world", loc.getWorld().getName());
        obj.addProperty("x", loc.getX());
        obj.addProperty("y", loc.getY());
        obj.addProperty("z", loc.getZ());
        obj.addProperty("yaw", loc.getYaw());
        obj.addProperty("pitch", loc.getPitch());
        return obj;
    }

    @Override
    public Location deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        JsonObject obj = json.getAsJsonObject();

        String worldName = obj.get("world").getAsString();
        World world = Bukkit.getWorld(worldName); // May still be null at plugin load time

        double x = obj.get("x").getAsDouble();
        double y = obj.get("y").getAsDouble();
        double z = obj.get("z").getAsDouble();

        float yaw = obj.has("yaw") ? obj.get("yaw").getAsFloat() : 0f;
        float pitch = obj.has("pitch") ? obj.get("pitch").getAsFloat() : 0f;

        Location loc = new Location(world, x, y, z, yaw, pitch);

        if (world == null) {
            pendingLocations.add(new UnresolvedLocation(obj, loc));
        }

        return loc;
    }

    /**
     * Resolves all Locations with null world after all worlds are loaded.
     */
    public static void resolvePendingLocations() {
        for (UnresolvedLocation pending : pendingLocations) {
            String worldName = pending.json.get("world").getAsString();
            World world = Bukkit.getWorld(worldName);

            if (world != null) {
                pending.location.setWorld(world);
            } else {
                Bukkit.getLogger().warning("⚠ Could not resolve world: " + worldName);
            }
        }
        pendingLocations.clear();
    }
}
