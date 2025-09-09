package com.k9lil.generators.models;

import org.bukkit.Location;
import org.bukkit.Material;

import java.util.UUID;

public class Generator {
    private final Location location;
    private final String itemId;
    private final UUID playerUUID;
    private final String profileId;
    private final Material material;

    public Generator(Location location, String itemId, UUID playerUUID, String profileId, Material material) {
        this.location = location;
        this.itemId = itemId;
        this.playerUUID = playerUUID;
        this.profileId = profileId;
        this.material = material;
    }

    public Location getLocation() {
        return location;
    }

    public String getCustomItemId() {
        return itemId;
    }

    public UUID getPlayerUUID() {
        return playerUUID;
    }

    public String getProfileId() {
        return profileId;
    }

    public String getMaterialName() {
        return material.name();
    }
    public Material getMaterial() { return material; }
}
