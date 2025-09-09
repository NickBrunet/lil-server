package com.k9lil.factions.models;

import org.bukkit.Location;

public class Defense {
    private final Location location;
    private final String customItemId;
    private int currentHealth;

    public Defense(Location location, String customItemId, int currentHealth) {
        this.location = location;
        this.customItemId = customItemId;
        this.currentHealth = currentHealth;
    }

    public Location getLocation() {
        return location;
    }

    public String getCustomItemId() {
        return customItemId;
    }

    public int getCurrentHealth() {
        return currentHealth;
    }

    public void setCurrentHealth(int newHealth) { currentHealth = newHealth; }
}
