package com.k9lil.core.combat.listeners;

import com.k9lil.core.combat.utils.CombatTracker;
import com.k9lil.core.region.RegionManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class CombatListener implements Listener {
    private final CombatTracker combatTracker;
    private final RegionManager regionManager;

    public CombatListener(CombatTracker combatTracker, RegionManager regionManager) {
        this.combatTracker = combatTracker;
        this.regionManager = regionManager;
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) return;
        if (!(event.getDamager() instanceof Player attacker)) return;

        if (!regionManager.isPvpAllowedAt(attacker.getLocation()) || !regionManager.isPvpAllowedAt(victim.getLocation())) {
            event.setCancelled(true);
            attacker.sendMessage("§cPvP is disabled in this region!");
            return;
        }

        combatTracker.tag(attacker, victim);

        victim.sendMessage("§cYou are now in combat with " + attacker.getName() + "!");
        attacker.sendMessage("§cYou are now in combat with " + victim.getName() + "!");
    }

}
