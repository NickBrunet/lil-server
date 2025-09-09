package com.k9lil.core.commands.admin;

import com.k9lil.core.worldgen.map.MapManager;
import com.k9lil.core.LilCore;
import com.k9lil.profile.player.ProfileManager;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MapAdminCommand implements CommandExecutor {

    private final LilCore lilCore;
    private final MapManager mapManager;
    private final ProfileManager profileManager;

    private final Map<UUID, Long> pendingGenerateConfirmations = new HashMap<>();
    private final Map<UUID, Long> pendingRemoveConfirmations = new HashMap<>();

    private final String rankId;
    private String mapWorldName;

    public MapAdminCommand(LilCore lilCore, String rankId) {
        this.lilCore = lilCore;
        this.mapManager = lilCore.getMapManager();
        this.profileManager = lilCore.getProfileManager();
        this.rankId = rankId;
        this.mapWorldName = lilCore.getMapWorldName();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }

        if (!profileManager.hasRank(player, rankId)) {
            lilCore.sendCoreMessage(player, "&7You must be staff rank &e" + rankId + "&7 or higher to use this command.");
            return true;
        }

        if (args.length < 1) {
            lilCore.sendCoreMessage(player, "&7Usage&8: &e/map-admin <generate|remove> [width] [height]");
            return true;
        }

        if (args[0].equalsIgnoreCase("generate")) {
            if (args.length < 3) {
                lilCore.sendCoreMessage(player, "&7Usage&8: &e/map-admin generate [width] [height]");
                return true;
            }

            int gridSize, layers;
            try {
                gridSize = Integer.parseInt(args[1]);
                layers = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                lilCore.sendCoreMessage(player, "&7Invalid number format for arguments 2 or 3.");
                return true;
            }

            UUID uuid = player.getUniqueId();
            long now = System.currentTimeMillis();

            if (!pendingGenerateConfirmations.containsKey(uuid) || now - pendingGenerateConfirmations.get(uuid) > 10000) {
                pendingGenerateConfirmations.put(uuid, now);
                lilCore.sendCoreMessage(player, "&e⚠ &7You are about to generate structures over a &e" + gridSize + "x" + gridSize + "x" + layers + "&7 structure area.");
                lilCore.sendCoreMessage(player, "&7Repeat the command within §e10s &7to &aconfirm.");
                return true;
            }

            pendingGenerateConfirmations.remove(uuid);

            FileConfiguration config = lilCore.getConfig();
            double power = config.getDouble("world-map.power", 1.5);
            double tolerance = config.getDouble("world-map.tolerance", 0.025);
            int structureSize = config.getInt("world-map.structure-size", 11);
            int spacing = config.getInt("world-map.spacing", 2);

            World world = lilCore.getServer().getWorld(mapWorldName);
            if (world == null) {
                lilCore.sendCoreMessage(player, "&c⚠ &7Could not find world named '&c" + mapWorldName + "&7' from config.");
                return true;
            }

            int startY = config.getInt("world-map.start-y");

            lilCore.sendCoreMessage(player, "&7Beginning &aMap generation.");

            mapManager.generateMap(player, world, startY, gridSize, layers, power, tolerance, structureSize, spacing);

            return true;
        }

        if (args[0].equalsIgnoreCase("remove")) {
            UUID uuid = player.getUniqueId();
            long now = System.currentTimeMillis();

            if (!pendingRemoveConfirmations.containsKey(uuid) || now - pendingRemoveConfirmations.get(uuid) > 10000) {
                pendingRemoveConfirmations.put(uuid, now);
                lilCore.sendCoreMessage(player, "&e⚠ &7You are about to remove the entire generated map.");
                lilCore.sendCoreMessage(player, "&c⚠ &7this can cause &cdata corruption&7 use cautiously.");
                lilCore.sendCoreMessage(player, "&7Repeat the command within §e10s &7to &aconfirm.");
                return true;
            }

            pendingRemoveConfirmations.remove(uuid);

            lilCore.sendCoreMessage(player, "&7Beginning &cMap removal.");
            mapManager.removeMap(player);
            return true;
        }

        return true;
    }
}
