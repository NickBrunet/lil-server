package com.k9lil.factions.models;

import com.k9lil.profile.player.*;
import org.bukkit.Location;

import java.util.*;

public class Faction {

    private final UUID id;
    private final String name;

    private Location home;
    private final Map<String, FactionMember> members; // Keyed by profileId

    public Faction(String name) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.members = new HashMap<>();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Location getHome() {
        return home;
    }

    public void setHome(Location home) {
        this.home = home;
    }

    public Map<String, FactionMember> getMembers() {
        return members;
    }

    public void addMember(PlayerProfile profile, FactionRank rank) {
        members.put(profile.getProfileId(), new FactionMember(profile, rank));
    }

    public void removeMember(String profileId) {
        members.remove(profileId);
    }

    public boolean isMember(String profileId) {
        return members.containsKey(profileId);
    }

    public FactionRank getRank(String profileId) {
        FactionMember member = members.get(profileId);
        return (member != null) ? member.getRank() : null;
    }

    public PlayerProfile getProfile(String profileId) {
        FactionMember member = members.get(profileId);
        return (member != null) ? member.getProfile() : null;
    }
}
