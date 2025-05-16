package com.k9lil.generators.generators;

import com.k9lil.profile.player.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class GeneratorManager {

    // == ATTRIBUTES ==
    private final Map<String, GeneratorProfile> generatorsById = new HashMap<>();
    private final Map<Location, String> locationIndex = new HashMap<>();
    private BukkitTask tickTask;

    // == REGISTER GENERATOR ==
    public void registerGenerator(GeneratorProfile generator) {
        generatorsById.put(generator.getGeneratorId(), generator);
        locationIndex.put(generator.getLocation(), generator.getGeneratorId());
        updatePlacedGenerators(generator.getOwnerProfile());
    }

    // == UNREGISTER BY ID ==
    public void removeGenerator(String generatorId) {
        GeneratorProfile removed = generatorsById.remove(generatorId);
        if (removed != null) {
            locationIndex.remove(removed.getLocation());
            updatePlacedGenerators(removed.getOwnerProfile());
        }
    }

    // == UNREGISTER BY LOCATION ==
    public void removeGenerator(Location location) {
        String id = locationIndex.remove(location);
        if (id != null) {
            GeneratorProfile removed = generatorsById.remove(id);
            updatePlacedGenerators(removed.getOwnerProfile());
        }
    }

    // == GET BY ID ==
    public GeneratorProfile getById(String generatorId) {
        return generatorsById.get(generatorId);
    }

    // == GET BY LOCATION ==
    public GeneratorProfile getByLocation(Location location) {
        String id = locationIndex.get(location);
        return id != null ? generatorsById.get(id) : null;
    }

    // == GET ALL BY PROFILE ==
    public List<GeneratorProfile> getGeneratorsByProfile(PlayerProfile profile) {
        List<GeneratorProfile> result = new ArrayList<>();
        UUID uuid = profile.getUuid();
        String profileId = profile.getProfileId();

        for (GeneratorProfile gen : generatorsById.values()) {
            if (gen.getOwnerUUID().equals(uuid) && gen.getProfileId().equalsIgnoreCase(profileId)) {
                result.add(gen);
            }
        }
        return result;
    }

    // == RELINK PROFILE TO GENERATORS ON REJOIN ==
    public void relinkGeneratorsFor(PlayerProfile profile) {
        UUID uuid = profile.getUuid();
        String profileId = profile.getProfileId();

        for (GeneratorProfile gen : generatorsById.values()) {
            if (gen.getOwnerUUID().equals(uuid) &&
                    gen.getProfileId().equalsIgnoreCase(profileId)) {
                gen.linkOwnerProfile(profile);
            }
        }

        updatePlacedGenerators(profile);
    }




    // == GET ALL GENERATORS ==
    public Collection<GeneratorProfile> getAllGenerators() {
        return generatorsById.values();
    }

    // == VALIDATE CURRENTLY TRACKED GENERATORS ==
    public void validateAllGenerators(Map<Integer, GeneratorTier> tierData, List<String> allowedWorlds) {
        int removed = 0;

        for (GeneratorProfile generator : new ArrayList<>(generatorsById.values())) {
            Location loc = generator.getLocation();

            if (!allowedWorlds.contains(loc.getWorld().getName())) {
                removeGenerator(generator.getGeneratorId());
                removed++;
                continue;
            }

            GeneratorTier tier = tierData.get(generator.getTier());
            Material expected = tier != null ? tier.getBlockMaterial() : null;
            Material actual = loc.getBlock().getType();

            if (expected == null || actual != expected) {
                removeGenerator(generator.getGeneratorId());
                removed++;
            }
        }

        if (removed > 0) {
            Bukkit.getLogger().warning("[GeneratorManager] Removed " + removed + " invalid generators (world or block mismatch).");
        }
    }

    // == UPDATE PROFILE PLACED GENERATOR COUNT ==
    public void updatePlacedGenerators(PlayerProfile profile){
        profile.setPlacedGenerators((getGeneratorsByProfile(profile)).size());
    }


    // == START GENERATOR LOOP ==
    public void startGeneratorLoop(Plugin plugin, Map<Integer, GeneratorTier> tierData) {
        if (tickTask != null && !tickTask.isCancelled()) {
            tickTask.cancel();
        }

        tickTask = new BukkitRunnable() {
            @Override
            public void run() {
                long now = System.currentTimeMillis();

                for (GeneratorProfile generator : getAllGenerators()) {
                    int tier = generator.getTier();
                    GeneratorTier tierInfo = tierData.get(tier);
                    if (tierInfo == null) continue;

                    long interval = tierInfo.getTickInterval() * 50;

                    if (now - generator.getLastGenerationTime() >= interval) {
                        PlayerProfile owner = generator.getOwnerProfile();
                        if (!owner.isStaff()) {
                            int amount = tierInfo.getCoinOutput();
                            owner.addCoins(amount);
                            generator.addGeneratedCoins(amount);
                        }
                        generator.setLastGenerationTime(now);
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    // == STOP LOOP ==
    public void stopGeneratorLoop() {
        if (tickTask != null && !tickTask.isCancelled()) {
            tickTask.cancel();
            tickTask = null;
        }
    }

}
