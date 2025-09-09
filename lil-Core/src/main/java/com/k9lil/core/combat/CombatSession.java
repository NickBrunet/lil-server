package com.k9lil.core.combat;

import com.k9lil.core.LilCore;
import com.k9lil.profile.player.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.UUID;

public class CombatSession {
    private final LilCore plugin;

    private final UUID attacker;
    private final UUID victim;
    private final String logId;
    private long timestamp;

    private BukkitTask combatTask;
    private int combatTimer;

    public CombatSession(UUID attacker, UUID victim, String logId, long timestamp) {
        this.attacker = attacker;
        this.victim = victim;
        this.logId = logId;
        this.timestamp = timestamp;

        this.plugin = LilCore.getLilCore();
        this.combatTimer = plugin.getCombatTimer();

        Player attackerP = Bukkit.getPlayer(attacker);
        Player victimP = Bukkit.getPlayer(victim);

        plugin.sendCoreMessage(attackerP, "&7you have &centered&7 combat with &c" + victimP.getName());
        plugin.sendCoreMessage(victimP, "&7you have &centered&7 combat with &c" + attackerP.getName());

        restartCombatTask();
    }

    public void restartCombatTask(){
        stopCombatTask(true);

        combatTask = new BukkitRunnable() {
            @Override
            public void run() {
                double remaining = getRemainingSeconds();

                Player attackerP = Bukkit.getPlayer(attacker);
                Player victimP = Bukkit.getPlayer(victim);

                if (attackerP != null && attackerP.isOnline()) {
                    plugin.sendActionBar(attackerP, "&7In combat with &c" + (victimP != null ? victimP.getName() : "Unknown") + "&8: &e" + Math.round(remaining) + "s");
                }
                if (victimP != null && victimP.isOnline()) {
                    plugin.sendActionBar(victimP, "&7In combat with &c" + (attackerP != null ? attackerP.getName() : "Unknown") + "&8: &e" + Math.round(remaining) + "s");
                }

                if (remaining <= 0) { stopCombatTask(false);}
            }
        }.runTaskTimer(plugin, 0L, 20L);

    }

    public void stopCombatTask(boolean silent){
        if (combatTask != null) {
            combatTask.cancel();
            combatTask = null;

            if (silent) { return; }

            Player attackerP = Bukkit.getPlayer(attacker);
            Player victimP = Bukkit.getPlayer(victim);

            if (attackerP != null && attackerP.isOnline()) { plugin.sendActionBar(attackerP, ""); }
            if (victimP != null && victimP.isOnline()) { plugin.sendActionBar(victimP, ""); }

            plugin.sendCoreMessage(attackerP, "&7you have &aexited&7 combat with &c" + (victimP != null ? victimP.getName() : "Unknown"));
            plugin.sendCoreMessage(victimP, "&7you have &aexited&7 combat with &c" + (attackerP != null ? attackerP.getName() : "Unknown"));
        }
    }

    public UUID getAttacker() { return attacker; }
    public UUID getVictim() { return victim; }
    public String getLogId() { return logId; }
    public long getTimestamp() { return timestamp; }
    public void updateTimestamp(long newTime) {
        this.timestamp = newTime;
        restartCombatTask();
    }

    public double getRemainingSeconds() {
        long elapsed = System.currentTimeMillis() - getTimestamp();
        double secondsPassed = (double) elapsed / 1000.0;
        return combatTimer - secondsPassed;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof CombatSession other)) return false;
        return attacker.equals(other.attacker) && victim.equals(other.victim);
    }

    @Override
    public int hashCode() {
        return attacker.hashCode() ^ victim.hashCode();
    }
}
