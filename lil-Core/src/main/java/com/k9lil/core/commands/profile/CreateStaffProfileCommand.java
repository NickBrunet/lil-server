package com.k9lil.core.commands.profile;

import com.k9lil.profile.player.*;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.UUID;

public class CreateStaffProfileCommand implements CommandExecutor {

    private final ProfileManager profileManager;

    public CreateStaffProfileCommand(ProfileManager profileManager) {
        this.profileManager = profileManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.getName().equalsIgnoreCase("console")) {
            sender.sendMessage("§cThis command can only be run from the console.");
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage("§cUsage: /createstaffprofile <playerName>");
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        if (target == null || target.getUniqueId() == null) {
            sender.sendMessage("§cPlayer not found.");
            return true;
        }

        UUID uuid = target.getUniqueId();
        profileManager.createStaffProfile(uuid);

        return true;
    }
}
