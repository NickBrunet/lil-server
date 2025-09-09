package com.k9lil.factions.events;

import org.bukkit.Chunk;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ChunkEnterEvent extends Event {

    private static final HandlerList handlers = new HandlerList();

    private final Player player;
    private final Chunk from;
    private final Chunk to;

    public ChunkEnterEvent(Player player, Chunk from, Chunk to) {
        this.player = player;
        this.from = from;
        this.to = to;
    }

    public Player getPlayer() {
        return player;
    }

    public Chunk getFrom() {
        return from;
    }

    public Chunk getTo() {
        return to;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}
