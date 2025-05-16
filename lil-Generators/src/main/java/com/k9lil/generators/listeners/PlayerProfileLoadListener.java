package com.k9lil.generators.listeners;

import com.k9lil.generators.generators.GeneratorManager;
import com.k9lil.profile.events.*;
import com.k9lil.profile.player.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class PlayerProfileLoadListener implements Listener {

    private final GeneratorManager generatorManager;

    public PlayerProfileLoadListener(GeneratorManager generatorManager) {
        this.generatorManager = generatorManager;
    }

    @EventHandler
    public void onProfileLoad(ProfileLoadEvent event) {
        PlayerProfile profile = event.getProfile();
        generatorManager.relinkGeneratorsFor(profile);
        profile.setPlacedGenerators((generatorManager.getGeneratorsByProfile(profile)).size());
    }
}
