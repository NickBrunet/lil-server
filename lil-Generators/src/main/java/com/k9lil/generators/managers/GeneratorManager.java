package com.k9lil.generators.managers;

import com.k9lil.generators.LilGenerator;
import com.k9lil.generators.models.Generator;

import java.util.*;

import org.bukkit.Location;

public class GeneratorManager {

    private final LilGenerator plugin;
    private final Map<Location, Generator> generatorsByLocation = new HashMap<>();
    private final Map<String, List<Generator>> generatorsByProfileId = new HashMap<>();

    public GeneratorManager(LilGenerator plugin) {
        this.plugin = plugin;
    }

    public void addGenerator(Generator generator) {
        generatorsByLocation.put(generator.getLocation(), generator);
        generatorsByProfileId.computeIfAbsent(generator.getProfileId(), k -> new ArrayList<>()).add(generator);
    }


    public void removeGenerator(Location location) {
        Generator generator = generatorsByLocation.remove(location);
        if (generator == null) return;

        List<Generator> list = generatorsByProfileId.get(generator.getProfileId());
        if (list != null) list.remove(generator);
    }

    public Optional<Generator> getGeneratorAt(Location location) {
        return Optional.ofNullable(generatorsByLocation.get(location));
    }

    public List<Generator> getGeneratorsByProfile(String profileId) {
        List<Generator> original = generatorsByProfileId.getOrDefault(profileId, Collections.emptyList());
        return new ArrayList<>(original); // return a copy
    }

    public Collection<Generator> getAllGenerators() {
        return generatorsByLocation.values();
    }

    public void clearAll() {
        generatorsByLocation.clear();
        generatorsByProfileId.clear();
    }
}
