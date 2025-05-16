package com.k9lil.core.combat;

import com.k9lil.core.LilCore;
import com.k9lil.core.combat.commands.CombatLogCommand;
import com.k9lil.core.combat.listeners.CombatListener;
import com.k9lil.core.combat.utils.*;

import com.k9lil.core.region.RegionManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class LilCombat extends JavaPlugin {
    private CombatTracker combatTracker;
    private RegionManager regionManager;

    @Override
    public void onEnable() {

        // == REGISTER MANAGERS ==
        this.combatTracker = new CombatTracker(15); // 15 seconds
        this.regionManager = LilCore.regionManager;

        // == REGISTER COMBAT LISTENER ==
        getServer().getPluginManager().registerEvents(new CombatListener(combatTracker, regionManager), this);

        // == COMMANDS ==
        getCommand("activecombatlog").setExecutor(new CombatLogCommand(combatTracker));

        // == MAIN COMBAT TIMER LOOP ==
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            List<CombatLog> logs = combatTracker.getAllActiveLogs(); // You’ll define this accessor
            if (!logs.isEmpty()) {
                for (CombatLog log : logs) {
                    int remaining = combatTracker.getRemainingSeconds(log);

                    Player attacker = Bukkit.getPlayer(log.getAttacker());
                    Player victim = Bukkit.getPlayer(log.getVictim());

                    if (attacker != null && attacker.isOnline()) {
                        attacker.sendActionBar("§cIn combat with §f" + (victim != null ? victim.getName() : "Unknown") + "§c: §e" + remaining + "s");
                    }
                    if (victim != null && victim.isOnline()) {
                        victim.sendActionBar("§cIn combat with §f" + (attacker != null ? attacker.getName() : "Unknown") + "§c: §e" + remaining + "s");
                    }
                }
                combatTracker.cleanup();
            }
        }, 20L, 20L);


    }
}
