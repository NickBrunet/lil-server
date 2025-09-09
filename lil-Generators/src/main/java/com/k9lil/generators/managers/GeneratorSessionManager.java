package com.k9lil.generators.managers;

import com.k9lil.core.items.CustomItemManager;
import com.k9lil.generators.LilGenerator;
import com.k9lil.generators.models.Generator;
import com.k9lil.generators.models.GeneratorSession;
import org.bukkit.Location;

import java.util.*;

public class GeneratorSessionManager {

    private final LilGenerator plugin;
    private final GeneratorManager generatorManager;
    private final CustomItemManager customItemManager;

    private final Map<String, GeneratorSession> sessionsByProfileId = new HashMap<>();

    public GeneratorSessionManager(LilGenerator plugin) {
        this.plugin = plugin;
        this.generatorManager = plugin.getGeneratorManager();
        this.customItemManager = plugin.getCustomItemManager();
    }

    public GeneratorSession createSession(UUID playerUUID, String profileId) {
        GeneratorSession session = new GeneratorSession(playerUUID, profileId);
        sessionsByProfileId.put(profileId, session);

        plugin.getLogger().info("Registered new session for " + playerUUID + ":" + profileId);
        return session;
    }

    public void removeSession(String profileId) {
        sessionsByProfileId.remove(profileId);
        plugin.getLogger().info("Removed session for " + profileId);
    }

    public void addGenerator(GeneratorSession session, Generator generator) {
        if (generator == null) { return; }
        generatorManager.addGenerator(generator);
        session.addGenerator(generator);
        session.recalculateProduction();
    }

    public void addGenerator(GeneratorSession session, List<Generator> generators) {
        if (generators == null || generators.isEmpty()) { return; }
        for (Generator generator : generators) {
            generatorManager.addGenerator(generator);
            session.addGenerator(generator);
        }
        session.recalculateProduction();
    }

    public void removeGenerator(GeneratorSession session, Generator generator) {
        generatorManager.removeGenerator(generator.getLocation());
        session.removeGenerator(generator);
        session.recalculateProduction();
    }

    public boolean hasSession(String profileId) {
        return sessionsByProfileId.containsKey(profileId);
    }

    public GeneratorSession getSession(String profileId) {
        return sessionsByProfileId.get(profileId);
    }

    public Collection<GeneratorSession> getAllSessions() {
        return sessionsByProfileId.values();
    }
}
