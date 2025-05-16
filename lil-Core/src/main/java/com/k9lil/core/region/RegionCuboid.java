package com.k9lil.core.region;

import org.bukkit.Location;

public class RegionCuboid extends Region {
    private final Location corner1;
    private final Location corner2;

    public RegionCuboid(String name, Location corner1, Location corner2) {
        super(name);
        this.corner1 = corner1;
        this.corner2 = corner2;
    }

    public String getType() {
        return "cuboid";
    }

    public Location getCorner1() { return corner1; }
    public Location getCorner2() { return corner2; }

    @Override
    public boolean isIn(Location loc) {
        if (!loc.getWorld().equals(corner1.getWorld())) return false;
        double x1 = Math.min(corner1.getX(), corner2.getX());
        double x2 = Math.max(corner1.getX(), corner2.getX());
        double y1 = Math.min(corner1.getY(), corner2.getY());
        double y2 = Math.max(corner1.getY(), corner2.getY());
        double z1 = Math.min(corner1.getZ(), corner2.getZ());
        double z2 = Math.max(corner1.getZ(), corner2.getZ());

        return loc.getX() >= x1 && loc.getX() <= x2
                && loc.getY() >= y1 && loc.getY() <= y2
                && loc.getZ() >= z1 && loc.getZ() <= z2;
    }
}

