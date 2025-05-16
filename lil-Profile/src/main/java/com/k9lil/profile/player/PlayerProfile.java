package com.k9lil.profile.player;

import com.k9lil.profile.utils.LevelingFormula;
import com.k9lil.profile.permissions.*;
import com.k9lil.profile.events.ProfileLevelUpEvent;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.UUID;

public class PlayerProfile {

    // == CORE IDENTITY ==
    private final UUID uuid;
    private String profileId; // Optional: if supporting multiple profiles per player

    // == LEVELING ==
    private int level;
    private int currentXP;
    private int totalXP;

    // == ECONOMY ==
    private int coins;
    private int souls;

    // == STATS ==
    private int kills;
    private int deaths;

    // == STATUS FLAGS ==
    private boolean banned;

    // == GENERATOR VALUES ==
    private int placedGenerators;
    private final int baseMaxGenerators = 5;
    private final int levelsPerBonusGenerator = 5;

    // == PERMISSION VALUES ==
    private Rank rank;

    private static LevelingFormula xpCurve;

    // == CONSTRUCTOR ==
    public PlayerProfile(UUID uuid) {
        this.uuid = uuid;
        this.profileId = UUID.randomUUID().toString().substring(0, 8); // You can expand this later
        this.level = 1;
        this.currentXP = 0;
        this.totalXP = 0;
        this.coins = 0;
        this.souls = 0;
        this.kills = 0;
        this.deaths = 0;
        this.placedGenerators = 0;
        this.banned = false;
    }

    // == ALTERNATE CONSTRUCTOR USING DEFAULT VALUES ==
    public PlayerProfile(UUID uuid, int defaultLevel, int defaultXP) {
        this(uuid);
        this.level = defaultLevel;
        this.currentXP = defaultXP;
    }


    // == GETTERS ==
    public UUID getUuid() { return uuid; }
    public Player getPlayer() { return Bukkit.getPlayer(uuid); }
    public OfflinePlayer getOfflinePlayer() { return Bukkit.getOfflinePlayer(uuid); }
    public String getProfileId() { return profileId; }
    public int getLevel() { return level; }
    public int getCurrentXP() { return currentXP; }
    public int getTotalXP() { return totalXP; }
    public int getCoins() { return coins; }
    public int getSouls() { return souls; }
    public int getKills() { return kills; }
    public int getDeaths() { return deaths; }
    public int getPlacedGenerators() { return placedGenerators; }
    public int getMaxGenerators() { return baseMaxGenerators + (int) Math.floor((double) level / levelsPerBonusGenerator); }
    public boolean isBanned() { return banned; }
    public Rank getRank() { return rank; }

    // == SETTERS ==
    public void setProfileId(String profileId) { this.profileId = profileId; }
    public void setLevel(int level) { this.level = level; }
    public void setCurrentXP(int currentXP) { this.currentXP = currentXP; }
    public void setTotalXP(int totalXP) { this.totalXP = totalXP; }
    public void setCoins(int coins) { this.coins = coins; }
    public void setSouls(int souls) { this.souls = souls; }
    public void setKills(int kills) { this.kills = kills; }
    public void setDeaths(int deaths) { this.deaths = deaths; }
    public void setPlacedGenerators(int placedGenerators) { this.placedGenerators = placedGenerators; }
    public void setBanned(boolean banned) { this.banned = banned; }
    public void setRank(Rank rank) {
        // If staff rank can only have dif staff rank,
        // if non-staff rank can only have dif non-staff rank
        this.rank = rank;
        //((isStaff() && rank.isStaffRank()) || (!isStaff() && !rank.isStaffRank())) ? rank : this.rank;
        // otherwise no change
    }

    // == XP HELPERS ==
    public boolean addXP(int amount, boolean silent) {
        if (level >= LevelingFormula.getMaxLevel()) {
            currentXP = 0;
            return false;
        }

        currentXP += amount;
        totalXP += amount;

        boolean leveledUp = false;

        while (currentXP >= LevelingFormula.getXPForLevel(level) && level < LevelingFormula.getMaxLevel()) {
            int oldLevel = level;
            currentXP -= LevelingFormula.getXPForLevel(level);
            level++;
            leveledUp = true;

            // Trigger profile-level-up event (offline-safe)
            Bukkit.getPluginManager().callEvent(new ProfileLevelUpEvent(this, oldLevel, level));
        }

        if (!silent){
            getPlayer().sendMessage("§aYou gained §e" + amount + " XP§a.");

            if (leveledUp) {
                getPlayer().sendMessage("§6Level Up! New level: §b" + level);
            }
        }

        return leveledUp;
    }

    // == ECONOMY HELPERS ==
    public void addCoins(int amount) {
        this.coins += amount;
    }

    public void addSouls(int amount) {
        this.souls += amount;
    }

    // == OTHER ==
    public boolean isStaff(){ return this.rank != null && this.rank.isStaffRank(); }
}
