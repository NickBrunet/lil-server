package com.k9lil.core.listeners;

import com.k9lil.core.LilCore;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InteractionListener implements Listener {

    private final LilCore lilCore;

    private final String mainWorldName;
    private final String mapWorldName;

    private final List<Material> blacklistedBlocks = new ArrayList<>();

    public InteractionListener(LilCore lilCore) {
        this.lilCore = lilCore;
        this.mainWorldName = lilCore.getMainWorldName();
        this.mapWorldName = lilCore.getMapWorldName();

        blacklistedBlocks.add(Material.WHITE_CONCRETE);
        blacklistedBlocks.add(Material.CYAN_CONCRETE);
        blacklistedBlocks.add(Material.CYAN_STAINED_GLASS);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        Block block = event.getClickedBlock();

        if (block == null) return;

        String worldName = event.getClickedBlock().getWorld().getName();

        if (worldName.equalsIgnoreCase(mainWorldName)) {
            event.setCancelled(true);
            lilCore.sendCoreMessage(player, "&7You cannot interact with blocks in the main world!");
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onBlackListedBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();

        if (player.isOp()) return;

        if (blackListedMaterial(block.getBlockData().getMaterial())){
            event.setCancelled(true);
            lilCore.sendCoreMessage(player, "&7You cannot break this block type!");
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) return;
        if (!(event.getDamager() instanceof Player attacker)) return;

        String worldName = attacker.getLocation().getWorld().getName();

        if (worldName.equalsIgnoreCase(mainWorldName)) {
            event.setCancelled(true);
            lilCore.sendCoreMessage(attacker, "&7You cannot damage players in the main world!");
        }
    }

    public boolean blackListedMaterial(Material material){
        return blacklistedBlocks.contains(material);
    }
}
