package com.k9lil.profile.utils;

import org.bukkit.plugin.java.JavaPlugin;

public class LevelingFormula {

    private static int x;
    private static int maxLevel;

    public static void reloadConfig(JavaPlugin plugin) {
        x = plugin.getConfig().getInt("xp-increase", 20);
        maxLevel = plugin.getConfig().getInt("max-level", 100);
    }

    // == XP required to go from (level) → (level + 1) ==
    public static int getXPForLevel(int level) {
        if (level >= maxLevel) return 0;

        int bonus5 = (level % 5 == 0) ? 1 : 0;
        int bonus10 = (level % 10 == 0) ? 1 : 0;

        return x * (1 + level + bonus5 + bonus10);
    }

    // == Total XP to reach a given level ==
    public static int getTotalXPForLevel(int level) {
        int total = 0;
        for (int i = 1; i <= level; i++) {
            total += getXPForLevel(i);
        }
        return total;
    }

    public static int getMaxLevel() {
        return maxLevel;
    }
}
