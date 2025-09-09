package com.k9lil.core;

import com.k9lil.core.combat.CombatListener;
import com.k9lil.core.combat.CombatManager;
import com.k9lil.core.commands.*;
import com.k9lil.core.commands.admin.*;
import com.k9lil.core.commands.info.*;
import com.k9lil.core.commands.profile.*;
import com.k9lil.core.displays.FancyTextDisplay;
import com.k9lil.core.displays.FancyTextListener;
import com.k9lil.core.displays.FancyTextManager;
import com.k9lil.core.scoreboard.ScoreboardManager;
import com.k9lil.core.gui.GuiListener;
import com.k9lil.core.gui.GuiManager;
import com.k9lil.core.items.CustomItemManager;
import com.k9lil.core.listeners.*;
import com.k9lil.core.region.RegionManager;
import com.k9lil.core.utils.*;
import com.k9lil.core.worldgen.map.MapManager;
import com.k9lil.profile.utils.LevelingFormula;
import com.k9lil.profile.permissions.RankManager;
import com.k9lil.profile.LilProfile;
import com.k9lil.profile.player.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public final class LilCore extends JavaPlugin {

    public static RankManager rankManager;
    public static ProfileManager profileManager;
    public static RegionManager regionManager;
    public static ChatUtil chatUtil;
    public static ScoreboardManager scoreboardManager;
    public static CustomItemManager customItemManager;
    public static CombatManager combatManager;
    public static MapManager mapManager;
    public static FancyTextManager fancyTextManager;

    private static CoreTabCompleter tabCompleter;

    private static LilCore lilCore;
    private static LilProfile lilProfile;

    private FileConfiguration guisConfig;
    private File guisFile;

    private int combatTimer = 15;
    private double combatXpReward = 100;
    private int combatSoulsReward = 1;

    private String corePrefix;

    private String mapWorldName;
    private String mainWorldName;

    private SpawnCommand spawnCommand;

    @Override
    public void onEnable() {

        // == DECLARE CURRENT INSTANCE ==
        lilCore = this;
        lilProfile = LilProfile.getInstance();

        // == NEEDS TO BE CALLED BEFORE MANAGERS ==
        reloadGuisConfig();

        // == COMMANDS NEEDING REGISTRATION BEFORE MANAGERS ==
        spawnCommand = new SpawnCommand(this);

        // == REGISTER LIL-PROFILE MANAGERS ==
        rankManager = lilProfile.getRankManager();
        profileManager = lilProfile.getProfileManager();

        // == REGISTER LIL-CORE MANAGERS ==
        regionManager = new RegionManager(this.getDataFolder());
        chatUtil = new ChatUtil(this);
        scoreboardManager = new ScoreboardManager(this);
        customItemManager = new CustomItemManager(this);
        combatManager = new CombatManager(this);
        mapManager = new MapManager(this);
        fancyTextManager = new FancyTextManager(this);

        // RELOAD CORE CONFIG DEPENDENCIES
        reloadCoreConfig();

        // == EVENT LISTENERS ==
        getServer().getPluginManager().registerEvents(new ProfileListener(this), this);
        getServer().getPluginManager().registerEvents(new CombatListener(this), this);
        getServer().getPluginManager().registerEvents(new ChatListener(chatUtil), this);
        getServer().getPluginManager().registerEvents(new GuiListener(), this);
        getServer().getPluginManager().registerEvents(new FancyTextListener(this), this);;
        getServer().getPluginManager().registerEvents(new InteractionListener(this), this);

        // == COMMANDS ==
        tabCompleter = new CoreTabCompleter(this);
        // console only
        getCommand("createstaffprofile").setExecutor(new CreateStaffProfileCommand(profileManager));
        // admin only
        registerCommand("corereload", new CoreReloadCommand());
        // admin modifiers
        registerCommand("display-admin", new DisplayAdminCommand(this, "ADMIN"));
        registerCommand("map-admin", new MapAdminCommand(this, "ADMIN"));
        registerCommand("item-admin", new ItemAdminCommand(this, "ADMIN"));
        registerCommand("xp-admin", new XPAdminCommand(this, "ADMIN"));
        registerCommand("level-admin", new LevelAdminCommand(this, "ADMIN"));
        registerCommand("souls-admin", new SoulsAdminCommand(this, "ADMIN"));
        registerCommand("region-cuboid", new RegionCuboidCommand(this, "ADMIN"));
        registerCommand("rank-admin", new RankAdminCommand(this, "ADMIN"));
        // info
        getCommand("level").setExecutor(new LevelCommand(profileManager));
        getCommand("souls").setExecutor(new SoulsCommand(profileManager));
        getCommand("coins").setExecutor(new CoinsCommand(profileManager));
        getCommand("stats").setExecutor(new StatsCommand(profileManager));
        getCommand("profiles").setExecutor(new ProfilesCommand(profileManager));
        // other
        registerCommand("spawn", spawnCommand);
        registerCommand("map", new MapCommand(this, "NOT SETUP"));
        getCommand("switchprofile").setExecutor(new SwitchProfileCommand(profileManager));
        getCommand("opengui").setExecutor(new OpenGuiCommand());



        // FIX PERSISTED LOCATION'S WORLDS
        Bukkit.getScheduler().runTask(this, LocationAdapter::resolvePendingLocations);
    }

    @Override
    public void onDisable() {
        if (regionManager != null) {
            regionManager.saveAll();
            getLogger().info("[Regions] Saved all regions.");
        }

        for (Player online : Bukkit.getOnlinePlayers()) {
            profileManager.unload(online.getUniqueId());
            getLogger().info("Saved all active player profiles");
        }

        for (FancyTextDisplay display : fancyTextManager.getAll()){
            fancyTextManager.despawnEntities(display.getId());
            getLogger().info("[Displays] Saved and Despawned all active fancy text displays");
        }

        // Clean up no collisions team.
        CollisionUtil.cleanupNoCollisionTeam();
    }

    // Returns the current instance being used
    public static LilCore getLilCore() {
        return lilCore;
    }

    public void reloadGuisConfig() {
        if (guisFile == null) {
            guisFile = new File(getDataFolder(), "guis.yml");
        }
        if (!guisFile.exists()) {
            saveResource("guis.yml", false); // Copies from JAR
        }

        guisConfig = YamlConfiguration.loadConfiguration(guisFile);
        GuiManager.reloadConfig(this);
    }

    public void reloadCustomItemsConfig() {
        getLogger().info("[ItemLoader] Starting custom item config reload...");

        File itemFolder = new File(getDataFolder(), "items");
        if (!itemFolder.exists()) {
            getLogger().info("[ItemLoader] /items folder doesn't exist. Creating...");
            itemFolder.mkdirs();
        }

        // Extract missing default files from inside the JAR
        try (JarFile jar = new JarFile(getFile())) {
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();

                if (name.startsWith("items/") && name.endsWith(".yml")) {
                    File outFile = new File(getDataFolder(), name);
                    if (!outFile.exists()) {
                        getLogger().info("[ItemLoader] Extracting missing default file: " + name);
                        saveResource(name, false);
                    }
                }
            }
        } catch (IOException e) {
            getLogger().severe("[ItemLoader] Failed to extract item config files: " + e.getMessage());
        }

        // Reload manager
        getLogger().info("[ItemLoader] Calling manager reload method.");
        customItemManager.reloadCustomItems();
    }



    public void reloadCoreConfig() {
        // RELOAD ALL CONFIG VALUES
        reloadConfig();
        reloadGuisConfig();
        reloadCustomItemsConfig();
        // RELOAD LEVELING FORMULA BASED ON CONFIG VALUES
        LevelingFormula.reloadConfig(this);
        // RELOAD RANK MANAGER CONFIG VALUES
        rankManager.reloadRankConfig();
        // RELOAD CHAT FORMAT CONFIG VALUES
        chatUtil.reloadChatFormatConfig();
        // RELOAD SCOREBOARD CONFIG VALUES
        scoreboardManager.reloadScoreboardConfig();
        // RELOAD CONFIG VALUES
        this.corePrefix = getConfig().getString("core-prefix");
        this.mapWorldName = getConfig().getString("world-map.world-name");
        this.mainWorldName = getConfig().getString("world-main.world-name");
    }

    public FileConfiguration getGuisConfig() { return guisConfig; }
    public RankManager getRankManager() { return rankManager; }
    public CustomItemManager getCustomItemManager() { return customItemManager; }
    public ProfileManager getProfileManager() { return profileManager;  }
    public RegionManager getRegionManager() { return regionManager; }
    public ScoreboardManager getScoreboardManager() { return scoreboardManager; }
    public CombatManager getCombatManager() { return combatManager; }
    public MapManager getMapManager() { return mapManager; }
    public FancyTextManager getFancyTextManager() { return fancyTextManager; }
    public int getCombatTimer() { return combatTimer; }
    public double getCombatXpReward() { return combatXpReward; }
    public int getCombatSoulsReward() { return combatSoulsReward; }
    public String getCorePrefix() { return corePrefix; }
    public String getMapWorldName() { return mapWorldName; }
    public String getMainWorldName() { return mainWorldName; }
    public SpawnCommand getSpawnCommand() { return spawnCommand; }

    public Location getMainWorldSpawn(){
        List<Integer> rawLocation = getConfig().getIntegerList("world-main.spawn-location");
        int pitch = getConfig().getInt("world-main.spawn-pitch");
        int yaw = getConfig().getInt("world-main.spawn-yaw");

        return new Location(Bukkit.getWorld(getMainWorldName()), rawLocation.get(0), rawLocation.get(1), rawLocation.get(2), yaw, pitch);
    }

    public void registerCommand(String commandName, CommandExecutor handler){
        getCommand(commandName).setExecutor(handler);
        getCommand(commandName).setTabCompleter(tabCompleter);
    }

    public void sendMessage(CommandSender sender, String message){
        sender.sendMessage(ColorUtil.format(message));
    }

    public void sendCoreMessage(CommandSender sender, String message){
        sendMessage(sender, corePrefix + message);
    }

    public void sendActionBar(CommandSender sender, String message){
        Player player = (Player) sender;
        player.sendActionBar(ColorUtil.format(message));
    }

    public void sendTitle(Player player, String title, String subtitle, Integer stayTimeSeconds){
        title = ColorUtil.format(title);
        subtitle = ColorUtil.format(subtitle);
        player.sendTitle(title, subtitle, 10, stayTimeSeconds * 20, 10);
    }

}