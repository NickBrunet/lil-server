package com.k9lil.generators.listeners;

import com.k9lil.generators.generators.GeneratorManager;
import com.k9lil.generators.generators.GeneratorProfile;
import com.k9lil.generators.items.GeneratorItemFactory;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.entity.Player;
import org.bukkit.Location;

public class GeneratorBreakListener implements Listener {

    private final GeneratorManager generatorManager;
    private final GeneratorItemFactory itemFactory;

    public GeneratorBreakListener(GeneratorManager generatorManager, GeneratorItemFactory itemFactory) {
        this.generatorManager = generatorManager;
        this.itemFactory = itemFactory;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Location loc = event.getBlock().getLocation();
        GeneratorProfile generator = generatorManager.getByLocation(loc);

        if (generator == null) return; // not a generator

        Player player = event.getPlayer();

        // Remove generator profile
        generatorManager.removeGenerator(generator.getGeneratorId());

        // Refund generator item
        player.getInventory().addItem(itemFactory.createGeneratorItem(
                generator.getTier(), event.getBlock().getType()
        ));

        player.sendMessage("§aGenerator broken and refunded.");
    }
}
