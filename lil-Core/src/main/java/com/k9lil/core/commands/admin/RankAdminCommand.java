package com.k9lil.core.commands.admin;

import com.k9lil.core.LilCore;
import com.k9lil.core.utils.ColorUtil;
import com.k9lil.profile.permissions.Rank;
import com.k9lil.profile.permissions.RankManager;
import com.k9lil.profile.player.*;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

public class RankAdminCommand implements CommandExecutor {

    private final LilCore plugin;
    private final ProfileManager profileManager;
    private final RankManager rankManager;
    private final String rankId;

    public RankAdminCommand(LilCore plugin, String rankId) {
        this.plugin = plugin;
        this.profileManager = plugin.getProfileManager();
        this.rankManager = plugin.getRankManager();
        this.rankId = rankId;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Player player = (Player) sender;

        if (!profileManager.hasRank(player, rankId)) {
            player.sendMessage(ColorUtil.format("&cYou must be " + rankId + " or higher to use this command."));
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(ColorUtil.format("&cUsage: /rank-admin <set|promote> <player> [rank]"));
            return true;
        }

        String sub = args[0].toLowerCase();
        String targetName = args[1];
        Player target = Bukkit.getPlayerExact(targetName);
        if (target == null) {
            sender.sendMessage(ColorUtil.format("&cPlayer not found or not online."));
            return true;
        }

        PlayerProfile profile = profileManager.getActiveProfile(target.getUniqueId());
        if (profile == null) {
            sender.sendMessage(ColorUtil.format("&cPlayer profile not loaded."));
            return true;
        }

        switch (sub) {
            case "set" -> {
                if (args.length < 3) {
                    sender.sendMessage(ColorUtil.format("&cUsage: /rank-admin set <player> <rank>"));
                    return true;
                }
                Rank rank = rankManager.getRank(args[2]);
                if (rank == null) {
                    sender.sendMessage(ColorUtil.format("&cRank not found."));
                    return true;
                }

                Rank old = profile.getRank();
                profile.setRank(rank);
                if (!old.equals(profile.getRank())) {
                    sender.sendMessage(ColorUtil.format("&aSet rank of &e" + target.getName() + "&a to &r" + rank.getPrefix()));
                } else {
                    sender.sendMessage(ColorUtil.format("&eNo change made. Possibly blocked by category mismatch."));
                }
            }
            case "promote" -> {
                Rank current = profile.getRank();
                Rank promoted = rankManager.getNextRankInCategory(current);
                if (promoted != null && !promoted.equals(current)) {
                    profile.setRank(promoted);
                    sender.sendMessage(ColorUtil.format("&aPromoted &e" + target.getName() + "&a to &r" + promoted.getPrefix()));
                } else {
                    sender.sendMessage(ColorUtil.format("&eNo higher rank available in this category."));
                }
            }
            default -> sender.sendMessage(ColorUtil.format("&cUnknown sub-command. Use <set|promote>."));
        }
        return true;
    }
}
