package com.k9lil.core.items;

import com.k9lil.core.utils.ColorUtil;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.util.List;

public class CustomItemHelper {

    public static ItemStack parseItem(ConfigurationSection section) {
        Material material = Material.matchMaterial(section.getString("material", "STONE"));
        if (material == null) return new ItemStack(Material.BARRIER);

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        // ARMOR DYING
        if (item.getItemMeta() instanceof LeatherArmorMeta) {
            LeatherArmorMeta newMeta = (LeatherArmorMeta) item.getItemMeta();

            String colorName = section.getString("dyed");
            Color color = switch (colorName.toLowerCase()) {
                case "white" -> Color.WHITE;
                case "red" -> Color.RED;
                case "blue" -> Color.BLUE;
                case "green" -> Color.LIME;
                case "black" -> Color.BLACK;
                case "yellow" -> Color.YELLOW;
                case "gray" -> Color.GRAY;
                case "cyan" -> Color.AQUA;
                case "orange" -> Color.ORANGE;
                case "pink" -> Color.FUCHSIA;
                default -> Color.WHITE; // fallback
            };

            newMeta.setColor(color);
            meta = newMeta;
        }

        meta.setDisplayName(ColorUtil.format(section.getString("name", "")));
        List<String> lore = ColorUtil.format(section.getStringList("lore"));
        meta.setLore(lore);
        item.setItemMeta(meta);

        // TODO: NBT support (custom owner, flags, etc)
        return item;
    }
}
