package com.k9lil.generators.commands;

import com.k9lil.generators.generators.GeneratorManager;
import com.k9lil.generators.generators.GeneratorProfile;
import com.k9lil.profile.player.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class DebugGeneratorsCommand implements CommandExecutor {

    private final GeneratorManager generatorManager;
    private final ProfileManager profileManager;

    public DebugGeneratorsCommand(GeneratorManager generatorManager, ProfileManager profileManager) {
        this.generatorManager = generatorManager;
        this.profileManager = profileManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (true) {
            sender.sendMessage("§cThis command is currently disabled.");
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cThis command can only be run by a player.");
            return true;
        }

        PlayerProfile profile = profileManager.getActiveProfile(player.getUniqueId());
        if (profile == null) {
            player.sendMessage("§cNo active profile found.");
            return true;
        }

        List<GeneratorProfile> generators = generatorManager.getGeneratorsByProfile(profile);
        if (generators.isEmpty()) {
            player.sendMessage("§eYou have no generators.");
            return true;
        }

        player.sendMessage("§b== Your Generators ==");
        for (GeneratorProfile gen : generators) {
            String world = gen.getLocation().getWorld().getName();
            int x = gen.getLocation().getBlockX();
            int y = gen.getLocation().getBlockY();
            int z = gen.getLocation().getBlockZ();
            player.sendMessage("§7- ID: §f" + gen.getGeneratorId() + " §8| §7Tier: §b" + gen.getTier() + " §8| §7At: §e" + world + " (" + x + "," + y + "," + z + ")");
        }
        return true;
    }
}
