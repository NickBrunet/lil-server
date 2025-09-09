package com.k9lil.factions;

import com.k9lil.core.LilCore;
import com.k9lil.core.items.CustomItemManager;
import com.k9lil.core.utils.ColorUtil;
import com.k9lil.factions.commands.FactionCommand;
import com.k9lil.factions.commands.FactionTabCompleter;
import com.k9lil.factions.listeners.FactionListener;
import com.k9lil.factions.managers.FactionManager;
import com.k9lil.factions.storage.FactionStorage;
import com.k9lil.core.region.RegionManager;
import com.k9lil.generators.LilGenerator;
import com.k9lil.generators.managers.GeneratorManager;
import com.k9lil.generators.managers.GeneratorSessionManager;
import com.k9lil.profile.player.ProfileManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class LilFactions extends JavaPlugin {

    private static LilFactions plugin;
    private static ProfileManager profileManager;
    private static CustomItemManager customItemManager;
    private static FactionManager factionManager;
    private static FactionStorage factionStorage;
    private static FactionCommand factionCommand;
    private static RegionManager regionManager;
    private static GeneratorManager generatorManager;
    private static GeneratorSessionManager generatorSessionManager;

    private String factionPrefix;
    private Integer claimCost;

    @Override
    public void onEnable() {
        plugin = this;

        // == CONFIG HANDLING ==
        reloadFactionsConfig();

        // == REGISTER MANAGERS ==
        profileManager = LilCore.getLilCore().getProfileManager();
        regionManager = LilCore.getLilCore().getRegionManager();
        customItemManager = LilCore.getLilCore().getCustomItemManager();
        generatorManager = LilGenerator.getLilGenerator().getGeneratorManager();
        generatorSessionManager = LilGenerator.getLilGenerator().getGeneratorSessionManager();
        factionManager = new FactionManager(this);
        factionStorage = new FactionStorage(this, this.getDataFolder());

        // == REGISTER LISTENERS ==
        getServer().getPluginManager().registerEvents(
                new FactionListener(this), this);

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
        this.claimCost = getConfig().getInt("claim-cost");
    }

    public static LilFactions getLilFactions() { return plugin; }
    public ProfileManager getProfileManager() { return profileManager; }
    public FactionManager getFactionManager() { return factionManager; }
    public CustomItemManager getCustomItemManager() { return customItemManager; }
    public RegionManager getRegionManager() { return regionManager; }
    public GeneratorManager getGeneratorManager() { return generatorManager; }
    public GeneratorSessionManager getGeneratorSessionManager() { return generatorSessionManager; }
    public FactionStorage getFactionStorage() { return factionStorage; }
    public FactionCommand getFactionCommand() { return factionCommand; }

    public long getRaidDurationMillis() { return 15_000L; } // 5 minutes

    public long getRaidCooldownMillis() { return 30_000L; } // 10 minutes


    public Integer getClaimCost(){ return claimCost; }
    public String getFactionPrefix() { return factionPrefix; }

    public void sendFactionMessage(CommandSender sender, String message) {
        String formatted = ColorUtil.format(factionPrefix + message);
        sendMessage(sender, formatted);
    }

    public void sendMessage(CommandSender sender, String message){
        LilCore.getLilCore().sendMessage(sender, message);
    }

    public void sendTitle(Player player, String title, String subtitle, Integer stayTimeSeconds){
        LilCore.getLilCore().sendTitle(player, title, subtitle, stayTimeSeconds);
    }

}
