package com.k9lil.core.worldgen.map;

import com.k9lil.core.LilCore;
import com.k9lil.core.worldgen.structure.StructureLayer;
import com.k9lil.core.worldgen.structure.StructurePlacer;
import com.k9lil.core.worldgen.structure.StructurePool;
import com.k9lil.core.worldgen.structure.StructureStack;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class MapManager {

    private final LilCore lilCore;
    private final MapStorage mapStorage;
    private MapGenerator mapGenerator;
    private List<StructureStack> structures;
    private List<Location> safeLocations;
    private final int structureSize;

    private final String mapWorldName;


    public MapManager(LilCore lilCore) {
        this.lilCore = lilCore;
        this.mapStorage = new MapStorage(lilCore);
        this.mapWorldName = lilCore.getMapWorldName();
        this.structureSize = lilCore.getConfig().getInt("worldgen.structure-size");
        this.structures = mapStorage.getLoadedStructures(); // Load existing map data if present
        this.safeLocations = computeSafeLocations(); // Precompute safe locations
    }

    public void generateMap(Player player, World world, int startY, int gridSize, int layers, double power, double tolerance, int structureSize, int spacing) {
        long startTime = System.currentTimeMillis();

        if (mapGenerator != null) {
            lilCore.sendCoreMessage(player, "&7You must first &cremove &7the current map.");
            return;
        }

        Bukkit.getScheduler().runTaskAsynchronously(lilCore, () -> {
            mapGenerator = new MapGenerator(gridSize, layers, power, tolerance, structureSize, spacing);
            structures = mapGenerator.generate(world, startY);
            mapStorage.saveStructures(structures); // Save the newly generated map
            setWorldBorder(world, structureSize, spacing, gridSize);

            new BukkitRunnable() {
                int index = 0;
                final int total = structures.size();
                final StructurePlacer placer = new StructurePlacer(lilCore, true);

                @Override
                public void run() {
                    if (index >= total) {
                        long endTime = System.currentTimeMillis();
                        lilCore.sendCoreMessage(player, "§a✔ &7Map &ageneration &7complete. §a" + total + " &7structures placed in §a" + (endTime - startTime) / 1000 + "s.");
                        safeLocations = computeSafeLocations(); // Recompute safe spots after placement
                        cancel();
                        return;
                    }
                    placer.placeStructure(structures.get(index++));
                }
            }.runTaskTimer(lilCore, 0L, 1L);
        });
    }

    public void removeMap(Player player) {
        long startTime = System.currentTimeMillis();

        if (structures == null || structures.isEmpty()) {
            lilCore.sendCoreMessage(player, "&cNo map structures to remove.");
            return;
        }

        Bukkit.getScheduler().runTaskAsynchronously(lilCore, () -> {
            new BukkitRunnable() {
                int index = 0;
                final int total = structures.size();
                final StructurePlacer placer = new StructurePlacer(lilCore, false);

                @Override
                public void run() {
                    if (index >= total) {
                        long endTime = System.currentTimeMillis();
                        lilCore.sendCoreMessage(player, "§c✔ &7Map &cremoval &7complete. §c" + total + " &7structures removed in §c" + (endTime - startTime) / 1000 + "s.");
                        mapStorage.deleteMap(); // Delete the saved map file
                        structures = Collections.emptyList();
                        safeLocations = Collections.emptyList();
                        mapGenerator = null;
                        cancel();
                        return;
                    }
                    StructureStack structure = structures.get(index++);
                    for (StructureLayer layer : structure.getLayers()) {
                        layer.setEmpty();
                    }
                    placer.placeStructure(structure);
                }
            }.runTaskTimer(lilCore, 0L, 1L);
        });
    }

    public void teleportPlayerToMainMap(Player player) {
        if (safeLocations.isEmpty()) {
            lilCore.sendCoreMessage(player, "&cNo safe teleport locations found.");
            return;
        }

        Location base = safeLocations.get(ThreadLocalRandom.current().nextInt(safeLocations.size()));
        Location offsetLoc = base.clone().add(
                (structureSize / 2.0) + 1,
                0,
                (structureSize / 2.0) + 1
        );

        player.teleport(offsetLoc);
    }

    public void teleportPlayerToMainWorld(Player player) {
        player.teleport(lilCore.getMainWorldSpawn());
    }

    private List<Location> computeSafeLocations() {
        return structures.stream()
                .filter(stack -> {
                    List<StructureLayer> layers = stack.getLayers();
                    return !layers.isEmpty() && StructurePool.getPathStructure().equals(layers.get(0).getStructureId());
                })
                .map(StructureStack::getLocation)
                .collect(Collectors.toList());
    }

    public List<StructureStack> getStructures() {
        return structures;
    }

    public boolean isActive() {
        return structures.isEmpty();
    }

    public boolean isPlayerInMap(Player player) {
        return player.getWorld().getName().equalsIgnoreCase(mapWorldName);
    }

    public World getMapWorld() {
        return Bukkit.getWorld(mapWorldName);
    }

    public void setWorldBorder(World world, int structureSize, int spacing, int gridSize) {
        // Ensure this runs on the main thread
        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getScheduler().runTask(lilCore, () -> setWorldBorder(world, structureSize, spacing, gridSize));
            return;
        }

        int blockSize = gridSize * (structureSize + spacing) + 1;

        // Center the world border in the middle of the map
        double centerX = blockSize / 2.0;
        double centerZ = blockSize / 2.0;

        world.getWorldBorder().setCenter(centerX, centerZ);
        world.getWorldBorder().setSize(blockSize);
    }

    public String getMapWorldName(){ return mapWorldName; }
}
