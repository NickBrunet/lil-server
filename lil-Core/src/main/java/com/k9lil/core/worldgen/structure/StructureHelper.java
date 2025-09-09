package com.k9lil.core.worldgen.structure;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardReader;
import com.sk89q.worldedit.function.mask.BlockTypeMask;
import com.sk89q.worldedit.function.operation.ForwardExtentCopy;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.math.transform.AffineTransform;
import com.sk89q.worldedit.math.transform.Transform;
import com.sk89q.worldedit.world.World;
import com.sk89q.worldedit.world.block.BlockTypes;
import org.bukkit.Bukkit;
import org.bukkit.Location;

import java.io.File;
import java.io.FileInputStream;

public class StructureHelper {

    public static void tryPasteNBTStructure(org.bukkit.World bukkitWorld, Location loc, String id, int rotationDegrees, boolean masked) {
        try {
            File file = new File(bukkitWorld.getWorldFolder(), "map_structures/" + id + ".schem");
            if (!file.exists()) {
                Bukkit.getLogger().warning("❌ Structure file not found: " + file.getPath());
                return;
            }

            ClipboardFormat format = ClipboardFormats.findByFile(file);
            if (format == null) {
                Bukkit.getLogger().warning("❌ Unknown structure format for: " + file.getName());
                return;
            }

            try (ClipboardReader reader = format.getReader(new FileInputStream(file))) {
                Clipboard clipboard = reader.read();

                // Calculate rotation center
                BlockVector3 size = clipboard.getMaximumPoint().subtract(clipboard.getMinimumPoint()).add(BlockVector3.ONE);
                BlockVector3 halfSize = size.divide(2);
                BlockVector3 center = clipboard.getMinimumPoint().add(halfSize);

                BlockVector3 pasteLoc = BlockVector3.at(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ()).add(halfSize);


                World weWorld = BukkitAdapter.adapt(bukkitWorld);

                AffineTransform transform = new AffineTransform();
                if (rotationDegrees != 0) {
                    transform = transform.rotateY(rotationDegrees);
                }
                Transform finalTransform = transform;

                try (EditSession session = WorldEdit.getInstance().newEditSession(weWorld)) {

                    if (masked) {
                        session.setMask(new BlockTypeMask(session, BlockTypes.AIR));
                    }

                    ForwardExtentCopy copy = new ForwardExtentCopy(
                            clipboard,
                            clipboard.getRegion(),
                            center, // rotation pivot
                            session,
                            pasteLoc
                    );

                    copy.setTransform(finalTransform);
                    copy.setCopyingEntities(true);
                    copy.setRemovingEntities(false);

                    Operations.complete(copy);

                    Bukkit.getLogger().info("✅ Pasted structure: " + id + " at " + pasteLoc + " (rot " + rotationDegrees + "°)");
                }
            }
        } catch (Exception e) {
            Bukkit.getLogger().severe("❌ Failed to paste structure via WorldEdit: " + id);
            e.printStackTrace();
        }
    }
}
