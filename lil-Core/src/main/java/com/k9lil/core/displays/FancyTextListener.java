package com.k9lil.core.displays;

import com.k9lil.core.LilCore;
import org.bukkit.Bukkit;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Slime;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;

import java.util.Optional;
import java.util.UUID;

public class FancyTextListener implements Listener {

    private final LilCore lilCore;
    private final FancyTextManager fancyTextManager;

    public FancyTextListener(LilCore lilCore) {
        this.lilCore = lilCore;
        this.fancyTextManager = lilCore.getFancyTextManager();
    }

    @EventHandler
    public void onInteract(PlayerInteractAtEntityEvent event) {
        if (event.getRightClicked().getScoreboardTags().stream().noneMatch(t -> t.startsWith("fancytext:"))) return;
        handleClick(event.getPlayer(), event.getRightClicked());
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        if (event.getEntity().getScoreboardTags().stream().noneMatch(t -> t.startsWith("fancytext:"))) return;

        event.setCancelled(true);
        handleClick(player, event.getEntity());
    }

    private void handleClick(Player player, Entity entity) {
        for (String tag : entity.getScoreboardTags()) {
            if (tag.startsWith("fancytext:")) {
                UUID id = UUID.fromString(tag.substring("fancytext:".length()));
                Optional<FancyTextDisplay> opt = fancyTextManager.get(id);
                opt.flatMap(FancyTextDisplay::getClickCommand).ifPresent(cmd -> {
                    String parsed = cmd.replace("%player%", player.getName());
                    Bukkit.dispatchCommand(player, parsed);
                });
            }
        }
    }


}
