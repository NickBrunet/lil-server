package com.k9lil.core.commands.admin;

import com.k9lil.core.LilCore;
import com.k9lil.core.region.Region;
import com.k9lil.core.region.RegionCuboid;
import com.k9lil.core.region.RegionManager;
import com.k9lil.core.utils.ColorUtil;
import com.k9lil.profile.player.*;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.*;

public class RegionCuboidCommand implements CommandExecutor {

    private final LilCore plugin;
    private final ProfileManager profileManager;
    private final RegionManager regionManager;
    private final String rankId;
    private final Map<UUID, Location> pos1 = new HashMap<>();
    private final Map<UUID, Location> pos2 = new HashMap<>();

    public RegionCuboidCommand(LilCore plugin, String rankId) {
        this.plugin = plugin;
        this.profileManager = plugin.getProfileManager();
        this.regionManager = plugin.getRegionManager();
        this.rankId = rankId;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }

        if (!profileManager.hasRank(player, rankId)) {
            player.sendMessage(ColorUtil.format("&cYou must be " + rankId + " or higher to use this command."));
            return true;
        }

        if (args.length == 0) {
            player.sendMessage("§cUsage: /region-cuboid <list|create|remove|pos1|pos2|setpvp>");
            return true;
        }

        String sub = args[0].toLowerCase();
        switch (sub) {
            case "list" -> {
                List<Region> cuboids = regionManager.getAllRegions().stream()
                        .filter(r -> r instanceof RegionCuboid)
                        .toList();

                if (cuboids.isEmpty()) {
                    player.sendMessage("§7No cuboid regions defined.");
                    return true;
                }

                player.sendMessage("§aCuboid Regions:");
                for (Region region : cuboids) {
                    player.sendMessage("§e- " + region.getName());
                }
            }

            case "setpvp" -> {
                if (args.length != 3) {
                    player.sendMessage("§cUsage: /region-cuboid setpvp <region> <true|false>");
                    return true;
                }

                String regionName = args[1];
                String value = args[2].toLowerCase();

                Region region = regionManager.getRegion(regionName);
                if (!(region instanceof RegionCuboid cuboid)) {
                    player.sendMessage("§cNo cuboid region found by that name.");
                    return true;
                }

                if (!value.equals("true") && !value.equals("false")) {
                    player.sendMessage("§cValue must be true or false.");
                    return true;
                }

                boolean enable = Boolean.parseBoolean(value);
                cuboid.setPvpEnabled(enable);

                player.sendMessage("§aSet PvP for region §e" + regionName + " §ato §b" + enable);
            }

            case "pos1" -> {
                Block block = player.getTargetBlockExact(20);
                if (block == null) {
                    player.sendMessage("§cNo block in sight.");
                    return true;
                }
                pos1.put(player.getUniqueId(), block.getLocation());
                player.sendMessage("§aSet Pos1 at targeted block.");
            }

            case "pos2" -> {
                Block block = player.getTargetBlockExact(20);
                if (block == null) {
                    player.sendMessage("§cNo block in sight.");
                    return true;
                }
                pos2.put(player.getUniqueId(), block.getLocation());
                player.sendMessage("§aSet Pos2 at targeted block.");
            }


            case "create" -> {
                if (args.length != 2) {
                    player.sendMessage("§cUsage: /region create <name>");
                    return true;
                }
                Location c1 = pos1.get(player.getUniqueId());
                Location c2 = pos2.get(player.getUniqueId());
                if (c1 == null || c2 == null) {
                    player.sendMessage("§cYou must set both pos1 and pos2 first.");
                    return true;
                }
                String name = args[1];
                if (regionManager.getRegion(name) != null) {
                    player.sendMessage("§cA region with that name already exists.");
                    return true;
                }
                regionManager.addRegion(new RegionCuboid(name, c1, c2));
                player.sendMessage("§aCreated region §e" + name);
            }

            case "remove" -> {
                if (args.length != 2) {
                    player.sendMessage("§cUsage: /region remove <name>");
                    return true;
                }
                String name = args[1];
                if (regionManager.getRegion(name) == null) {
                    player.sendMessage("§cRegion not found.");
                    return true;
                }
                regionManager.removeRegion(name);
                player.sendMessage("§aRemoved region §e" + name);
            }

            default -> {
                player.sendMessage("§cUnknown subcommand.");
            }
        }

        return true;
    }
}
