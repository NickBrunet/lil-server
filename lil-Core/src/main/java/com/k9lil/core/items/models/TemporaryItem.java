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

public class TemporaryItem implements CustomItem {

    // CUSTOM ITEM REQUIRED ATTRIBUTES
    private final String id;
    private final ItemStack template;
    private final CustomItemCategory category;

    // TEMPORARY ITEM ATTRIBUTES
    private final Integer aliveFor;
    private final Integer effectTime;

    public TemporaryItem(String id, ItemStack template, Integer aliveFor, Integer effectTime) {
        this.id = id;
        this.template = template;
        this.category = CustomItemCategory.TEMPORARY;
        this.aliveFor = aliveFor;
        this.effectTime = effectTime;
    }

    @Override
    public ItemStack setData(ItemStack item, List<Object> data){
        ItemMeta meta = item.getItemMeta();

        // EXTRACT DATA
        // .....

        // SET NBT DATA
        if (meta != null) {
            // ITEM ID (TO LINK TO CLASS DATA)
            NamespacedKey idKey = new NamespacedKey(LilCore.getLilCore(), "custom_id");

            // INDEPENDENT ITEM DATA
            // ...

            // SET ITEM META DATA
            meta.getPersistentDataContainer().set(idKey, PersistentDataType.STRING, id);
            // ...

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

    public Integer getAliveFor() { return aliveFor; }

    public Integer getEffectTime() { return effectTime; }
}
