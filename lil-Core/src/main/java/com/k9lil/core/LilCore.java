package com.k9lil.core;

import com.k9lil.core.commands.*;
import com.k9lil.core.commands.admin.*;
import com.k9lil.core.commands.info.*;
import com.k9lil.core.commands.profile.*;
import com.k9lil.core.essentials.ScoreboardManager;
import com.k9lil.core.gui.GuiListener;
import com.k9lil.core.gui.GuiManager;
import com.k9lil.core.listeners.*;
import com.k9lil.core.region.RegionManager;
import com.k9lil.core.utils.*;
import com.k9lil.profile.utils.LevelingFormula;
import com.k9lil.profile.permissions.RankManager;
import com.k9lil.profile.LilProfile;
import com.k9lil.profile.player.*;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class LilCore extends JavaPlugin {

    public static RankManager rankManager;
    public static ProfileManager profileManager;
    public static RegionManager regionManager;
    public static ChatFormat chatFormat;
    public static ScoreboardManager scoreboardManager;

    private static LilCore lilCore;
    private static LilProfile lilProfile;

    public FileConfiguration guisConfig;
    private File guisFile;

    @Override
    public void onEnable() {

        // == DECLARE CURRENT INSTANCE ==
        lilCore = this;
        lilProfile = LilProfile.getInstance();

        // == NEEDS TO BE CALLED BEFORE MANAGERS ==
        loadGuisConfig();

        // == REGISTER LIL-PROFILE MANAGERS ==
        rankManager = lilProfile.getRankManager();
        profileManager = lilProfile.getProfileManager();

        // == REGISTER LIL-CORE MANAGERS ==
        regionManager = new RegionManager(this.getDataFolder());
        chatFormat = new ChatFormat(this);
        scoreboardManager = new ScoreboardManager(this);

        // RELOAD CORE CONFIG DEPENDENCIES
        reloadCoreConfig();

        // == EVENT LISTENERS ==
        getServer().getPluginManager().registerEvents(new PlayerJoinQuitListener(this), this);
        getServer().getPluginManager().registerEvents(new ChatListener(chatFormat), this);
        getServer().getPluginManager().registerEvents(new GuiListener(), this);

        // == COMMANDS ==
        // console only
        getCommand("createstaffprofile").setExecutor(new CreateStaffProfileCommand(profileManager));
        // admin only
        getCommand("corereload").setExecutor(new CoreReloadCommand());
        // admin modifiers
        getCommand("xp-admin").setExecutor(new XPAdminCommand(profileManager, "ADMIN"));
        getCommand("level-admin").setExecutor(new LevelAdminCommand(profileManager, "ADMIN"));
        getCommand("souls-admin").setExecutor(new SoulsAdminCommand(profileManager, "ADMIN"));
        getCommand("region-cuboid").setExecutor(new RegionCuboidCommand(profileManager, regionManager, "ADMIN"));
        getCommand("rank-admin").setExecutor(new RankAdminCommand(profileManager, rankManager, "ADMIN"));
        // info
        getCommand("level").setExecutor(new LevelCommand(profileManager));
        getCommand("souls").setExecutor(new SoulsCommand(profileManager));
        getCommand("coins").setExecutor(new CoinsCommand(profileManager));
        getCommand("stats").setExecutor(new StatsCommand(profileManager));
        getCommand("profiles").setExecutor(new ProfilesCommand(profileManager));
        // other
        getCommand("switchprofile").setExecutor(new SwitchProfileCommand(profileManager));
        getCommand("opengui").setExecutor(new OpenGuiCommand());
    }

    @Override
    public void onDisable() {
        if (regionManager != null) {
            regionManager.saveAll();
            getLogger().info("Saved all regions.");
        }

        for (Player online : Bukkit.getOnlinePlayers()) {
            profileManager.unload(online.getUniqueId());
            getLogger().info("Saved all active player profiles");
        }
    }

    // Returns the current instance being used
    public static LilCore getLilCore() {
        return lilCore;
    }

    public void loadGuisConfig() {
        if (guisFile == null) {
            guisFile = new File(getDataFolder(), "guis.yml");
        }
        if (!guisFile.exists()) {
            saveResource("guis.yml", false); // Copies from JAR
        }

        guisConfig = YamlConfiguration.loadConfiguration(guisFile);
        GuiManager.reloadConfig(this);
    }

    public void reloadCoreConfig() {
        // RELOAD ALL CONFIG VALUES
        reloadConfig();
        loadGuisConfig();
        // RELOAD LEVELING FORMULA BASED ON CONFIG VALUES
        LevelingFormula.reloadConfig(this);
        // RELOAD RANK MANAGER CONFIG VALUES
        rankManager.reloadRankConfig();
        // RELOAD CHAT FORMAT CONFIG VALUES
        chatFormat.reloadChatFormatConfig();
        // RELOAD SCOREBOARD CONFIG VALUES
        scoreboardManager.reloadScoreboardConfig();
    }

    public FileConfiguration getGuisConfig() { return guisConfig; }
    public RankManager getRankManager() { return rankManager; }

    public ProfileManager getProfileManager() { return profileManager;  }

    public RegionManager getRegionManager() { return regionManager; }
    public ScoreboardManager getScoreboardManager() { return scoreboardManager; }
}