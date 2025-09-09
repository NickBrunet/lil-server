package com.k9lil.core.commands.admin;

import com.k9lil.core.LilCore;
import com.k9lil.profile.utils.LevelingFormula;
import com.k9lil.core.utils.ColorUtil;
import com.k9lil.profile.player.*;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class LevelAdminCommand implements CommandExecutor {

    private final LilCore plugin;
    private final ProfileManager profileManager;
    private final String rankId;

    public LevelAdminCommand(LilCore plugin, String rankId) {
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


        if (args.length != 3 || !args[0].equalsIgnoreCase("set")) {
            sender.sendMessage("§cUsage: /level-admin set <player> <level>");
            return true;
        }

        String playerName = args[1];
        String levelStr = args[2];

        int level;
        try {
            level = Integer.parseInt(levelStr);
        } catch (NumberFormatException e) {
            sender.sendMessage("§cLevel must be a number.");
            return true;
        }

        if (level < 1 || level > LevelingFormula.getMaxLevel()) {
            sender.sendMessage("§cLevel must be between 1 and " + LevelingFormula.getMaxLevel());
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

        profile.setLevel(level);
        profile.setCurrentXP(0); // Optional: clear XP toward next level

        sender.sendMessage("§aSet §b" + playerName + "§a's level to §e" + level);
        return true;
    }
}
