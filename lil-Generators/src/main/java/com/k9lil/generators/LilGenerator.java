package com.k9lil.generators;

import com.k9lil.core.LilCore;
import com.k9lil.core.items.CustomItemManager;
import com.k9lil.core.utils.ColorUtil;
import com.k9lil.generators.listeners.GeneratorListener;
import com.k9lil.generators.listeners.ProfileListener;
import com.k9lil.generators.managers.GeneratorManager;
import com.k9lil.generators.managers.GeneratorSessionManager;
import com.k9lil.generators.storage.GeneratorStorage;
import com.k9lil.profile.player.ProfileManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class LilGenerator extends JavaPlugin {

    private static LilCore lilCore;
    private static LilGenerator plugin;
    private static ProfileManager profileManager;
    private static CustomItemManager customItemManager;
    private static GeneratorManager generatorManager;
    private static GeneratorStorage generatorStorage;
    private static GeneratorSessionManager generatorSessionManager;

    private String generatorPrefix;
    private int productionTime;

    @Override
    public void onEnable() {
        plugin = this;
        lilCore =  LilCore.getLilCore();

        // == REGISTER MANAGERS ==
        profileManager = LilCore.getLilCore().getProfileManager();
        customItemManager = LilCore.getLilCore().getCustomItemManager();
        generatorManager = new GeneratorManager(this);
        generatorStorage = new GeneratorStorage(this, this.getDataFolder());
        generatorSessionManager = new GeneratorSessionManager(this);

        // == RELOAD CONFIG ==
        reloadGeneratorConfig();

        // == EVENT LISTENERS ==
        getServer().getPluginManager().registerEvents(new ProfileListener(this), this);
        getServer().getPluginManager().registerEvents(new GeneratorListener(this), this);

    }

    @Override
    public void onDisable() {
        generatorStorage.saveGenerators();
    }

    // == MAIN RELOAD METHOD ==
    public void reloadGeneratorConfig(){
        saveDefaultConfig();
        reloadConfig();
        generatorPrefix = getConfig().getString("generator-prefix");
        productionTime = getConfig().getInt("production-time");
    }

    // == GET MANAGERS ==
    public static LilGenerator getLilGenerator() {
        return plugin;
    }
    public GeneratorManager getGeneratorManager() { return generatorManager; }
    public ProfileManager getProfileManager() { return profileManager; }
    public CustomItemManager getCustomItemManager() { return customItemManager; }
    public GeneratorSessionManager getGeneratorSessionManager() { return generatorSessionManager; }

    public String getGeneratorPrefix() { return generatorPrefix; }
    public int getProductionTime() { return productionTime; }

    public void sendMessage(CommandSender sender, String message){
        lilCore.sendMessage(sender, message);
    }

    public void sendActionBar(CommandSender sender, String message){
        lilCore.sendActionBar(sender, message);
    }

    public void sendGeneratorMessage(CommandSender sender, String message){
        lilCore.sendMessage(sender, generatorPrefix + message);
    }
}
