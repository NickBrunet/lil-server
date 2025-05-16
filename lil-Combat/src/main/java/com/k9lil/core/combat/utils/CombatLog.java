package com.k9lil.core.combat.utils;

import java.util.UUID;

public class CombatLog {
    private final UUID attacker;
    private final UUID victim;
    private final String logId;
    private long timestamp;

    public CombatLog(UUID attacker, UUID victim, String logId, long timestamp) {
        this.attacker = attacker;
        this.victim = victim;
        this.logId = logId;
        this.timestamp = timestamp;
    }

    public UUID getAttacker() { return attacker; }
    public UUID getVictim() { return victim; }
    public String getLogId() { return logId; }
    public long getTimestamp() { return timestamp; }
    public void updateTimestamp(long newTime) { this.timestamp = newTime; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof CombatLog other)) return false;
        return attacker.equals(other.attacker) && victim.equals(other.victim);
    }

    @Override
    public int hashCode() {
        return attacker.hashCode() ^ victim.hashCode();
    }
}
