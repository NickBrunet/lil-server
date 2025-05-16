package com.k9lil.factions.models;

import com.k9lil.profile.player.*;

import java.util.UUID;

public class FactionMember {

    private final String profileId;
    private final PlayerProfile profile;
    private final UUID playerUUID;
    private FactionRank rank;

    public FactionMember(PlayerProfile profile, FactionRank rank) {
        this.profile = profile;
        this.profileId = profile.getProfileId(); // Must be stable and unique
        this.playerUUID = profile.getPlayer() == null ? profile.getOfflinePlayer().getUniqueId() : profile.getPlayer().getUniqueId();
        this.rank = rank;
    }

    public PlayerProfile getProfile() {
        return profile;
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
