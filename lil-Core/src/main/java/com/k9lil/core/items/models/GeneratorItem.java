package com.k9lil.core.items.models;

import com.k9lil.core.LilCore;
import com.k9lil.core.items.template.CustomItem;
import com.k9lil.core.items.template.CustomItemCategory;
import com.k9lil.core.utils.ItemUtil;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public class GeneratorItem implements CustomItem {

    // CUSTOM ITEM REQUIRED ATTRIBUTES
    private final String id;
    private final ItemStack template;
    private final CustomItemCategory category;

    // GENERATOR ITEM ATTRIBUTES
    private Integer production;
    private Integer productionTime;
    private String upgradeId;
    private Integer upgradeCost;

    public GeneratorItem(String id, ItemStack template, Integer production, Integer productionTime, String upgradeId, Integer upgradeCost) {
        this.id = id;
        this.template = template;
        this.category = CustomItemCategory.GENERATOR;
        this.production = production;
        this.productionTime = productionTime;
        this.upgradeId = upgradeId;
        this.upgradeCost = upgradeCost;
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

    public Material getMaterial(){ return template.getType(); }

    public Integer getProduction() { return production; }

    public Integer getProductionTime() { return productionTime; }

    public String getUpgradeId() { return upgradeId; }

    public Integer getUpgradeCost() { return upgradeCost; }
}
