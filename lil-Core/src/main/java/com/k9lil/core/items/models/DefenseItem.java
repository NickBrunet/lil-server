package com.k9lil.core.items.models;

import com.k9lil.core.LilCore;
import com.k9lil.core.items.template.CustomItem;
import com.k9lil.core.items.template.CustomItemCategory;
import com.k9lil.core.utils.ItemUtil;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public class DefenseItem implements CustomItem {

    // CUSTOM ITEM REQUIRED ATTRIBUTES
    private final String id;
    private final ItemStack template;
    private final CustomItemCategory category;

    // DEFENCE ITEM ATTRIBUTES
    private final Integer baseHealth;

    public DefenseItem(String id, ItemStack template, Integer baseHealth) {
        this.id = id;
        this.template = template;
        this.category = CustomItemCategory.DEFENSE;
        this.baseHealth = baseHealth;
    }

    @Override
    public ItemStack setData(ItemStack item, List<Object> data){
        ItemMeta meta = item.getItemMeta();

        // EXTRACT DATA
        Integer health = getBaseHealth();
        if (data != null && !data.isEmpty()) {
            health = data.get(0) == null ? getBaseHealth() : (Integer) data.get(0);
        }

        // SET NBT DATA
        if (meta != null) {
            // ITEM ID (TO LINK TO CLASS DATA)
            NamespacedKey idKey = new NamespacedKey(LilCore.getLilCore(), "custom_id");

            // INDEPENDENT ITEM DATA
            NamespacedKey healthKey = new NamespacedKey(LilCore.getLilCore(), "current_health");

            // SET ITEM META DATA
            meta.getPersistentDataContainer().set(idKey, PersistentDataType.STRING, id);
            meta.getPersistentDataContainer().set(healthKey, PersistentDataType.INTEGER, health);

            // UPDATE ITEM META
            item.setItemMeta(meta);
        }

        // RETURN NEW ITEM
        return item;
    }

    @Override
    public ItemStack createItem(List<Object> data) {
        // SET PER ITEM DATA
        ItemStack clone = setData(template.clone(), data);
        // UPDATE LORE WITH PLACEHOLDERS
        return ItemUtil.applyPlaceholders(clone, this);
    }

    @Override
    public ItemStack getTemplate() {
        return template;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public CustomItemCategory getCategory() {
        return category;
    }

    public Integer getBaseHealth() { return baseHealth; }

    public Integer getCurrentHealth(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        NamespacedKey healthKey = new NamespacedKey(LilCore.getLilCore(), "current_health");
        return meta.getPersistentDataContainer().get(healthKey, PersistentDataType.INTEGER);
    }
}
