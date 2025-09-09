package com.k9lil.core.worldgen.structure;

import com.k9lil.core.LilCore;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.structure.Structure;
import org.bukkit.structure.StructureManager;

import java.util.Optional;

public class StructureLoader {

    private final LilCore lilCore;
    private final NamespacedKey baseKey;

    public StructureLoader(LilCore lilCore) {
        this.lilCore = lilCore;
        this.baseKey = new NamespacedKey(lilCore, "map_structures/");
    }

    public Optional<Structure> loadStructure(String name, World world) {
        StructureManager manager = Bukkit.getServer().getStructureManager();
        NamespacedKey key = new NamespacedKey(baseKey.getNamespace(), baseKey.getKey() + name);
        return Optional.ofNullable(manager.getStructure(key));
    }
}
