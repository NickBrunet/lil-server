package com.k9lil.factions.managers;

import com.k9lil.factions.LilFactions;
import com.k9lil.factions.models.*;
import com.k9lil.profile.player.PlayerProfile;

import java.util.*;

public class FactionManager {

    private final LilFactions plugin;

    private final Map<UUID, Faction> factionsById = new HashMap<>();
    private final Map<String, Faction> factionsByName = new HashMap<>();
    private final Map<String, Faction> profileToFaction = new HashMap<>();

    public FactionManager(LilFactions plugin) {
        this.plugin = plugin;
    }

    // Create new faction and register it
    public Faction createFaction(String name, PlayerProfile creator) {
        Faction faction = new Faction(name);

        addMemberToFaction(creator, faction, FactionRank.LEADER);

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
        for (String profileId : faction.getMembers().keySet()) {
            profileToFaction.remove(profileId);
        }
        factionsById.remove(faction.getId());
        factionsByName.remove(faction.getName().toLowerCase());
    }

    public void addMemberToFaction(PlayerProfile profile, Faction faction, FactionRank rank) {
        String profileId = profile.getProfileId();

        // Add to Faction object
        faction.addMember(profile, rank);

        // Register in manager
        profileToFaction.put(profileId, faction);
    }

    public void removeMemberFromFaction(PlayerProfile profile) {
        String profileId = profile.getProfileId();
        Faction faction = profileToFaction.remove(profileId);

        if (faction != null) {
            faction.removeMember(profileId);
        }
    }

    public boolean isNameTaken(String name) {
        return factionsByName.containsKey(name.toLowerCase());
    }

    public Faction getFactionByName(String name) {
        return factionsByName.get(name.toLowerCase());
    }

    public Faction getFactionByProfile(String profileId) {
        return profileToFaction.get(profileId);
    }

    public Collection<Faction> getAllFactions() {
        return factionsById.values();
    }

    public void linkProfileToFaction(String profileId, Faction faction) {
        profileToFaction.put(profileId, faction);
    }
}
