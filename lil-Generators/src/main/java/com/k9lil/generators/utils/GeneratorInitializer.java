package com.k9lil.generators.utils;

import com.k9lil.generators.generators.GeneratorManager;
import com.k9lil.generators.generators.GeneratorTier;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GeneratorInitializer {

    private final Map<Integer, GeneratorTier> tierData = new HashMap<>();
    private GeneratorManager generatorManager;
    private static JavaPlugin plugin;

    public void initialize(JavaPlugin javaPlugin) {
        plugin = javaPlugin;

        plugin.saveDefaultConfig();
        plugin.saveConfig();

        loadTierConfig();

        plugin.getLogger().info("§aGenerator systems reinitialized.");
    }

    // == LOAD TIER CONFIG ==
    public void loadTierConfig() {
        tierData.clear();

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("generator-tiers");
        if (section == null) {
            plugin.getLogger().warning("No generator-tiers section found in config!");
            return;
        }

        for (String key : section.getKeys(false)) {
            int tier = Integer.parseInt(key);
            long interval = section.getLong(key + ".tick-interval", 200);
            int output = section.getInt(key + ".coin-output", 1);
            int upgradeCost = section.getInt(key + ".upgrade-cost", 1);

            String matName = section.getString(key + ".block-material", "BEACON");
            Material material = Material.matchMaterial(matName.toUpperCase());

            if (material == null) {
                plugin.getLogger().warning("Invalid block material for tier " + tier + ": " + matName);
                continue;
            }

            tierData.put(tier, new GeneratorTier(tier, interval, output, material, upgradeCost));
        }

        plugin.getLogger().info("Loaded " + tierData.size() + " generator tiers.");
    }

    // == START GENERATION LOOP ==
    public void startGeneratorSystem(JavaPlugin plugin, GeneratorManager manager) {
        this.generatorManager = manager;
        manager.startGeneratorLoop(plugin, tierData);
        plugin.getLogger().info("Started generator tick loop.");
    }

    // == STOP GENERATION LOOP ==
    public void stopGeneratorSystem() {
        if (generatorManager != null) {
            generatorManager.stopGeneratorLoop();
        }
    }

    // == GET TIER DATA ==
    public Map<Integer, GeneratorTier> getTierData() {
        return tierData;
    }

    // == GET WORLDS WHERE GENERATORS ARE ALLOWED ==
    public List<String> getAllowedWorlds() {
        return plugin.getConfig().getStringList("generator-worlds");
    }


}
