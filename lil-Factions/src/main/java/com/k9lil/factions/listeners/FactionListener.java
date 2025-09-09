package com.k9lil.factions.listeners;

import com.k9lil.core.items.CustomItemManager;
import com.k9lil.core.items.models.DefenseItem;
import com.k9lil.core.items.models.ExplosiveItem;
import com.k9lil.core.items.models.GeneratorItem;
import com.k9lil.core.items.models.TemporaryItem;
import com.k9lil.core.items.template.CustomItem;
import com.k9lil.factions.managers.ClaimAssistant;
import com.k9lil.factions.managers.DefenseAssistant;
import com.k9lil.factions.managers.RaidAssistant;
import com.k9lil.factions.models.Defense;
import com.k9lil.factions.models.Explosive;
import com.k9lil.factions.models.Faction;
import com.k9lil.factions.models.Raid;
import com.k9lil.factions.managers.FactionManager;
import com.k9lil.factions.LilFactions;
import com.k9lil.factions.events.ChunkEnterEvent;
import com.k9lil.profile.player.PlayerProfile;
import com.k9lil.profile.player.ProfileManager;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FactionListener implements Listener {

    private final LilFactions plugin;
    private final ClaimAssistant claimAssistant;
    private final DefenseAssistant defenseAssistant;
    private final RaidAssistant raidAssistant;
    private final FactionManager factionManager;
    private final ProfileManager profileManager;
    private final CustomItemManager customItemManager;

    public FactionListener(LilFactions plugin) {
        this.plugin = plugin;
        this.profileManager = plugin.getProfileManager();
        this.factionManager = plugin.getFactionManager();
        this.customItemManager = plugin.getCustomItemManager();
        this.claimAssistant = factionManager.getClaimAssistant();
        this.defenseAssistant = factionManager.getDefenseAssistant();
        this.raidAssistant = factionManager.getRaidAssistant();
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        // Data
        ItemStack item = event.getItemInHand();
        Player player = event.getPlayer();
        Chunk chunk =  event.getBlockPlaced().getChunk();
        PlayerProfile profile = profileManager.getActiveProfile(player.getUniqueId());
        Faction faction = factionManager.getFactionByProfile(profile.getProfileId());
        Faction owner = claimAssistant.getOwner(chunk);
        Location location = event.getBlockPlaced().getLocation();
        CustomItem customItem = customItemManager.getItem(item);

        // Check explosive item/if in raid
        if (customItem instanceof ExplosiveItem explosiveItem) {
            Raid raid = raidAssistant.getRaidByAttacker(faction.getId());
            if (raid != null) {
                int damage = explosiveItem.getBaseDamage();
                int radius = explosiveItem.getBaseRadius();

                Explosive explosive = new Explosive(radius, damage, 50);

                if (!explosive.explode(player, location)) { event.setCancelled(true); }
                else { location.getBlock().setType(Material.AIR); }

            } else {
                event.setCancelled(true);
                plugin.sendFactionMessage(player, "&7You can only place &cexplosives&7 while raiding a faction.");
            }
        }

        // isBlocked does not prevent placing in unowned claims
        else if (isBlocked(player, chunk)) {
            // only checks for placing in another factions land
            event.setCancelled(true);
            plugin.sendFactionMessage(event.getPlayer(), "&eYou can only place blocks in your own claimed land.");
        }
        // Check if defense/generator item
        else if (customItem instanceof DefenseItem || customItem instanceof GeneratorItem) {
            // Ensure only defenses/generators can be placed in claimed chunks
            if (faction == null){
                event.setCancelled(true);
                plugin.sendFactionMessage(event.getPlayer(), "&eYou can only place valuable blocks while in a faction.");
            } else if (faction.equals(owner)) {
                if (!(customItem instanceof DefenseItem defenseItem)) { return; }

                if (raidAssistant.getRaidInvolving(faction.getId()) != null) {
                    event.setCancelled(true);
                    plugin.sendFactionMessage(event.getPlayer(), "&eYou cannot place defenses while being raided!");
                    return;
                }

                Defense defense = new Defense(location, defenseItem.getId(), defenseItem.getCurrentHealth(item));
                defenseAssistant.addDefense(faction, defense);
            } else {
                event.setCancelled(true);
                plugin.sendFactionMessage(event.getPlayer(), "&eYou can only place valuable blocks in your own claimed land.");
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        // Data
        Player player = event.getPlayer();
        Location location = event.getBlock().getLocation();
        World world = event.getBlock().getWorld();
        Chunk chunk =  event.getBlock().getChunk();
        Optional<Defense> defense = defenseAssistant.getDefenseAt(location);

        // isBlocked does not prevent breaking in unowned claims
        if (isBlocked(player, chunk)) {
            event.setCancelled(true);
            plugin.sendFactionMessage(event.getPlayer(), "&eYou can only break blocks in your own claimed land.");
        }
        // If not blocked then in unclaimed chunk or owned chunk
        else if (defense.isPresent()) {

            String itemId = defense.get().getCustomItemId();
            int currentHealth = defense.get().getCurrentHealth();
            List<Object> itemData = new ArrayList<>(currentHealth);

            ItemStack drop = customItemManager.getItem(itemId).createItem(itemData);
            world.dropItemNaturally(location, drop);

            defenseAssistant.removeDefense(location);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Block clicked = event.getClickedBlock();
        if (clicked == null) return;

        Material type = clicked.getType();
        if (!type.isInteractable()) return;

        if (isBlocked(event.getPlayer(), clicked.getChunk())) {
            event.setCancelled(true);
            plugin.sendFactionMessage(event.getPlayer(), "&eYou can only interact with blocks in your own claimed land.");
        }
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        if (event.getFrom().getChunk().equals(event.getTo().getChunk())) return;

        ChunkEnterEvent customEvent = new ChunkEnterEvent(event.getPlayer(), event.getFrom().getChunk(), event.getTo().getChunk());
        Bukkit.getPluginManager().callEvent(customEvent);
    }

    @EventHandler
    public void onChunkEnter(ChunkEnterEvent event) {
        Chunk from = event.getFrom();
        Chunk to = event.getTo();

        Faction fromFaction = claimAssistant.getOwner(from);
        Faction toFaction = claimAssistant.getOwner(to);
        Player player = event.getPlayer();
        PlayerProfile profile = profileManager.getActiveProfile(player.getUniqueId());

        if (toFaction != null &&  !toFaction.equals(fromFaction)) {
            if (factionManager.getFactionByProfile(profile.getProfileId()) != toFaction){
                plugin.sendTitle(player, plugin.getFactionPrefix(), "&cEntered &e" + toFaction.getName() + "'s &cclaim.", 2);
            } else {
                plugin.sendTitle(player, plugin.getFactionPrefix(), "&aEntered your faction's claim.", 2);
            }

        } else if (fromFaction != null && toFaction == null) {
            if (factionManager.getFactionByProfile(profile.getProfileId()) != fromFaction){
                plugin.sendTitle(player, plugin.getFactionPrefix(), "&aLeft &e" + fromFaction.getName() + "'s &aclaim.", 2);
            } else {
                plugin.sendTitle(player, plugin.getFactionPrefix(), "&cLeft your faction's claim.", 2);
            }
        }
    }

    private boolean isBlocked(Player player, Chunk chunk) {
        if (player.isOp()) return false;
        Faction owner = claimAssistant.getOwner(chunk);
        if (owner == null) return false;

        PlayerProfile profile = profileManager.getActiveProfile(player.getUniqueId());
        String profileId = profile == null ? "" : profile.getProfileId();

        return !owner.isMember(profileId);
    }

    private boolean isChunkOwner(Player player, Chunk chunk){
        PlayerProfile profile = profileManager.getActiveProfile(player.getUniqueId());
        Faction faction = factionManager.getFactionByProfile(profile.getProfileId());

        if (faction == null) return false;
        return claimAssistant.getOwner(chunk).equals(faction);
    }
}
