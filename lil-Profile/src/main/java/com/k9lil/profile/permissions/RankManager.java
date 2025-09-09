package com.k9lil.profile.permissions;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class RankManager {

    private final JavaPlugin plugin;
    private FileConfiguration config;
    private static final Map<String, Rank> ranks = new HashMap<>();

    public RankManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
        loadRanks();
    }

    public void reloadRankConfig(){
        plugin.reloadConfig();
        config = plugin.getConfig();
        loadRanks();
    }

    public void loadRanks() {
        ranks.clear();
        ConfigurationSection section = config.getConfigurationSection("ranks");
        if (section == null) return;

        for (String key : section.getKeys(false)) {

            String prefix = section.getString(key + ".prefix", "&7[" + key + "]");
            int weight = section.getInt(key + ".weight", 0);
            String color = section.getString(key + ".messageColor", "&7");

            ranks.put(key.toLowerCase(), new Rank(key, prefix, weight, color));
        }
    }

    public Rank getRank(String id) {
        return ranks.getOrDefault(id.toLowerCase(), ranks.get("PLAYER"));
    }

    public Rank getNextRankInCategory(Rank current) {
        WeightIdentifier category = current.getWeightIdentifier();

        return ranks.values().stream()
                .filter(r -> r.getWeightIdentifier() == category)
                .filter(r -> r.getWeight() > current.getWeight())
                .min(Comparator.comparingInt(Rank::getWeight))
                .orElse(null);
    }


    public Collection<Rank> getAllRanks() {
        return ranks.values();
    }
}
