package com.k9lil.core.worldgen.map;

import com.k9lil.core.worldgen.structure.StructureLayer;
import com.k9lil.core.worldgen.structure.StructurePool;
import com.k9lil.core.worldgen.structure.StructureStack;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MapGenerator {

    private final int worldSize;     // Number of structures per row/col (e.g. 5x5)
    private final int maxHeight;
    private final double power;
    private final double tolerance;

    private final int structureSize;
    private final int spacing;

    private final int gridSize; // Total size in blocks for noise map
    private final MapNoise mapNoise;
    private final int[][] pathMap;

    private final Random random = new Random();

    public MapGenerator(int worldSize, int maxHeight, double power, double tolerance, int structureSize, int spacing) {
        this.worldSize = worldSize;
        this.maxHeight = maxHeight;
        this.power = power;
        this.tolerance = tolerance;
        this.structureSize = structureSize;
        this.spacing = spacing;

        this.gridSize = (structureSize * worldSize); // base noise area size
        this.mapNoise = new MapNoise(gridSize, 30, power, tolerance);
        this.pathMap = mapNoise.getMap();
    }

    public List<StructureStack> generate(World world, int startY) {
        List<StructureStack> result = new ArrayList<>();

        for (int gx = 0; gx < worldSize; gx++) {
            for (int gz = 0; gz < worldSize; gz++) {
                int x = gx * (structureSize + spacing);
                int z = gz * (structureSize + spacing);

                // Safety bounds check (needed if spacing is negative)
                if (x < 0 || x >= gridSize || z < 0 || z >= gridSize) continue;

                List<StructureLayer> layers = new ArrayList<>();

                if (pathMap[x][z] == 1) {
                    // === Generate a single flat path tile ===
                    layers.add(new StructureLayer(StructurePool.getPathStructure(), 0)); // You can randomize rotation if you want
                } else {
                    // === Generate tower layers ===
                    String baseId = StructurePool.getRandomStructure();
                    int baseRot = StructurePool.getRandomRotation();
                    layers.add(new StructureLayer(baseId, baseRot));

                    String prevId = baseId;
                    for (int y = 1; y < maxHeight; y++) {
                        if (random.nextDouble() <= 0.7 && !StructurePool.isTop(prevId)) {
                            String nextId = StructurePool.getRandomStructure();
                            int nextRot = StructurePool.getRandomRotation();

                            boolean isLast = (y == maxHeight - 1);
                            if (!isLast || !StructurePool.isNotAllowedOnTop(nextId)) {
                                layers.add(new StructureLayer(nextId, nextRot));
                                prevId = nextId;
                            }
                        } else break;
                    }
                }


                Location baseLocation = new Location(world, x, startY, z);
                result.add(new StructureStack(baseLocation, layers));
            }
        }

        return result;
    }
}
