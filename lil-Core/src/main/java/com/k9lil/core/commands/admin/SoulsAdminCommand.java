package com.k9lil.core.commands.admin;

import com.k9lil.core.LilCore;
import com.k9lil.core.utils.ColorUtil;
import com.k9lil.profile.player.*;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SoulsAdminCommand implements CommandExecutor {

    private final LilCore plugin;
    private final ProfileManager profileManager;
    private final String rankId;

    public SoulsAdminCommand(LilCore plugin, String rankId) {
        this.plugin = plugin;
        this.profileManager = plugin.getProfileManager();
        this.rankId = rankId;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Player player = (Player) sender;

        if (!profileManager.hasRank(player, rankId)) {
            player.sendMessage(ColorUtil.format("&cYou must be " + rankId + " or higher to use this command."));
            return true;
        }

        if (args.length != 3) {
            sender.sendMessage("§cUsage: /souls-admin <add|set|remove> <player> <amount>");
            return true;
        }

        String action = args[0].toLowerCase();
        String playerName = args[1];
        String amountStr = args[2];

        int amount;
        try {
            amount = Integer.parseInt(amountStr);
        } catch (NumberFormatException e) {
            sender.sendMessage("§cAmount must be a number.");
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(playerName);
        if (target == null || !target.hasPlayedBefore()) {
            sender.sendMessage("§cPlayer not found.");
            return true;
        }

        PlayerProfile profile = profileManager.getActiveProfile(target.getUniqueId());
        if (profile == null) {
            sender.sendMessage("§cTarget has no active profile.");
            return true;
        }

        switch (action) {
            case "add" -> {
                profile.addSouls(amount);
                sender.sendMessage("§aAdded §b" + amount + " §asouls to §e" + playerName);
            }
            case "set" -> {
                profile.setSouls(amount);
                sender.sendMessage("§aSet §e" + playerName + "§a's souls to §b" + amount);
            }
            case "remove" -> {
                profile.addSouls(-amount); // assumes clamping
                sender.sendMessage("§aRemoved §b" + amount + " §asouls from §e" + playerName);
            }
            default -> sender.sendMessage("§cInvalid action. Use add, set, or remove.");
        }

        return true;
    }
}
