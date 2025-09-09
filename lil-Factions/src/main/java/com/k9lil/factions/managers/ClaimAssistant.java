package com.k9lil.factions.managers;

import com.k9lil.factions.LilFactions;
import com.k9lil.factions.models.Claim;
import com.k9lil.factions.models.Faction;
import org.bukkit.Chunk;

import java.util.HashMap;
import java.util.Map;

public class ClaimAssistant {

    private final LilFactions plugin;
    private final Map<Claim, Faction> factionByClaims = new HashMap<>();
    private final Map<Chunk, Claim>  claimByChunk = new HashMap<>();

    public ClaimAssistant(LilFactions plugin){
        this.plugin = plugin;
    }

    public boolean isClaimed(Chunk chunk) {
        Claim claim = claimByChunk.get(chunk);
        return factionByClaims.containsKey(claim);
    }

    public Faction getOwner(Chunk chunk) {
        Claim claim = claimByChunk.get(chunk);
        return factionByClaims.get(claim);
    }

    public boolean claimChunk(Faction faction, Chunk chunk) {
        Claim cc = new Claim(chunk);
        if (factionByClaims.containsKey(cc)) return false;

        factionByClaims.put(cc, faction);
        claimByChunk.put(chunk, cc);
        faction.addClaim(cc);
        return true;
    }

    public boolean unclaimChunk(Faction faction, Chunk chunk) {
        Claim claim = claimByChunk.get(chunk);
        if (factionByClaims.get(claim) != faction) return false;

        factionByClaims.remove(claim);
        claimByChunk.remove(chunk);
        faction.removeClaim(claim);
        return true;
    }

    public void unclaimAll(Faction faction) {
        factionByClaims.entrySet().removeIf(entry -> {
            boolean owned = entry.getValue().equals(faction);
            if (owned) faction.removeClaim(entry.getKey());
            return owned;
        });
        factionByClaims.clear();
        claimByChunk.clear();
    }

    public Map<Claim, Faction> getAllClaims() {
        return factionByClaims;
    }
}
