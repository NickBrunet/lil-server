package com.k9lil.core.items.template;

import org.bukkit.inventory.ItemStack;

import java.util.List;

public interface CustomItem {
    ItemStack setData(ItemStack item, List<Object> data);
    ItemStack createItem(List<Object> data); // fresh copy
    ItemStack getTemplate(); // original template
    String getId(); // unique config ID
    CustomItemCategory getCategory(); // Generator, Weapon, etc.
}
