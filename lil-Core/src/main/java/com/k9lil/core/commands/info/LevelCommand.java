package com.k9lil.core.commands.info;

import com.k9lil.profile.utils.LevelingFormula;
import com.k9lil.profile.player.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class LevelCommand implements CommandExecutor {

    private final ProfileManager profileManager;

    public LevelCommand(ProfileManager profileManager) {
        this.profileManager = profileManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cThis command can only be run by a player.");
            return true;
        }

        PlayerProfile profile = profileManager.getActiveProfile(player.getUniqueId());

        if (profile == null) {
            player.sendMessage("§cNo profile is loaded.");
            return true;
        }

        int level = profile.getLevel();
        int xp = profile.getCurrentXP();
        int xpNeeded = LevelingFormula.getXPForLevel(level);
        int totalXP = profile.getTotalXP();

        player.sendMessage("§7=====[ §6Level Info §7]=====");
        player.sendMessage("§eLevel: §a" + level);
        player.sendMessage("§eXP: §a" + xp + "§7 / §a" + xpNeeded);
        player.sendMessage("§eTotal XP Earned: §a" + totalXP);
        player.sendMessage("§7======================");

        return true;
    }
}
