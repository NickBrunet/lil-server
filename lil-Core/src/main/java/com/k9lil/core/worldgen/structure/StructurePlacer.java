package com.k9lil.core.worldgen.structure;

import com.k9lil.core.LilCore;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public class StructurePlacer {

    private final LilCore lilCore;
    private final int structureSize;
    private final int spacing;
    private final boolean masked;

    public StructurePlacer(LilCore lilCore, boolean masked) {
        this.lilCore = lilCore;
        this.structureSize = lilCore.getConfig().getInt("world-map.structure-size", 11);
        this.spacing = lilCore.getConfig().getInt("world-map.spacing", 0);
        this.masked = masked;
    }

    public void placeStructure(StructureStack structure) {
        Location base = structure.getLocation();
        World world = base.getWorld();
        if (world == null) {
            lilCore.getLogger().severe("❌ Failed to paste structure: world not found for location " + base);
            return;
        }

        for (int i = 0; i < structure.getLayers().size(); i++) {
            StructureLayer layer = structure.getLayers().get(i);
            Location layerLoc = base.clone().add(0, i * (structureSize + spacing), 0);
            placeLayer(world, layerLoc, layer);
        }
    }

    private void placeLayer(World world, Location loc, StructureLayer layer) {
        Bukkit.getScheduler().runTask(lilCore, () -> {
            StructureHelper.tryPasteNBTStructure(
                    world,
                    loc,
                    layer.getStructureId(),
                    layer.getRotation(),
                    masked
            );
        });
    }
}
