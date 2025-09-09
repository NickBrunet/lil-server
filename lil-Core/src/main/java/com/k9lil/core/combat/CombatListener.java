package com.k9lil.core.combat;

import com.k9lil.core.LilCore;
import com.k9lil.core.region.RegionManager;
import com.k9lil.profile.player.PlayerProfile;
import com.k9lil.profile.player.ProfileManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

public class CombatListener implements Listener {

    private final LilCore plugin;
    private final ProfileManager profileManager;
    private final CombatManager combatManager;
    private final RegionManager regionManager;

    public CombatListener(LilCore plugin) {
        this.plugin = plugin;
        this.combatManager = plugin.getCombatManager();
        this.regionManager = plugin.getRegionManager();
        this.profileManager = plugin.getProfileManager();
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) return;
        if (!(event.getDamager() instanceof Player attacker)) return;

        if (!regionManager.isPvpAllowedAt(attacker.getLocation()) || !regionManager.isPvpAllowedAt(victim.getLocation())) {
            event.setCancelled(true);
            plugin.sendCoreMessage(attacker, "&cPvp&7 is disabled in this region!");
            return;
        }

        float cooldownFactor = attacker.getAttackCooldown();
        double criticalFactor = CombatHelper.isCriticalHit(attacker) ? 1.25 : 1;
        double modified = combatManager.calculatePlayerDamage(attacker, victim);
        event.setDamage(modified * cooldownFactor * criticalFactor);

        //plugin.sendCoreMessage(attacker, "&7[DEBUG] damage&8: &c" + (event.getDamage() / 2) + "❤");

        combatManager.startCombatSession(attacker, victim);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player dead = event.getEntity();
        UUID deadId = dead.getUniqueId();

        // Case 1: This player was a victim, find their attacker
        UUID attackerId = combatManager.getLastKnownAttacker(deadId);
        if (attackerId != null) {
            Player attacker = Bukkit.getPlayer(attackerId);
            if (attacker != null && attacker.isOnline()) {
                giveKillRewards(attacker, dead);
            }
        }

        // Case 2: This player was the attacker and died due to combat log → reward their victim
        UUID victimId = combatManager.getLastKnownVictim(deadId);
        if (victimId != null) {
            Player victim = Bukkit.getPlayer(victimId);
            if (victim != null && victim.isOnline()) {
                giveKillRewards(victim, dead);
            }
        }

        combatManager.clearLogs(deadId); // clean up both attacker/victim data
    }

    public void giveKillRewards(Player player, Player dead){
        PlayerProfile profile = profileManager.getActiveProfile(player.getUniqueId());

        String rewards = "&b+" + plugin.getCombatXpReward() + " XP &7and &d+" + plugin.getCombatSoulsReward() + " souls.";
        plugin.sendCoreMessage(player, "&7You killed &c" + dead.getName() + " &7and received " + rewards);

        profile.addXP((int)plugin.getCombatXpReward());
        profile.addSouls(plugin.getCombatSoulsReward());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player quitter = event.getPlayer();
        UUID quitterId = quitter.getUniqueId();

        // If the player was a victim in combat, punish them
        CombatSession sessionAsVictim = combatManager.getRecentLogAgainst(quitterId);
        if (sessionAsVictim != null) {
            Player attacker = Bukkit.getPlayer(sessionAsVictim.getAttacker());
            if (attacker != null && attacker.isOnline()) {
                plugin.sendCoreMessage(attacker, "&c" + quitter.getName() + " &7attempted to flea combat and died to you!");
            }
            quitter.setHealth(0); // dies, triggers PlayerDeathEvent
            return; // skip checking if attacker
        }

        // If the player was an attacker in combat, also punish them
        CombatSession sessionAsAttacker = combatManager.getRecentLogBy(quitterId);
        if (sessionAsAttacker != null) {
            Player victim = Bukkit.getPlayer(sessionAsAttacker.getVictim());
            if (victim != null && victim.isOnline()) {
                plugin.sendCoreMessage(victim, "&c" + quitter.getName() + " &7attempted to flea combat and died to you!");
            }
            quitter.setHealth(0); // dies, triggers PlayerDeathEvent
        }
    }

}
