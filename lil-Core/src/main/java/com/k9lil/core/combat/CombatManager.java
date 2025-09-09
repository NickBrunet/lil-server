package com.k9lil.core.combat;

import com.k9lil.core.LilCore;
import com.k9lil.core.commands.admin.SpawnCommand;
import com.k9lil.profile.player.PlayerProfile;
import com.k9lil.profile.player.ProfileManager;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

public class CombatManager {

    private final LilCore plugin;
    private final ProfileManager profileManager;
    private final SpawnCommand spawnCommand;

    private final List<CombatSession> activeCombatSessions = new ArrayList<>();
    private final Map<UUID, UUID> lastAttackerMap = new HashMap<>(); // victim → attacker
    private final Map<UUID, UUID> lastVictimMap = new HashMap<>();   // attacker → victim


    private final double xpReward;
    private final int soulsReward;

    public CombatManager(LilCore lilCore) {
        this.plugin = lilCore;
        this.profileManager = lilCore.getProfileManager();
        this.spawnCommand = lilCore.getSpawnCommand();

        this.xpReward = lilCore.getCombatXpReward();
        this.soulsReward = lilCore.getCombatSoulsReward();

    }

    public void startCombatSession(Player attacker, Player victim) {
        long now = System.currentTimeMillis();

        // Check for existing log
        CombatSession existing = getCombatSession(attacker.getUniqueId(), victim.getUniqueId());
        if (existing != null) {
            existing.updateTimestamp(now); // refresh timer
            existing.restartCombatTask();
        } else {
            String logId = UUID.randomUUID().toString(); // or use a shorter ID system
            activeCombatSessions.add(new CombatSession(attacker.getUniqueId(), victim.getUniqueId(), logId, now));
        }
        // TRACK THE LAST VICTIM/ATTACKER OF OPPONENT
        lastAttackerMap.put(victim.getUniqueId(), attacker.getUniqueId());
        lastVictimMap.put(attacker.getUniqueId(), victim.getUniqueId());

        // CANCEL TELEPORTING TO SPAWN
        spawnCommand.cancelTeleportIfPending(victim);
        spawnCommand.cancelTeleportIfPending(attacker);
    }

    public CombatSession getCombatSession(UUID attacker, UUID victim) {
        cleanup();
        for (CombatSession log : activeCombatSessions) {
            if (log.getAttacker().equals(attacker) && log.getVictim().equals(victim)) {
                return log;
            }
        }
        return null;
    }

    public List<CombatSession> getAllActiveLogs() {
        cleanup();
        return new ArrayList<>(activeCombatSessions); // return a copy to avoid concurrent modification
    }

    public List<CombatSession> getLogsAgainst(UUID victim) {
        cleanup();
        return activeCombatSessions.stream()
                .filter(log -> log.getVictim().equals(victim))
                .collect(Collectors.toList());
    }

    public CombatSession getRecentLogAgainst(UUID victim) {
        cleanup();
        return activeCombatSessions.stream()
                .filter(log -> log.getVictim().equals(victim))
                .max(Comparator.comparingDouble(CombatSession::getRemainingSeconds))
                .orElse(null);
    }

    public List<CombatSession> getLogsBy(UUID attacker) {
        cleanup();
        return activeCombatSessions.stream()
                .filter(log -> log.getAttacker().equals(attacker))
                .collect(Collectors.toList());
    }

    public CombatSession getRecentLogBy(UUID attacker) {
        cleanup();
        return activeCombatSessions.stream()
                .filter(log -> log.getAttacker().equals(attacker))
                .max(Comparator.comparingDouble(CombatSession::getRemainingSeconds))
                .orElse(null);
    }

    public double calculatePlayerDamage(Player attacker, Player victim) {
        PlayerProfile attackerProfile = profileManager.getActiveProfile(attacker.getUniqueId());
        PlayerProfile victimProfile = profileManager.getActiveProfile(victim.getUniqueId());

        double attackerStrength = attackerProfile.getBaseStrength() + CombatHelper.getWeaponStrength(attacker);
        // victim base defense should not influence protection against players.
        double victimDefense = CombatHelper.getArmorDefense(victim);

        // Simplified scaling
        double damageFactor = (attackerStrength / 100);
        double protectionFactor = 1 - (victimDefense / 100);
        protectionFactor = Math.max(0, Math.min(1, protectionFactor)); // clamp between 0 and 1

        return damageFactor * protectionFactor;
    }

    public UUID getLastKnownAttacker(UUID victim) {
        return lastAttackerMap.get(victim);
    }

    public UUID getLastKnownVictim(UUID attacker) {
        return lastVictimMap.get(attacker);
    }


    public void clearLogs(UUID playerId) {
        List<CombatSession> toRemove = new ArrayList<>();

        for (CombatSession log : activeCombatSessions) {
            if (log.getAttacker().equals(playerId) || log.getVictim().equals(playerId)) {
                log.stopCombatTask(false);
                toRemove.add(log);
            }
        }

        activeCombatSessions.removeAll(toRemove);

        lastAttackerMap.remove(playerId);
        lastVictimMap.remove(playerId);
    }



    public boolean inCombat(UUID player){
        return !getLogsAgainst(player).isEmpty();
    }

    public void cleanup() { activeCombatSessions.removeIf(log -> log.getRemainingSeconds() <= 0); }
}
