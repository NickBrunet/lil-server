package com.k9lil.core.gui;

import com.k9lil.core.LilCore;
import com.k9lil.core.utils.ColorText;
import com.k9lil.profile.player.PlayerProfile;
import com.k9lil.profile.player.ProfileManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GuiMenu implements Gui {

    private final LilCore plugin;
    private final ProfileManager profileManager;

    private final Inventory inventory;
    private final Map<Integer, GuiSlot> slots = new HashMap<>();

    public GuiMenu(LilCore plugin, ConfigurationSection section) {
        this.plugin = plugin;
        this.profileManager = plugin.getProfileManager();

        int size = section.getInt("size", 27);
        String title = ColorText.format(section.getString("title", "Menu"));
        this.inventory = Bukkit.createInventory(null, size, title);

        Map<String, GuiSlot> itemMap = new HashMap<>();

        // Parse item definitions
        ConfigurationSection itemDefs = section.getConfigurationSection("items");
        if (itemDefs != null) {
            for (String id : itemDefs.getKeys(false)) {
                ConfigurationSection data = itemDefs.getConfigurationSection(id);
                if (data == null) continue;

                Material material = Material.matchMaterial(data.getString("material", "STONE"));
                if (material == null) continue;

                ItemStack item = new ItemStack(material);
                ItemMeta meta = item.getItemMeta();
                if (meta != null) {
                    meta.setDisplayName(ColorText.format(data.getString("name", "")));
                    List<String> lore = data.getStringList("lore");
                    if (!lore.isEmpty()) {
                        List<String> coloredLore = lore.stream()
                                .map(ColorText::format)
                                .toList(); // Java 16+ (use .collect(Collectors.toList()) if <16)
                        meta.setLore(coloredLore);
                    }
                    item.setItemMeta(meta);
                }

                String action = data.getString("action", "");
                GuiSlot slot = new GuiSlot(-1, item, (player, event) -> {
                    event.setCancelled(true); // Always cancel by default
                    GuiActionHandler.handle(player, action);
                });


                itemMap.put(id.toLowerCase(), slot);
            }
        }

        // Map items to actual slots
        ConfigurationSection slotMap = section.getConfigurationSection("slots");
        if (slotMap != null) {
            for (String key : slotMap.getKeys(false)) {
                String value = slotMap.getString(key, "").toLowerCase();

                // Format 1: "11,12,13": "info"
                if (key.matches("(\\d+,?)+")) {
                    String[] slotTokens = key.split(",");
                    for (String token : slotTokens) {
                        int slot = Integer.parseInt(token.trim());
                        GuiSlot template = itemMap.get(value);
                        if (template == null) continue;

                        ItemStack clone = template.getItem().clone();
                        GuiSlot actualSlot = new GuiSlot(slot, clone, template::handleClick);
                        slots.put(slot, actualSlot);
                        inventory.setItem(slot, clone);
                    }
                }
                // Format 2: "info": "11,12,13"
                else {
                    GuiSlot template = itemMap.get(key.toLowerCase());
                    if (template == null) continue;

                    String[] slotTokens = value.split(",");
                    for (String token : slotTokens) {
                        int slot = Integer.parseInt(token.trim());

                        ItemStack clone = template.getItem().clone();
                        GuiSlot actualSlot = new GuiSlot(slot, clone, template::handleClick);
                        slots.put(slot, actualSlot);
                        inventory.setItem(slot, clone);
                    }
                }
            }
        }


        // Fill empty slots with default item if defined
        ConfigurationSection defaultItemSection = section.getConfigurationSection("default-item");
        if (defaultItemSection != null) {
            Material defMaterial = Material.matchMaterial(defaultItemSection.getString("material", "BLACK_STAINED_GLASS_PANE"));
            if (defMaterial != null) {
                ItemStack defItem = new ItemStack(defMaterial);
                ItemMeta defMeta = defItem.getItemMeta();
                if (defMeta != null) {
                    defMeta.setDisplayName(ColorText.format(defaultItemSection.getString("name", "")));
                    List<String> lore = defaultItemSection.getStringList("lore");
                    if (!lore.isEmpty()) {
                        List<String> coloredLore = lore.stream().map(ColorText::format).toList();
                        defMeta.setLore(coloredLore);
                    }
                    defItem.setItemMeta(defMeta);
                }

                // Fill any slot not already defined
                for (int i = 0; i < inventory.getSize(); i++) {
                    if (!slots.containsKey(i)) {
                        GuiSlot filler = new GuiSlot(i, defItem.clone(), (player, event) -> event.setCancelled(true));
                        slots.put(i, filler);
                        inventory.setItem(i, filler.getItem());
                    }
                }
            }
        }

    }

    private ItemStack applyPlaceholders(ItemStack item, Player player) {
        if (item == null) return null;

        ItemStack copy = item.clone();
        ItemMeta meta = copy.getItemMeta();
        if (meta != null) {
            String name = meta.getDisplayName();
            if (name != null) meta.setDisplayName(applyPlaceholders(name, player));

            List<String> lore = meta.getLore();
            if (lore != null) {
                List<String> updatedLore = lore.stream()
                        .map(line -> applyPlaceholders(line, player))
                        .toList();
                meta.setLore(updatedLore);
            }
            copy.setItemMeta(meta);
        }
        return copy;
    }

    private String applyPlaceholders(String input, Player player) {
        if (input == null) return "";
        String result = input
                .replace("{player}", player.getName());

        // Optional: load from profile system
        PlayerProfile profile = profileManager.getActiveProfile(player.getUniqueId());
        if (profile != null) {
            result = result.replace("{level}", String.valueOf(profile.getLevel()));
            // Add more: {souls}, {coins}, etc.
        }

        return ColorText.format(result);
    }


    @Override
    public void open(Player player, GuiSession session) {
        for (Map.Entry<Integer, GuiSlot> entry : slots.entrySet()) {
            int slot = entry.getKey();
            GuiSlot original = entry.getValue();
            ItemStack updated = applyPlaceholders(original.getItem(), player);

            GuiSlot clickable = new GuiSlot(slot, updated, original::handleClick);
            inventory.setItem(slot, updated);
        }
        player.openInventory(inventory);
    }

    @Override
    public Map<Integer, GuiSlot> getGuiSlots() {
        return slots;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
