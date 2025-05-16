package com.k9lil.generators.commands;

import com.k9lil.generators.generators.GeneratorManager;
import com.k9lil.generators.generators.GeneratorProfile;
import com.k9lil.generators.generators.GeneratorTier;
import com.k9lil.generators.utils.GeneratorInitializer;
import com.k9lil.profile.player.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class GenStatusCommand implements CommandExecutor {

    private final GeneratorManager generatorManager;
    private final GeneratorInitializer generatorInitializer;
    private final ProfileManager profileManager;

    public GenStatusCommand(GeneratorManager generatorManager, GeneratorInitializer generatorInitializer, ProfileManager profileManager) {
        this.generatorManager = generatorManager;
        this.generatorInitializer = generatorInitializer;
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
            player.sendMessage("§cNo active profile found.");
            return true;
        }

        List<GeneratorProfile> generators = generatorManager.getGeneratorsByProfile(profile);
        if (generators.isEmpty()) {
            player.sendMessage("§eYou have no generators.");
            return true;
        }

        player.sendMessage("§b== Generator Status ==");
        long currentTime = System.currentTimeMillis();

        for (GeneratorProfile gen : generators) {
            GeneratorTier tier = generatorInitializer.getTierData().get(gen.getTier());
            if (tier == null) continue;

            long intervalTicks = tier.getTickInterval();
            long intervalMillis = intervalTicks * 50L;
            long nextGen = gen.getLastGenerationTime() + intervalMillis;
            long remainingSeconds = Math.max(0, nextGen - currentTime) / 1000;

            String loc = gen.getLocation().getBlockX() + "," +
                    gen.getLocation().getBlockY() + "," +
                    gen.getLocation().getBlockZ() +
                    " §7(" + gen.getLocation().getWorld().getName() + ")";

            player.sendMessage("§7- Tier §b" + gen.getTier()
                    + " §8| §e" + tier.getCoinOutput() + "c/" + (intervalTicks / 20) + "s (" + intervalTicks + "t)"
                    + " §8| §7Next in §a" + remainingSeconds + "s"
                    + " §8| §7At: §f" + loc);
        }

        return true;
    }
}
