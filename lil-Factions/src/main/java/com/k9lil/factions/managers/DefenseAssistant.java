package com.k9lil.factions.managers;

import com.k9lil.factions.LilFactions;
import com.k9lil.factions.models.Defense;
import com.k9lil.factions.models.Faction;
import org.bukkit.Location;

import java.util.*;

public class DefenseAssistant {

    private final LilFactions plugin;
    private final Map<Faction, List<Defense>> defensesByFaction = new HashMap<>();
    private final Map<Location, Defense> defensesByLocation = new HashMap<>();

    public DefenseAssistant(LilFactions plugin) {
        this.plugin = plugin;
    }

    public void addDefense(Faction faction, Defense defense) {
        // Add to faction list
        defensesByFaction.computeIfAbsent(faction, k -> new ArrayList<>()).add(defense);

        // Add to location map
        defensesByLocation.put(defense.getLocation(), defense);

        // Add to faction's defenses
        faction.addDefense(defense);
    }

    public void removeDefense(Location location) {
        // Remove from locations
        Defense defense = defensesByLocation.remove(location);
        if (defense == null) return;

        // Remove from faction's defenses
        for (Map.Entry<Faction, List<Defense>> entry : defensesByFaction.entrySet()) {
            Faction faction = entry.getKey();
            List<Defense> list = entry.getValue();

            if (list.remove(defense)) {
                faction.removeDefense(defense);
                break;
            }
        }
    }

    public Optional<Defense> getDefenseAt(Location location) {
        return Optional.ofNullable(defensesByLocation.get(location));
    }

    public List<Defense> getDefensesByFaction(Faction faction) {
        return defensesByFaction.getOrDefault(faction, Collections.emptyList());
    }

    public Collection<Defense> getAllDefenses() {
        return defensesByLocation.values();
    }

    public void clearAll() {
        defensesByFaction.clear();
        defensesByLocation.clear();
    }
}
