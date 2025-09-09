package com.k9lil.core.commands.admin;

import com.k9lil.core.LilCore;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


public class SpawnCommand implements CommandExecutor {

    private final LilCore lilCore;

    private final Map<UUID, BukkitTask> teleportTasks = new HashMap<>();

    public SpawnCommand(LilCore lilCore) {
        this.lilCore = lilCore;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }

        UUID uuid = player.getUniqueId();

        if (teleportTasks.containsKey(uuid)) {
            // Cancel teleport
            teleportTasks.remove(uuid).cancel();
            player.removePotionEffect(PotionEffectType.CONFUSION);
            player.removePotionEffect(PotionEffectType.SLOW);
            lilCore.sendCoreMessage(player, "&c❌ &7Teleportation cancelled.");
            return true;
        }

        if (lilCore.getCombatManager().inCombat(uuid)) {
            lilCore.sendCoreMessage(player, "&c⚠ &7You cannot teleport while in &ccombat!");
            return true;
        }

        // Add effects
        int durationTicks = 20 * 10; // 5 seconds

        player.removePotionEffect(PotionEffectType.CONFUSION);
        player.removePotionEffect(PotionEffectType.SLOW);

        player.addPotionEffect(new PotionEffect(PotionEffectType.CONFUSION, durationTicks, 2, false, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, durationTicks, 10, false, false, false));

        lilCore.sendCoreMessage(player, "&e⌛ &7Teleporting in &e5 seconds... &7run again to &ccancel.");

        // Start teleport task
        BukkitTask task = new BukkitRunnable() {
            @Override
            public void run() {
                teleportTasks.remove(uuid);
                player.removePotionEffect(PotionEffectType.CONFUSION);
                player.removePotionEffect(PotionEffectType.SLOW);
                player.teleport(lilCore.getMainWorldSpawn());
                lilCore.sendCoreMessage(player, "&a✔ &7Teleported to main world.");
            }
        }.runTaskLater(lilCore, 20 * 5); // 5 seconds

        teleportTasks.put(uuid, task);

        return true;
    }

    public void cancelTeleportIfPending(Player player) {
        UUID uuid = player.getUniqueId();
        BukkitTask task = teleportTasks.remove(uuid);
        if (task != null) {
            task.cancel();
            player.removePotionEffect(PotionEffectType.CONFUSION);
            player.removePotionEffect(PotionEffectType.SLOW);
            lilCore.sendCoreMessage(player, "&c❌ &7Teleport cancelled due to combat.");
        }
    }

}

