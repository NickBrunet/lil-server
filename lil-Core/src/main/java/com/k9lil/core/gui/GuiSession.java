package com.k9lil.core.gui;

import com.k9lil.core.gui.Gui;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;

public class GuiSession {

    private final UUID playerId;
    private Gui currentGui;
    private final Deque<Gui> history = new ArrayDeque<>();

    public GuiSession(UUID playerId, Gui startingGui) {
        this.playerId = playerId;
        this.currentGui = startingGui;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(playerId);
    }

    public Gui getCurrentGui() {
        return currentGui;
    }

    public void setCurrentGui(Gui gui, boolean addToHistory) {
        if (addToHistory && currentGui != null) {
            history.push(currentGui);
        }
        this.currentGui = gui;
        gui.open(getPlayer(), this);
    }

    public void goBack() {
        if (!history.isEmpty()) {
            currentGui = history.pop();
            currentGui.open(getPlayer(), this);
        }
    }

    public void handleClick(InventoryClickEvent event) {
        currentGui.handleClick(event, this);
    }
}
