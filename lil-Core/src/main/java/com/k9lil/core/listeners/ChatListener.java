package com.k9lil.core.listeners;

import com.k9lil.core.utils.ChatUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class ChatListener implements Listener {

    private final ChatUtil chatUtil;

    public ChatListener(ChatUtil chatUtil) {
        this.chatUtil = chatUtil;
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        // prevent initial message from being sent
        event.setCancelled(true);

        // format player and message
        Player player = event.getPlayer();
        String message = chatUtil.format(player, event.getMessage());

        // Send message to all players (not a broadcast)
        Bukkit.getOnlinePlayers().forEach(p -> p.sendMessage(message));
    }
}
