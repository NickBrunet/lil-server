package com.k9lil.factions.models;

import com.k9lil.core.items.CustomItemManager;
import com.k9lil.core.items.models.DefenseItem;
import com.k9lil.core.items.models.GeneratorItem;
import com.k9lil.core.items.template.CustomItem;
import com.k9lil.factions.LilFactions;
import com.k9lil.factions.managers.ClaimAssistant;
import com.k9lil.factions.managers.DefenseAssistant;
import com.k9lil.factions.managers.FactionManager;
import com.k9lil.factions.managers.RaidAssistant;
import com.k9lil.generators.managers.GeneratorManager;
import com.k9lil.generators.managers.GeneratorSessionManager;
import com.k9lil.generators.models.Generator;
import com.k9lil.generators.models.GeneratorSession;
import com.k9lil.profile.player.PlayerProfile;
import com.k9lil.profile.player.ProfileManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Explosive {

    private final LilFactions plugin;
    private final FactionManager factionManager;
    private final ClaimAssistant claimAssistant;
    private final DefenseAssistant defenseAssistant;
    private final RaidAssistant raidAssistant;
    private final CustomItemManager customItemManager;
    private final GeneratorManager generatorManager;
    private final GeneratorSessionManager generatorSessionManager;
    private final ProfileManager profileManager;

    private final int radius;
    private final int damage;
    private final double recoveryChance;

    public Explosive(int radius, int damage, double recoveryChance) {
        this.radius = radius;
        this.damage = damage;
        this.recoveryChance = recoveryChance;

        this.plugin = LilFactions.getLilFactions();
        this.generatorManager = plugin.getGeneratorManager();
        this.generatorSessionManager = plugin.getGeneratorSessionManager();
        this.profileManager = plugin.getProfileManager();
        this.factionManager = plugin.getFactionManager();
        this.customItemManager = plugin.getCustomItemManager();
        this.claimAssistant = factionManager.getClaimAssistant();
        this.defenseAssistant = factionManager.getDefenseAssistant();
        this.raidAssistant = factionManager.getRaidAssistant();
    }

    public boolean explode(Player player, Location location) {
        List<Block> affected = getNearbyBlocks(location, radius);

        List<Generator> generators = new ArrayList<>();
        List<Defense> defenses = new ArrayList<>();

        PlayerProfile profile = profileManager.getActiveProfile(player.getUniqueId());
        Faction faction = factionManager.getFactionByProfile(profile.getProfileId());
        UUID victimFactionId = raidAssistant.getRaidInvolving(faction.getId()).getVictimFactionId();


        for (Block block : affected) {
            Faction chunkFaction = claimAssistant.getOwner(block.getLocation().getChunk());

            if (chunkFaction == null) continue;
            if (!chunkFaction.getId().equals(victimFactionId)) continue;

            if (generatorManager.getGeneratorAt(block.getLocation()).isPresent()) {
                generators.add(generatorManager.getGeneratorAt(block.getLocation()).get());
            } else if (defenseAssistant.getDefenseAt(block.getLocation()).isPresent()){
                defenses.add(defenseAssistant.getDefenseAt(block.getLocation()).get());
            }
        }

        if (generators.isEmpty() && defenses.isEmpty()) {
            plugin.sendFactionMessage(player, "&7No viable blocks found in this area.");
            return false;
        }

        for (Generator generator : generators) {
            String customItemId = generator.getCustomItemId();
            GeneratorItem generatorItem = (GeneratorItem) customItemManager.getItem(customItemId);
            ItemStack item = generatorItem.createItem(null);
            Block block = generator.getLocation().getBlock();

            block.setType(Material.AIR);

            block.getWorld().dropItemNaturally(block.getLocation(), item);

            if (generatorSessionManager.hasSession(generator.getProfileId())) {
                GeneratorSession session = generatorSessionManager.getSession(generator.getProfileId());
                generatorSessionManager.removeGenerator(session, generator);
            } else {
                generatorManager.removeGenerator(generator.getLocation());
            }
        }

        for (Defense defense : defenses) {
            String customItemId = defense.getCustomItemId();
            DefenseItem defenseItem = (DefenseItem) customItemManager.getItem(customItemId);
            ItemStack item = defenseItem.createItem(null);
            Block block = defense.getLocation().getBlock();

            defense.setCurrentHealth(defense.getCurrentHealth() - damage);
            if (defense.getCurrentHealth() <= 0) {
                if (Math.random() < recoveryChance / 100) {
                    block.getWorld().dropItemNaturally(block.getLocation(), item);
                }

                defenseAssistant.removeDefense(defense.getLocation());

                block.setType(Material.AIR);
            }
        }

        location.getWorld().createExplosion(location, 0F); // Visual-only explosion
        return true;
    }

    private List<Block> getNearbyBlocks(Location center, int radius) {
        List<Block> blocks = new ArrayList<>();
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    Block block = center.clone().add(x, y, z).getBlock();
                    if (block.getType() != Material.AIR) blocks.add(block);
                }
            }
        }
        return blocks;
    }
}

