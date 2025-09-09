package com.k9lil.generators.listeners;

import com.k9lil.core.items.CustomItemManager;
import com.k9lil.core.items.models.GeneratorItem;
import com.k9lil.generators.LilGenerator;
import com.k9lil.generators.managers.GeneratorManager;
import com.k9lil.generators.managers.GeneratorSessionManager;
import com.k9lil.generators.models.Generator;
import com.k9lil.generators.models.GeneratorSession;
import com.k9lil.profile.player.PlayerProfile;
import com.k9lil.profile.player.ProfileManager;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Optional;
import java.util.UUID;

public class GeneratorListener implements Listener {

    private final LilGenerator plugin;
    private final GeneratorManager generatorManager;
    private final GeneratorSessionManager  generatorSessionManager;
    private final ProfileManager profileManager;
    private final CustomItemManager customItemManager;

    public GeneratorListener(LilGenerator plugin) {
        this.plugin = plugin;
        this.generatorManager = plugin.getGeneratorManager();
        this.generatorSessionManager = plugin.getGeneratorSessionManager();
        this.profileManager = plugin.getProfileManager();
        this.customItemManager = plugin.getCustomItemManager();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    // Only handle if no other plugin cancelled this event
    public void onBlockPlace(BlockPlaceEvent event) {
        // Data
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        ItemStack item = event.getItemInHand();
        Location location = event.getBlockPlaced().getLocation();
        PlayerProfile profile = profileManager.getActiveProfile(uuid);

        if (!(customItemManager.getItem(item) instanceof GeneratorItem generatorItem)) return;


        // Data continued
        String itemId = generatorItem.getId();
        String profileId = profileManager.getActiveProfile(uuid).getProfileId();

        Generator generator = new Generator(location, itemId, uuid, profileId, event.getBlockPlaced().getType());
        GeneratorSession session = generatorSessionManager.getSession(profileId);
        int maxGenerators = profile.getMaxGenerators();

        // Ensure player has not reached max generator count
        if (session.getGenerators().size() < maxGenerators){
            // Register generator data from system
            generatorSessionManager.addGenerator(session, generator);

            plugin.sendGeneratorMessage(player, "&7you have placed a " + item.getItemMeta().getDisplayName());
        } else{
            // Prevent placing more generators than max
            event.setCancelled(true);

            plugin.sendGeneratorMessage(player, "&7you have reached the maximum generator count of &b" + maxGenerators);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    // Only handle if no other plugin cancelled this event
    public void onBlockBreak(BlockBreakEvent event) {
        // Data
        Location location = event.getBlock().getLocation();
        World world = event.getBlock().getWorld();
        Player player = event.getPlayer();
        PlayerProfile profile = profileManager.getActiveProfile(player.getUniqueId());
        GeneratorSession session = generatorSessionManager.getSession(profile.getProfileId());
        Optional<Generator> generator = generatorManager.getGeneratorAt(location);

        if (generator.isPresent()) {

            String itemId = generator.get().getCustomItemId();

            ItemStack drop = customItemManager.getItem(itemId).createItem(null);
            world.dropItemNaturally(location, drop);

            generatorSessionManager.removeGenerator(session, generator.get());

            plugin.sendGeneratorMessage(player, "&7you have broken a " + drop.getItemMeta().getDisplayName());
        }
    }


}
