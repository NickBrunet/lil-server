package com.k9lil.generators.listeners;

import com.k9lil.generators.generators.*;
import com.k9lil.generators.items.GeneratorItemFactory;
import com.k9lil.generators.utils.GeneratorInitializer;
import com.k9lil.profile.player.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public class GeneratorPlaceListener implements Listener {

    private final GeneratorItemFactory itemFactory;
    private final GeneratorManager generatorManager;
    private final ProfileManager profileManager;
    private final GeneratorInitializer generatorInitializer;
    private final JavaPlugin plugin;

    public GeneratorPlaceListener(JavaPlugin plugin, GeneratorItemFactory itemFactory,
                                  GeneratorManager generatorManager,
                                  ProfileManager profileManager,
                                  GeneratorInitializer generatorInitializer) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
        this.generatorManager = generatorManager;
        this.profileManager = profileManager;
        this.generatorInitializer = generatorInitializer;
    }


    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        PlayerProfile profile = profileManager.getActiveProfile(player.getUniqueId());
        ItemStack item = event.getItemInHand();

        if (!itemFactory.isGeneratorItem(item)) return;

        // Check generator limit
        int activeCount = generatorManager.getGeneratorsByProfile(profile).size();
        if (activeCount >= profile.getMaxGenerators()) {
            player.sendMessage("§cYou have reached the max number of generators: §e" + profile.getMaxGenerators());
            event.setCancelled(true);
            return;
        }

        // Restrict by allowed worlds
        String worldName = event.getBlockPlaced().getWorld().getName();
        if (!generatorInitializer.getAllowedWorlds().contains(worldName)) {
            player.sendMessage("§cYou cannot place a generator in this world.");
            event.setCancelled(true);
            return;
        }

        // Validate profile
        if (profile == null || profile.isStaff()) {
            player.sendMessage("§cYou must have a non-staff profile active to place a generator.");
            event.setCancelled(true);
            return;
        }

        int tier = itemFactory.getGeneratorTier(item);
        String genId = UUID.randomUUID().toString().substring(0, 8);

        GeneratorProfile generator = new GeneratorProfile(genId, profile, event.getBlockPlaced().getLocation(), tier);
        generatorManager.registerGenerator(generator);

        player.sendMessage("§aGenerator placed and registered! §7(ID: " + genId + ")");
    }

}
