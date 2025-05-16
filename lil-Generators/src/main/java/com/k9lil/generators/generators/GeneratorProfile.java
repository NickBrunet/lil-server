package com.k9lil.generators.generators;

import com.k9lil.profile.player.*;
import org.bukkit.Location;

import java.util.Map;
import java.util.UUID;

// == Represents a placed generator tied to a specific profile ==
public class GeneratorProfile {

    // == SERIALIZED FIELDS ==
    private String generatorId;
    private UUID ownerUUID;
    private String profileId;
    private Location location;
    private int tier;
    private long lastGenerationTime;
    private long coinsGenerated;

    // == RUNTIME-ONLY FIELD ==
    private transient PlayerProfile ownerProfile;

    // == CONSTRUCTOR ==
    public GeneratorProfile(String generatorId, PlayerProfile ownerProfile, Location location, int tier) {
        this.generatorId = generatorId;
        this.ownerUUID = ownerProfile.getUuid();
        this.profileId = ownerProfile.getProfileId();
        this.ownerProfile = ownerProfile;

        this.location = location;
        this.tier = tier;
        this.lastGenerationTime = System.currentTimeMillis();
        this.coinsGenerated = 0;
    }

    // == RECONSTRUCTION ==
    public void linkOwnerProfile(PlayerProfile profile) {
        this.ownerProfile = profile;
    }

    // == GETTERS ==
    public String getGeneratorId() {
        return generatorId;
    }

    public UUID getOwnerUUID() {
        return ownerUUID;
    }

    public String getProfileId() {
        return profileId;
    }

    public PlayerProfile getOwnerProfile() {
        return ownerProfile;
    }

    public Location getLocation() {
        return location;
    }

    public int getTier() {
        return tier;
    }

    public long getLastGenerationTime() {
        return lastGenerationTime;
    }

    public long getCoinsGenerated() {
        return coinsGenerated;
    }

    // == SETTERS ==
    public void setTier(int tier) {
        this.tier = tier;
    }

    public void setLastGenerationTime(long time) {
        this.lastGenerationTime = time;
    }

    public void addGeneratedCoins(long amount) {
        this.coinsGenerated += amount;
    }

    // == MODIFIERS ==
    public boolean upgradeTier(Map<Integer, GeneratorTier> tierData) {
        int currentTier = this.tier;
        GeneratorTier currentTierData = tierData.get(currentTier);
        GeneratorTier nextTierData = tierData.get(currentTier + 1);

        if (nextTierData == null) return false; // already max tier

        if (ownerProfile.getCoins() < currentTierData.getUpgradeCost()) return false;

        // Subtract cost and upgrade
        ownerProfile.setCoins(ownerProfile.getCoins() - currentTierData.getUpgradeCost());
        this.tier++;
        this.lastGenerationTime = System.currentTimeMillis(); // reset tick timer
        return true;
    }

}
