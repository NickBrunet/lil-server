package com.k9lil.generators.commands;

import com.k9lil.generators.items.GeneratorItemFactory;
import com.k9lil.generators.utils.GeneratorInitializer;
import com.k9lil.generators.generators.GeneratorTier;
import com.k9lil.profile.player.*;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GiveGeneratorCommand implements CommandExecutor {

    private final GeneratorInitializer generatorInitializer;
    private final GeneratorItemFactory generatorItemFactory;
    private final ProfileManager profileManager;

    public GiveGeneratorCommand(GeneratorInitializer initializer, GeneratorItemFactory itemFactory, ProfileManager profileManager) {
        this.generatorInitializer = initializer;
        this.generatorItemFactory = itemFactory;
        this.profileManager = profileManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        PlayerProfile staffProfile = profileManager.validateStaffSender(sender);
        if (staffProfile == null) {
            sender.sendMessage("§cOnly staff profiles can use this command.");
            return true;
        }
        Player player  = staffProfile.getPlayer();

        if (args.length != 1) {
            player.sendMessage("§cUsage: /givegen <tier>");
            return true;
        }

        int tier;
        try {
            tier = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            player.sendMessage("§cInvalid tier number.");
            return true;
        }

        GeneratorTier data = generatorInitializer.getTierData().get(tier);
        if (data == null) {
            player.sendMessage("§cTier " + tier + " does not exist.");
            return true;
        }

        Material material = data.getBlockMaterial();
        player.getInventory().addItem(generatorItemFactory.createGeneratorItem(tier, material));
        player.sendMessage("§aGiven Tier " + tier + " Generator.");
        return true;
    }
}
