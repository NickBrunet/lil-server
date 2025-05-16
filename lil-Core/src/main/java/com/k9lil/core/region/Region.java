package com.k9lil.core.region;

import org.bukkit.Location;

public abstract class Region {
    protected final String name;
    protected boolean pvpEnabled = true; // default: allow PvP

    public Region(String name) {
        this.name = name;
    }

    public boolean isPvpEnabled() {
        return pvpEnabled;
    }

    public void setPvpEnabled(boolean enabled) {
        this.pvpEnabled = enabled;
    }

    public String getName() {
        return name;
    }

    public abstract boolean isIn(Location location);
}
