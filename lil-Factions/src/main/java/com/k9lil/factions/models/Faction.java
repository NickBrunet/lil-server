package com.k9lil.factions.models;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.*;

public class Faction {

    private final UUID id;
    private final String name;

    private Location home;
    private final Map<String, FactionMember> members; // Keyed by profileId

    private final int baseStrength = 10;
    private final Set<Claim> claims = new HashSet<>();
    private final Set<Defense> defenses = new HashSet<>();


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

    public void addMember(String profileId, UUID playerUUID, FactionRank rank) {
        members.put(profileId, new FactionMember(profileId, playerUUID, rank));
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

    public Set<Claim> getClaims() {
        return claims;
    }

    public Set<Defense> getDefenses() {
        return defenses;
    }

    public int getClaimCount() {
        return claims.size();
    }

    public boolean hasClaim(Claim chunk) {
        return claims.contains(chunk);
    }

    public void addClaim(Claim chunk) { claims.add(chunk); }

    public void removeClaim(Claim chunk) {
        claims.remove(chunk);
    }

    public void addDefense(Defense defense) { defenses.add(defense); }

    public void removeDefense(Defense defense) {
        defenses.remove(defense);
    }

    public int getTotalStrength() {
        return baseStrength + getBonusStrength();
    }

    public int getBaseStrength() {
        return baseStrength;
    }

    public int getBonusStrength() {
        return 0;
    }

}
