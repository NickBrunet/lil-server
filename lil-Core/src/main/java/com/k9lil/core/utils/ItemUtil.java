package com.k9lil.core.utils;

import com.k9lil.core.items.models.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class ItemUtil {

    public static ItemStack applyPlaceholders(ItemStack item, ArmorItem armor) {
        ItemMeta meta = item.getItemMeta();
        List<String> lore = meta.getLore();
        if (lore != null && armor != null) {
            List<String> newLore = new ArrayList<>();
            for (String l : lore) {
                l = l.replace("{defense}", String.valueOf(armor.getBaseDefence()));
                newLore.add(l);
            }
            meta.setLore(newLore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack applyPlaceholders(ItemStack item, DefenseItem def) {
        ItemMeta meta = item.getItemMeta();
        List<String> lore = meta.getLore();
        if (lore != null && def != null) {
            List<String> newLore = new ArrayList<>();
            for (String l : lore) {
                l = l.replace("{health}", String.valueOf(def.getCurrentHealth(item)));
                newLore.add(l);
            }
            meta.setLore(newLore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack applyPlaceholders(ItemStack item, ExplosiveItem explosive) {
        ItemMeta meta = item.getItemMeta();
        List<String> lore = meta.getLore();
        if (lore != null && explosive != null) {
            List<String> newLore = new ArrayList<>();
            for (String l : lore) {
                l = l.replace("{damage}", String.valueOf(explosive.getBaseDamage()));
                newLore.add(l);
            }
            meta.setLore(newLore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack applyPlaceholders(ItemStack item, GeneratorItem generator) {
        ItemMeta meta = item.getItemMeta();
        List<String> lore = meta.getLore();
        if (lore != null && generator != null) {
            List<String> newLore = new ArrayList<>();
            for (String l : lore) {
                l = l.replace("{production}", String.valueOf(generator.getProduction()));
                l = l.replace("{time}", String.valueOf(generator.getProductionTime()));
                newLore.add(l);
            }
            meta.setLore(newLore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack applyPlaceholders(ItemStack item, TemporaryItem temporary) {
        ItemMeta meta = item.getItemMeta();
        List<String> lore = meta.getLore();
        if (lore != null && temporary != null) {
            List<String> newLore = new ArrayList<>();
            for (String l : lore) {
                l = l.replace("{aliveFor}", String.valueOf(temporary.getAliveFor()));
                l = l.replace("{effectTime}", String.valueOf(temporary.getEffectTime()));
                newLore.add(l);
            }
            meta.setLore(newLore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack applyPlaceholders(ItemStack item, WeaponItem weapon) {
        ItemMeta meta = item.getItemMeta();
        List<String> lore = meta.getLore();
        if (lore != null && weapon != null) {
            List<String> newLore = new ArrayList<>();
            for (String l : lore) {
                l = l.replace("{strength}", String.valueOf(weapon.getBaseStrength()));
                newLore.add(l);
            }
            meta.setLore(newLore);
            item.setItemMeta(meta);
        }
        return item;
    }
}
