package com.k9lil.factions.managers;

import com.k9lil.factions.LilFactions;
import com.k9lil.factions.models.*;
import com.k9lil.profile.player.PlayerProfile;
import org.bukkit.Chunk;

import java.util.*;

public class FactionManager {

    private final LilFactions plugin;
    private final ClaimAssistant claimAssistant;
    private final DefenseAssistant defenseAssistant;
    private final RaidAssistant raidAssistant;

    private final Map<UUID, Faction> factionsById = new HashMap<>();
    private final Map<String, Faction> factionsByName = new HashMap<>();
    private final Map<String, Faction> profileToFaction = new HashMap<>();

    public FactionManager(LilFactions plugin) {
        this.plugin = plugin;
        this.claimAssistant = new ClaimAssistant(plugin);
        this.defenseAssistant = new DefenseAssistant(plugin);
        this.raidAssistant = new RaidAssistant(plugin);
    }

    // Create new faction and register it
    public Faction createFaction(String name, PlayerProfile creator) {
        Faction faction = new Faction(name);

        addMemberToFaction(creator.getProfileId(), creator.getUUID(), faction, FactionRank.LEADER);

        factionsById.put(faction.getId(), faction);
        factionsByName.put(name.toLowerCase(), faction);

        return faction;
    }

    public void registerFaction(Faction faction) {
        factionsById.put(faction.getId(), faction);
        factionsByName.put(faction.getName().toLowerCase(), faction);

        // Link members to faction
        for (FactionMember member : faction.getMembers().values()) {
            profileToFaction.put(member.getProfileId(), faction);
        }
    }


    public void deleteFaction(Faction faction) {
        claimAssistant.unclaimAll(faction);
        for (String profileId : faction.getMembers().keySet()) {
            profileToFaction.remove(profileId);
        }
        factionsById.remove(faction.getId());
        factionsByName.remove(faction.getName().toLowerCase());
    }

    public void addMemberToFaction(String profileId, UUID playerUUID, Faction faction, FactionRank rank) {

        // Add to Faction object
        faction.addMember(profileId, playerUUID, rank);

        // Register in manager
        profileToFaction.put(profileId, faction);
    }

    public void removeMemberFromFaction(String profileId) {
        Faction faction = profileToFaction.remove(profileId);

        if (faction != null) {
            faction.removeMember(profileId);
        }
    }

    public boolean claimChunk(Faction faction, Chunk chunk) {
        if (claimAssistant.isClaimed(chunk)) return false;
        return claimAssistant.claimChunk(faction, chunk);
    }

    public boolean unclaimChunk(Faction faction, Chunk chunk) {
        Faction owner = claimAssistant.getOwner(chunk);
        if (owner == null || !owner.equals(faction)) return false;
        return claimAssistant.unclaimChunk(faction, chunk);
    }

    public boolean isNameTaken(String name) {
        return factionsByName.containsKey(name.toLowerCase());
    }

    public Faction getFactionByName(String name) {
        return factionsByName.get(name.toLowerCase());
    }

    public Faction getFactionById(UUID id) { return factionsById.get(id); }

    public Faction getFactionByProfile(String profileId) {
        return profileToFaction.get(profileId);
    }

    public Collection<Faction> getAllFactions() {
        return factionsById.values();
    }

    public void linkProfileToFaction(String profileId, Faction faction) {
        profileToFaction.put(profileId, faction);
    }

    public ClaimAssistant getClaimAssistant(){
        return claimAssistant;
    }
    public DefenseAssistant getDefenseAssistant(){
        return defenseAssistant;
    }
    public RaidAssistant getRaidAssistant() { return raidAssistant; }
}
