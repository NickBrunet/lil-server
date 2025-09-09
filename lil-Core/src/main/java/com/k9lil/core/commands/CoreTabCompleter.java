package com.k9lil.core.commands;

import com.k9lil.core.LilCore;
import com.k9lil.core.displays.FancyTextDisplay;
import com.k9lil.core.region.Region;
import com.k9lil.core.region.RegionManager;
import com.k9lil.profile.permissions.RankManager;
import com.k9lil.profile.player.ProfileManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.TabCompleter;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CoreTabCompleter implements TabCompleter {

    private final LilCore plugin;
    private final RankManager rankManager;
    private final RegionManager regionManager;
    private final ProfileManager profileManager;

    public CoreTabCompleter(LilCore plugin) {
        this.plugin = plugin;
        this.rankManager = plugin.getRankManager();
        this.regionManager = plugin.getRegionManager();
        this.profileManager = plugin.getProfileManager();
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        String cmd = command.getName().toLowerCase();

        return switch (cmd) {
            // COMMANDS REQUIRING OWN HELPER
            case "display-admin" -> tabDisplayAdmin(sender, args);
            case "map-admin" -> tabMapAdmin(sender, args);
            case "item-admin" -> tabItemAdmin(sender, args);
            case "level-admin" -> tabLevelAdmin(sender, args);
            case "rank-admin" -> tabRankAdmin(sender, args);
            case "region-cuboid" -> tabRegionCuboid(sender, args);
            case "souls-admin" -> tabSoulsAdmin(sender, args);
            case "xp-admin" -> tabXpAdmin(sender, args);
            case "switchprofile" -> tabSwitchProfile(sender, args);
            default -> Collections.emptyList();
        };
    }

    private List<String> tabDisplayAdmin(CommandSender sender, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("create");
            completions.add("move");
            completions.add("remove");
            completions.add("list");
            completions.add("addtitle");
            completions.add("addbody");
            completions.add("removetitle");
            completions.add("removebody");
            completions.add("clear");
            completions.add("scale");
            completions.add("opacity");
            completions.add("setcommand");
        } else {
            String sub = args[0].toLowerCase();

            switch (sub) {
                case "create" -> {
                    if (args.length == 2) completions.add("FancyText");
                    if (args.length == 3) completions.add("<name>");
                }
                case "remove", "addtitle", "addbody", "removetitle", "removebody", "scale", "opacity", "move", "setcommand" -> {
                    if (args.length == 2)
                        completions.addAll(plugin.getFancyTextManager().getAll().stream().map(FancyTextDisplay::getName).toList());
                    if ((sub.equals("removetitle") || sub.equals("removebody")) && args.length == 3)
                        completions.add("<index>");
                    if ((sub.equals("scale") || sub.equals("opacity")) && args.length == 3)
                        completions.add("<value>");
                }
                case "clear" -> {
                    if (args.length == 2) {
                        completions.add("title");
                        completions.add("body");
                    } else if (args.length == 3) {
                        completions.addAll(plugin.getFancyTextManager().getAll().stream().map(FancyTextDisplay::getName).toList());
                    }
                }
            }
        }

        return completions;
    }


    private List<String> tabMapAdmin(CommandSender sender, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("generate");
            completions.add("remove");
        } else if (args[0].equalsIgnoreCase("generate")) {
            switch (args.length) {
                case 2 -> completions.add("<width in structures>");
                case 3 -> completions.add("<height in structures>");
            }
        }

        return completions;
    }

    private List<String> tabItemAdmin(CommandSender sender, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("give");
            completions.add("list");
        }
        else if (args[0].equalsIgnoreCase("list")) {
            if (args.length == 2) {
                completions.addAll(plugin.getCustomItemManager().getAllItemCategoryNames());
            }
        } else if (args[0].equalsIgnoreCase("give")) {
            switch (args.length) {
                case 2 -> completions.addAll(Bukkit.getOnlinePlayers().stream().map(p -> p.getName()).toList());
                case 3 -> {
                    completions.addAll(plugin.getCustomItemManager().getAllItemCategoryNames());
                    completions.addAll(plugin.getCustomItemManager().getAllItemIds());
                }
                case 4 -> completions.add("<amount>");
            }
        }

        return completions;
    }

    private List<String> tabLevelAdmin(CommandSender sender, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("set");
        } else if (args[0].equalsIgnoreCase("set")) {
            switch (args.length) {
                case 2 -> completions.addAll(Bukkit.getOnlinePlayers().stream().map(p -> p.getName()).toList());
                case 3 -> completions.add("<new level>");
            }
        }

        return completions;
    }

    private List<String> tabRankAdmin(CommandSender sender, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("set");
            completions.add("promote");
        } else if (args[0].equalsIgnoreCase("set")) {
            switch (args.length) {
                case 2 -> completions.addAll(Bukkit.getOnlinePlayers().stream().map(p -> p.getName()).toList());
                case 3 -> completions.addAll(rankManager.getAllRanks().stream().map(rank -> rank.getId()).toList());
            }
        }

        return completions;
    }

    private List<String> tabRegionCuboid(CommandSender sender, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("list");
            completions.add("create");
            completions.add("remove");
            completions.add("pos1");
            completions.add("pos2");
            completions.add("setpvp");
        } else if (args[0].equalsIgnoreCase("setpvp")) {
            switch (args.length) {
                case 2 -> completions.addAll(regionManager.getAllRegions().stream().map(Region::getName).toList());
                case 3 -> completions.add("<true|false>");
            }
        }

        return completions;
    }

    private List<String> tabSoulsAdmin(CommandSender sender, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("add");
            completions.add("set");
            completions.add("remove");
        } else {
            switch (args.length) {
                case 2 -> completions.addAll(Bukkit.getOnlinePlayers().stream().map(p -> p.getName()).toList());
                case 3 -> completions.add("<amount>");
            }
        }

        return completions;
    }


    private List<String> tabXpAdmin(CommandSender sender, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("add");
            completions.add("set");
        } else {
            switch (args.length) {
                case 2 -> completions.addAll(Bukkit.getOnlinePlayers().stream().map(p -> p.getName()).toList());
                case 3 -> completions.add("<amount>");
            }
        }

        return completions;

    }

    private List<String> tabSwitchProfile(CommandSender sender, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            Player player = (Player) sender;
            completions.addAll(profileManager.getProfileIds(player.getUniqueId()));
        }

        return completions;

    }
}
