package com.k9lil.factions.models;

import org.bukkit.entity.Player;

import java.util.UUID;

public class FactionMember {

    private final String profileId;
    private final UUID playerUUID;
    private FactionRank rank;

    public FactionMember(String profileId, UUID playerUUID, FactionRank rank) {
        this.profileId = profileId; // Must be stable and unique
        this.playerUUID = playerUUID;
        this.rank = rank;
    }

    public UUID getPlayerUUID() {
        return playerUUID;
    }

    public String getProfileId() {
        return profileId;
    }

    public FactionRank getRank() {
        return rank;
    }

    public void setRank(FactionRank rank) {
        this.rank = rank;
    }
}
