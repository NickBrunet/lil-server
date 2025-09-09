package com.k9lil.factions.managers;

import com.k9lil.factions.LilFactions;
import com.k9lil.factions.models.Raid;
import org.bukkit.Bukkit;

import java.util.*;

public class RaidAssistant {

    private final LilFactions plugin;

    private final Map<UUID, Raid> activeRaids = new HashMap<>(); // Keyed by attackerFactionId
    private final Map<UUID, Long> cooldownFactions = new HashMap<>();

    public RaidAssistant(LilFactions plugin) {
        this.plugin = plugin;
    }

    public boolean startRaid(UUID attackerFactionId, UUID victimFactionId, long durationMillis, long cooldownMillis) {
        if (isFactionInRaid(attackerFactionId) || isFactionInRaid(victimFactionId) || cooldownFactions.get(attackerFactionId) != null)
            return false;

        Raid raid = new Raid(attackerFactionId, victimFactionId, durationMillis);
        activeRaids.put(attackerFactionId, raid);

        // Schedule end and cooldown
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            endRaid(attackerFactionId);
            long cooldownEnd = System.currentTimeMillis() + cooldownMillis;
            cooldownFactions.put(attackerFactionId, cooldownEnd);

            Bukkit.getScheduler().runTaskLater(plugin, () -> cooldownFactions.remove(attackerFactionId), cooldownMillis / 50);

        }, durationMillis / 50);

        return true;
    }

    public boolean isFactionInRaid(UUID factionId) {
        return activeRaids.values().stream().anyMatch(raid ->
                raid.getAttackerFactionId().equals(factionId) || raid.getVictimFactionId().equals(factionId)
        );
    }

    public Raid getRaidByAttacker(UUID attackerFactionId) {
        return activeRaids.get(attackerFactionId);
    }

    public Raid getRaidInvolving(UUID factionId) {
        return activeRaids.values().stream().filter(raid ->
                raid.getAttackerFactionId().equals(factionId) || raid.getVictimFactionId().equals(factionId)
        ).findFirst().orElse(null);
    }

    public void endRaid(UUID attackerFactionId) {
        activeRaids.remove(attackerFactionId);
    }

    public boolean isFactionInCooldown(UUID factionId) {
        Long end = cooldownFactions.get(factionId);
        return end != null && System.currentTimeMillis() < end;
    }

    public long getCooldownRemainingMillis(UUID factionId) {
        Long end = cooldownFactions.get(factionId);
        if (end == null) return 0;
        return Math.max(0, end - System.currentTimeMillis());
    }

}

