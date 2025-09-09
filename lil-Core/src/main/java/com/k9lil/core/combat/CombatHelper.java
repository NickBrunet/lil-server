package com.k9lil.core.combat;

import com.k9lil.core.LilCore;
import com.k9lil.core.items.CustomItemManager;
import com.k9lil.core.items.models.ArmorItem;
import com.k9lil.core.items.models.WeaponItem;
import com.k9lil.core.items.template.CustomItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;

public class CombatHelper {

    private static final LilCore plugin = LilCore.getLilCore();
    private static final CustomItemManager customItemManager = plugin.getCustomItemManager();

    public static double getWeaponStrength(Player player) {
        if (player.getInventory().getItemInMainHand() == null) return 0;
        return extractStat(player.getInventory().getItemInMainHand());
    }

    public static double getArmorDefense(Player player) {
        double total = 0;
        for (ItemStack item : player.getInventory().getArmorContents()) {
            if (item != null) {
                total += extractStat(item);
            }
        }
        return total;
    }

    private static double extractStat(ItemStack item) {
        CustomItem customItem = customItemManager.getItem(item);
        if (customItem instanceof WeaponItem weapon) { return weapon.getBaseStrength(); }
        if (customItem instanceof ArmorItem armor) { return armor.getBaseDefence(); }
        return 0;
    }

    public static boolean isCriticalHit(Player player) {
        return !player.isOnGround()
                && !player.isInsideVehicle()
                && !player.isSprinting()
                && player.getFallDistance() > 0
                && player.getAttackCooldown() >= 1.0f
                && !player.hasPotionEffect(PotionEffectType.BLINDNESS)
                && player.getLocation().getBlock().getType() != Material.LADDER
                && !player.getLocation().getBlock().isLiquid(); // covers water/lava
    }
}
