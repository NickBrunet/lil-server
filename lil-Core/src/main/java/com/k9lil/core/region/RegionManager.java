package com.k9lil.core.region;

import org.bukkit.Location;

import java.io.File;
import java.util.*;

public class RegionManager {
    private final Map<String, Region> regions = new HashMap<>();
    private final RegionStorage storage;

    public RegionManager(File pluginFolder) {
        this.storage = new RegionStorage(pluginFolder);
        for (Region r : storage.loadRegions()) {
            addRegion(r);
        }
    }

    public boolean isPvpAllowedAt(Location loc) {
        for (Region region : getRegionsAt(loc)) {
            if (!region.isPvpEnabled()) {
                return false;
            }
        }
        return true;
    }

    public void saveAll() {
        storage.saveRegions(regions.values());
    }

    public void addRegion(Region region) {
        regions.put(region.getName(), region);
    }

    public void removeRegion(String name) {
        regions.remove(name);
    }

    public Region getRegion(String name) {
        return regions.get(name);
    }

    public List<Region> getRegionsAt(Location location) {
        List<Region> found = new ArrayList<>();
        for (Region region : regions.values()) {
            if (region.isIn(location)) {
                found.add(region);
            }
        }
        return found;
    }

    public boolean isInRegion(Location location, String regionName) {
        Region region = regions.get(regionName);
        return region != null && region.isIn(location);
    }

    public Collection<Region> getAllRegions() {
        return regions.values();
    }
}
