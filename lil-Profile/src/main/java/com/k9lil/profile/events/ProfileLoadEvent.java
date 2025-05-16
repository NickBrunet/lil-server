package com.k9lil.profile.events;

import com.k9lil.profile.player.PlayerProfile;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ProfileLoadEvent extends Event {
    private static final HandlerList handlers = new HandlerList();

    private final PlayerProfile profile;

    public ProfileLoadEvent(PlayerProfile profile) {
        this.profile = profile;
    }

    public PlayerProfile getProfile() {
        return profile;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}
