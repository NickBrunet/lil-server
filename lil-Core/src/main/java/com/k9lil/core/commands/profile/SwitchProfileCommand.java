package com.k9lil.core.commands.profile;

import com.k9lil.profile.player.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SwitchProfileCommand implements CommandExecutor {

    private final ProfileManager profileManager;

    public SwitchProfileCommand(ProfileManager profileManager) {
        this.profileManager = profileManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            sender.sendMessage("§cUsage: /switchprofile <profileId>");
            return true;
        }
        Player player = (Player) sender;
        String profileId = args[0];

        profileManager.switchProfile(player, profileId);

        return true;
    }
}
