package com.k9lil.core.commands.info;

import com.k9lil.profile.player.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class ProfilesCommand implements CommandExecutor {

    private final ProfileManager profileManager;

    public ProfilesCommand(ProfileManager profileManager) {
        this.profileManager = profileManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }

        List<String> profileIds = profileManager.getProfileIds(player.getUniqueId());

        player.sendMessage("§8§m----------------------------");
        player.sendMessage("§b§l  Player Profile ID's");
        player.sendMessage("§8§m----------------------------");
        int count = 0;
        for (String profileId : profileIds){
            count++;
            player.sendMessage("§e" + count + ". §6" + profileId);
        }
        player.sendMessage("§8§m----------------------------");

        return true;
    }
}
