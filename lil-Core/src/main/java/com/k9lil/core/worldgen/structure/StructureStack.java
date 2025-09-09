package com.k9lil.core.worldgen.structure;

import org.bukkit.Location;
import java.util.List;
import java.util.UUID;

public class StructureStack {
    private final UUID id;
    private Location location;
    private final List<StructureLayer> layers;

    public StructureStack(Location location, List<StructureLayer> layers) {
        this(UUID.randomUUID(), location, layers);
    }

    public StructureStack(UUID id, Location location, List<StructureLayer> layers) {
        this.id = id;
        this.location = location;
        this.layers = layers;
    }

    public UUID getId() {
        return id;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public List<StructureLayer> getLayers() {
        return layers;
    }
}
