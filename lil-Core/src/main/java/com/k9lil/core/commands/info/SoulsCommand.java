package com.k9lil.core.commands.info;

import com.k9lil.profile.player.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SoulsCommand implements CommandExecutor {

    private final ProfileManager profileManager;

    public SoulsCommand(ProfileManager profileManager) {
        this.profileManager = profileManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }

        PlayerProfile profile = profileManager.getActiveProfile(player.getUniqueId());
        if (profile == null) {
            player.sendMessage("§cProfile not found.");
            return true;
        }

        int souls = profile.getSouls();
        player.sendMessage("§6☠ Souls: §b" + souls);
        return true;
    }
}
