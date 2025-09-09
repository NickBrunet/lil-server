package com.k9lil.factions.models;

import java.util.UUID;

public class Raid {
    private final UUID attackerFactionId;
    private final UUID victimFactionId;
    private final long startTime;
    private final long durationMillis;

    public Raid(UUID attackerFactionId, UUID victimFactionId, long durationMillis) {
        this.attackerFactionId = attackerFactionId;
        this.victimFactionId = victimFactionId;
        this.startTime = System.currentTimeMillis();
        this.durationMillis = durationMillis;
    }

    public UUID getAttackerFactionId() {
        return attackerFactionId;
    }

    public UUID getVictimFactionId() {
        return victimFactionId;
    }

    public boolean isActive() {
        return System.currentTimeMillis() - startTime < durationMillis;
    }

    public long getRemainingTime() {
        return Math.max(0, (startTime + durationMillis) - System.currentTimeMillis());
    }
}
