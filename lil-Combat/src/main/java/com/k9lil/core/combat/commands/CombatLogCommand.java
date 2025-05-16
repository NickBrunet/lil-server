package com.k9lil.core.combat.commands;

import com.k9lil.core.combat.utils.CombatLog;
import com.k9lil.core.combat.utils.CombatTracker;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

public class CombatLogCommand implements CommandExecutor {

    private final CombatTracker combatTracker;

    public CombatLogCommand(CombatTracker tracker) {
        this.combatTracker = tracker;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player) || !player.isOp()) {
            sender.sendMessage("§cOnly operators can use this command.");
            return true;
        }

        sender.sendMessage("§7---- §bActive Combat Logs §7----");

        if (combatTracker.getAllActiveLogs().isEmpty()) {
            sender.sendMessage("§7No active combat logs.");
            return true;
        }

        for (CombatLog log : combatTracker.getAllActiveLogs()) {
            Player attacker = Bukkit.getPlayer(log.getAttacker());
            Player victim = Bukkit.getPlayer(log.getVictim());

            String attackerName = attacker != null ? attacker.getName() : "§c[Offline]";
            String victimName = victim != null ? victim.getName() : "§c[Offline]";
            int remaining = combatTracker.getRemainingSeconds(log);

            sender.sendMessage("§e" + attackerName + " §7→ §c" + victimName
                    + " §7(§f" + remaining + "s§7 left) §8[§o" + log.getLogId().substring(0, 6) + "§8]");
        }
        return true;
    }
}
