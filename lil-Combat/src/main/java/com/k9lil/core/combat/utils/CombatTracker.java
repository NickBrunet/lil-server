package com.k9lil.core.combat.utils;

import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

public class CombatTracker {

    private final List<CombatLog> activeLogs = new ArrayList<>();
    private final long combatDurationMillis;

    public CombatTracker(int combatDurationSeconds) {
        this.combatDurationMillis = combatDurationSeconds * 1000L;
    }

    public void tag(Player attacker, Player victim) {
        long now = System.currentTimeMillis();

        // Check for existing log
        CombatLog existing = getLog(attacker.getUniqueId(), victim.getUniqueId());
        if (existing != null) {
            existing.updateTimestamp(now); // refresh timer
        } else {
            String logId = UUID.randomUUID().toString(); // or use a shorter ID system
            activeLogs.add(new CombatLog(attacker.getUniqueId(), victim.getUniqueId(), logId, now));
        }
    }

    public CombatLog getLog(UUID attacker, UUID victim) {
        cleanup(); // purge expired logs
        for (CombatLog log : activeLogs) {
            if (log.getAttacker().equals(attacker) && log.getVictim().equals(victim)) {
                return log;
            }
        }
        return null;
    }

    public long getRemainingTimeMillis(CombatLog log) {
        long elapsed = System.currentTimeMillis() - log.getTimestamp();
        return Math.max(0, combatDurationMillis - elapsed);
    }


    public int getRemainingSeconds(CombatLog log) {
        return (int) Math.ceil(getRemainingTimeMillis(log) / 1000.0);
    }

    public List<CombatLog> getAllActiveLogs() {
        return new ArrayList<>(activeLogs); // return a copy to avoid concurrent modification
    }

    public List<CombatLog> getLogsAgainst(UUID victim) {
        cleanup();
        return activeLogs.stream()
                .filter(log -> log.getVictim().equals(victim))
                .collect(Collectors.toList());
    }

    public List<CombatLog> getLogsBy(UUID attacker) {
        cleanup();
        return activeLogs.stream()
                .filter(log -> log.getAttacker().equals(attacker))
                .collect(Collectors.toList());
    }

    public void cleanup() {
        long now = System.currentTimeMillis();
        activeLogs.removeIf(log -> (now - log.getTimestamp()) > combatDurationMillis);
    }
}
