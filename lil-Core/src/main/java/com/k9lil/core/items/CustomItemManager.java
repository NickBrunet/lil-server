package com.k9lil.core.items;

import com.k9lil.core.LilCore;
import com.k9lil.core.items.models.*;
import com.k9lil.core.items.template.CustomItem;
import com.k9lil.core.items.template.CustomItemCategory;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.util.*;

public class CustomItemManager {

    private final LilCore plugin;
    private File itemFolder;

    private final Map<String, CustomItem> itemMap = new HashMap<>();
    private final Map<String, CustomItemCategory> itemCategories = new HashMap<>();

    public CustomItemManager(LilCore plugin) {
        this.plugin = plugin;
    }

    public void reloadCustomItems(){
        itemFolder = new File(plugin.getDataFolder(), "items");
        loadItems();
    }

    public void loadItems() {
        itemMap.clear();

        if (!itemFolder.exists()) itemFolder.mkdirs();

        for (File file : itemFolder.listFiles((dir, name) -> name.endsWith(".yml"))) {
            YamlConfiguration config = YamlConfiguration.loadConfiguration(file);

            String categoryStr = config.getString("category");
            if (categoryStr == null) {
                Bukkit.getLogger().warning("[ItemLoader] Missing 'category' key in: " + file.getName());
                continue;
            }

            CustomItemCategory category;
            try {
                category = CustomItemCategory.valueOf(categoryStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                Bukkit.getLogger().warning("[ItemLoader] Invalid category '" + categoryStr + "' in " + file.getName());
                continue;
            }

            if (!config.isConfigurationSection("items")) continue;

            for (String id : config.getConfigurationSection("items").getKeys(false)) {
                ConfigurationSection section =  config.getConfigurationSection("items." + id);
                ItemStack itemStack = CustomItemHelper.parseItem(section);
                itemCategories.put(category.name(), category);

                CustomItem customItem = switch (category) {
                    case GENERATOR -> new GeneratorItem(id, itemStack, section.getInt("production"), section.getInt("time"), section.getString("upgrade_id"), section.getInt("upgrade_cost"));
                    case WEAPON -> new WeaponItem(id, itemStack, section.getInt("strength"));
                    case ARMOR -> new ArmorItem(id, itemStack, section.getInt("defence"));
                    case DEFENSE -> new DefenseItem(id, itemStack, section.getInt("health"));
                    case TEMPORARY -> new TemporaryItem(id, itemStack, section.getInt("aliveFor"), section.getInt("effectTime"));
                    case EXPLOSIVE -> new ExplosiveItem(id, itemStack, section.getInt("damage"), section.getInt("radius"));
                };

                itemMap.put(id, customItem);
            }
        }
    }

    public CustomItem getItem(String id) {
        return itemMap.get(id);
    }
    public CustomItem getItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        NamespacedKey idKey = new NamespacedKey(LilCore.getLilCore(), "custom_id");
        String itemId = meta.getPersistentDataContainer().get(idKey, PersistentDataType.STRING);

        return itemMap.get(itemId);
    }

    public Set<String> getAllItemIds() {
        return itemMap.keySet();
    }

    public Collection<CustomItem> getAllItems() {
        return itemMap.values();
    }

    public CustomItemCategory getItemCategory(String id) { return itemCategories.get(id); }

    public Set<String> getAllItemCategoryNames() { return itemCategories.keySet(); }

    public Collection<CustomItemCategory> getAllItemCategories() { return itemCategories.values(); }

    public ItemStack createItemCopy(String id) {
        CustomItem item = itemMap.get(id);
        return (item != null) ? item.createItem(null) : null;
    }
}
