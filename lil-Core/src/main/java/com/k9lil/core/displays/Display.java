package com.k9lil.core.displays;

import org.bukkit.Location;

import java.util.UUID;

public abstract class Display {

    protected final UUID id;
    protected final String name;
    protected Location location;

    public Display(UUID id, String name, Location location) {
        this.id = id;
        this.name = name;
        this.location = location;
    }

    public UUID getId() { return id; }

    public String getName() { return name; }

    public Location getLocation() { return location; }

    public void setLocation(Location location) { this.location = location; }

    public abstract String getType();
}


