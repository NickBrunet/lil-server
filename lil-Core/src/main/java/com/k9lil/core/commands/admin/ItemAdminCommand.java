package com.k9lil.core.commands.admin;

import com.k9lil.core.LilCore;
import com.k9lil.core.items.template.*;
import com.k9lil.core.items.*;
import com.k9lil.core.utils.ColorUtil;
import com.k9lil.profile.player.ProfileManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

public class ItemAdminCommand implements CommandExecutor {

    private final LilCore plugin;
    private final CustomItemManager itemManager;
    private final ProfileManager profileManager;
    private final String rankId;


    public ItemAdminCommand(LilCore plugin, String rankId) {
        this.plugin = plugin;
        this.profileManager = plugin.getProfileManager();
        this.itemManager = plugin.getCustomItemManager();
        this.rankId = rankId;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Player player = (Player) sender;

        if (!profileManager.hasRank(player, rankId)) {
            player.sendMessage(ColorUtil.format("&cYou must be " + rankId + " or higher to use this command."));
            return true;
        }

        if (args.length == 0) {
            plugin.sendMessage(sender, "&cUsage: /item-admin <list|give>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "list" -> {
                if (args.length < 2) {
                    plugin.sendMessage(sender, "&cUsage: /item-admin list <category name>");
                    return true;
                }

                plugin.sendMessage(sender, "&7Custom &e" + args[1].toUpperCase() + " &7Items:");
                for (CustomItem item : itemManager.getAllItems()) {
                    String id = item.getId();
                    String category = item.getCategory().name();
                    if (!category.equalsIgnoreCase(args[1])) { continue; }
                    plugin.sendMessage(sender, "&8- &7" + id);
                }
                return true;
            }

            case "give" -> {
                if (args.length < 3) {
                    plugin.sendMessage(sender, "&cUsage: /item-admin give <player> <item-id> [amount]");
                    return true;
                }

                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    plugin.sendMessage(sender, "&cPlayer not found: &f" + args[1]);
                    return true;
                }

                int amount = 1;
                if (args.length >= 4) {
                    try {
                        amount = Math.max(1, Integer.parseInt(args[3]));
                    } catch (NumberFormatException e) {
                        plugin.sendMessage(sender, "&cInvalid amount. Using default: &f1");
                    }
                }

                String itemId = args[2];
                CustomItem customItem = itemManager.getItem(itemId);
                CustomItemCategory itemCategory = itemManager.getItemCategory(itemId);
                if (customItem == null && itemCategory == null) {
                    plugin.sendMessage(sender, "&cUnknown item/category ID: &f" + itemId);
                    return true;
                } else if (customItem == null) {
                    for (CustomItem item : itemManager.getAllItems()) {
                        if (item.getCategory() == itemCategory) {
                            ItemStack itemStack = item.createItem(null);
                            itemStack.setAmount(amount);
                            target.getInventory().addItem(itemStack);

                            plugin.sendMessage(sender, "&aGave &f" + amount + "x &7'" + itemId + "' &ato &f" + target.getName());
                        }
                    }
                    return true;
                } else if (itemCategory == null) {
                    ItemStack itemStack = customItem.createItem(null);
                    itemStack.setAmount(amount);
                    target.getInventory().addItem(itemStack);

                    plugin.sendMessage(sender, "&aGave &f" + amount + "x &7'" + itemId + "' &ato &f" + target.getName());
                    return true;
                }
            }

            default -> {
                plugin.sendMessage(sender, "&cUnknown subcommand: &f" + args[0]);
                return true;
            }
        }
        return false;
    }
}
