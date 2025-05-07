package com.k9lil;

import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("✅ lil-Core has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("❌ lil-Core has been disabled!");
    }
}
