package com.k9lil.core.commands.admin;

import com.k9lil.core.LilCore;
import com.k9lil.core.worldgen.map.MapManager;
import com.k9lil.profile.player.ProfileManager;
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

public class MapCommand implements CommandExecutor {

    private final LilCore lilCore;
    private final MapManager mapManager;
    private final ProfileManager profileManager;
    private final Map<UUID, BukkitTask> teleportTasks = new HashMap<>();
    private final String rankId;

    public MapCommand(LilCore lilCore, String rankId) {
        this.lilCore = lilCore;
        this.mapManager = lilCore.getMapManager();
        this.profileManager = lilCore.getProfileManager();
        this.rankId = rankId;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }

        if (args.length < 1 || !args[0].equalsIgnoreCase("teleport")) {
            lilCore.sendCoreMessage(player, "&7Usage&8: &e/map teleport");
            return true;
        }

        if (mapManager.isActive()) {
            lilCore.sendCoreMessage(player, "&7There is &cno active generator map&7 right now!");
            return true;
        }

        if (mapManager.isPlayerInMap(player)){
            lilCore.sendCoreMessage(player, "&7You may not use this command in the generator map!");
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
                mapManager.teleportPlayerToMainMap(player);
                lilCore.sendCoreMessage(player, "&a✔ &7Teleported to a random safe location in &agenerator map.");
            }
        }.runTaskLater(lilCore, 20 * 5); // 5 seconds

        teleportTasks.put(uuid, task);

        return true;
    }
}
