package com.k9lil.factions;

import com.k9lil.core.LilCore;
import com.k9lil.factions.commands.FactionCommand;
import com.k9lil.factions.commands.FactionTabCompleter;
import com.k9lil.factions.managers.FactionManager;
import com.k9lil.factions.managers.FactionStorage;
import com.k9lil.core.region.RegionManager;
import com.k9lil.profile.player.ProfileManager;
import org.bukkit.plugin.java.JavaPlugin;

public class LilFactions extends JavaPlugin {

    private static LilFactions plugin;
    private static ProfileManager profileManager;
    private static FactionManager factionManager;
    private static FactionStorage factionStorage;
    private static FactionCommand factionCommand;
    private static RegionManager regionManager;

    private String factionPrefix;

    @Override
    public void onEnable() {
        plugin = this;

        // == CONFIG HANDLING ==
        reloadFactionsConfig();

        // == REGISTER MANAGERS ==
        profileManager = LilCore.getLilCore().getProfileManager();
        regionManager = LilCore.getLilCore().getRegionManager();
        factionManager = new FactionManager(this);
        factionStorage = new FactionStorage(this, this.getDataFolder());

        // == REGISTER COMMAND CLASSES ==
        factionCommand = new FactionCommand(this);

        // == REGISTER COMMAND EXECUTORS ==
        getCommand("faction").setExecutor(factionCommand);
        getCommand("faction").setTabCompleter(new FactionTabCompleter(this));
    }

    @Override
    public void onDisable() {
        factionStorage.saveFactions(factionManager.getAllFactions());
    }

    public void reloadFactionsConfig(){
        saveDefaultConfig();
        reloadConfig();
        this.factionPrefix = getConfig().getString("faction-prefix", "&8[&4&l⚔&8] &c&lFACTIONS &8[&4&l⚔&8] &r");
    }

    public static LilFactions getLilFactions() { return plugin; }
    public ProfileManager getProfileManager() { return profileManager; }
    public FactionManager getFactionManager() { return factionManager; }
    public RegionManager getRegionManager() { return regionManager; }
    public FactionStorage getFactionStorage() { return factionStorage; }
    public FactionCommand getFactionCommand() { return factionCommand; }

    public String getFactionPrefix() { return factionPrefix; }
}
