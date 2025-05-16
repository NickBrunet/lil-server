package com.k9lil.core.commands.info;

import com.k9lil.profile.player.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class StatsCommand implements CommandExecutor {

    private final ProfileManager profileManager;

    public StatsCommand(ProfileManager profileManager) {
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

        player.sendMessage("§8§m----------------------------");
        player.sendMessage("§b§l  Player Stats");
        player.sendMessage("§8§m----------------------------");
        player.sendMessage("§6☠ Souls: §b" + profile.getSouls());
        player.sendMessage("§6⛃ Coins: §e" + profile.getCoins());
        player.sendMessage("§cKills: §f" + profile.getKills());
        player.sendMessage("§cDeaths: §f" + profile.getDeaths());
        player.sendMessage("§aGenerators Placed: §f" + profile.getPlacedGenerators());
        player.sendMessage("§8§m----------------------------");

        return true;
    }
}
