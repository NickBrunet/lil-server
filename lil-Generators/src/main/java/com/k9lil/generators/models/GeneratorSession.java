package com.k9lil.generators.models;

import com.k9lil.core.items.CustomItemManager;
import com.k9lil.core.items.models.GeneratorItem;
import com.k9lil.core.items.template.CustomItem;
import com.k9lil.generators.LilGenerator;
import com.k9lil.profile.player.PlayerProfile;
import com.k9lil.profile.player.ProfileManager;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class GeneratorSession {

    private final LilGenerator plugin;
    private CustomItemManager customItemManager;
    private ProfileManager profileManager;

    private final UUID playerUUID;
    private final String profileId;
    private final List<Generator> generators;
    private int currentProduction;

    private BukkitTask productionTask;
    private int productionTime;

    public GeneratorSession(UUID playerUUID, String profileId) {
        this.playerUUID = playerUUID;
        this.profileId = profileId;
        this.generators = new ArrayList<>();
        this.currentProduction = 0;

        this.plugin = LilGenerator.getLilGenerator();
        this.profileManager = plugin.getProfileManager();
        this.customItemManager = plugin.getCustomItemManager();
        this.productionTime = plugin.getProductionTime();
    }

    public UUID getPlayerUUID() {
        return playerUUID;
    }

    public String getProfileId() {
        return profileId;
    }

    public int getCurrentProduction() { return currentProduction; }

    public void setCurrentProduction(int amount) {
        this.currentProduction = amount;
    }

    public List<Generator> getGenerators() {
        return generators;
    }

    public void addGenerator(Generator generator) {
        generators.add(generator);
    }

    public void removeGenerator(Generator generator) {
        generators.remove(generator);
    }

    public void recalculateProduction() {
        int total = 0;
        for (Generator gen : getGenerators()) {
            CustomItem item = customItemManager.getItem(gen.getCustomItemId());
            if (item instanceof GeneratorItem generatorItem) {
                total += generatorItem.getProduction();
            }
        }
        setCurrentProduction(total);
        startProduction();
    }

    public void startProduction() {
        stopProduction(); // ensure old task is cancelled

        productionTask = new BukkitRunnable() {
            @Override
            public void run() {
                PlayerProfile profile = profileManager.getActiveProfile(playerUUID);
                Player player = profile.getPlayer();
                if (profile == null || !profile.getProfileId().equals(profileId)) {
                    cancel();
                    return;
                }

                int amount = getCurrentProduction();
                profile.addCoins(amount);
                if (!(amount > 0)) return;
                plugin.sendActionBar(player, "&e+" + amount + " coins&7 from &bgenerators.");
            }
        }.runTaskTimer(plugin, productionTime * 20L, productionTime * 20L); // every 5 seconds (100 ticks)
    }

    public void stopProduction() {
        if (productionTask != null) {
            productionTask.cancel();
            productionTask = null;
        }
    }


}
