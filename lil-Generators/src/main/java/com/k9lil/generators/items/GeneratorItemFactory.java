package com.k9lil.generators.items;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.List;

public class GeneratorItemFactory {

    private final Plugin plugin;
    private final NamespacedKey tierKey;

    public GeneratorItemFactory(Plugin plugin) {
        this.plugin = plugin;
        this.tierKey = new NamespacedKey(plugin, "generator-tier");
    }

    public ItemStack createGeneratorItem(int tier, Material blockType) {
        ItemStack item = new ItemStack(blockType);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName("§bGenerator Core (Tier " + tier + ")");
            meta.setLore(List.of(
                    "§7Place to spawn a tier " + tier + " generator."
            ));
            meta.getPersistentDataContainer().set(tierKey, PersistentDataType.INTEGER, tier);
            item.setItemMeta(meta);
        }
        return item;
    }

    public boolean isGeneratorItem(ItemStack item) {
        if (item == null) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        return meta.getPersistentDataContainer().has(tierKey, PersistentDataType.INTEGER);
    }

    public int getGeneratorTier(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return -1;
        return meta.getPersistentDataContainer().getOrDefault(tierKey, PersistentDataType.INTEGER, -1);
    }
}
