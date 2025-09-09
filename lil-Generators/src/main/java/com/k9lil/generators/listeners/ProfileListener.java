package com.k9lil.generators.listeners;

import com.k9lil.generators.LilGenerator;
import com.k9lil.generators.managers.GeneratorManager;
import com.k9lil.generators.managers.GeneratorSessionManager;
import com.k9lil.generators.models.Generator;
import com.k9lil.generators.models.GeneratorSession;
import com.k9lil.profile.events.ProfileLoadEvent;
import com.k9lil.profile.player.PlayerProfile;
import com.k9lil.profile.player.ProfileManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.List;
import java.util.UUID;

public class ProfileListener implements Listener {

    private final LilGenerator plugin;
    private final ProfileManager profileManager;
    private final GeneratorManager generatorManager;
    private final GeneratorSessionManager generatorSessionManager;

    public ProfileListener(LilGenerator plugin) {
        this.plugin = plugin;
        this.profileManager = plugin.getProfileManager();
        this.generatorManager = plugin.getGeneratorManager();
        this.generatorSessionManager = plugin.getGeneratorSessionManager();
    }

    @EventHandler
    public void onProfileLoad(ProfileLoadEvent event) {
        PlayerProfile profile = event.getProfile();
        String profileId = profile.getProfileId();
        Player player = profile.getPlayer();
        UUID uuid = player.getUniqueId();

        // REMOVE PREVIOUS PROFILE SESSION
        generatorSessionManager.removeSession(profileId);
        // CREATE NEW PROFILE SESSION
        GeneratorSession session = generatorSessionManager.createSession(uuid, profileId);
        // LINK GENERATORS TO PROFILE
        List<Generator> generators = generatorManager.getGeneratorsByProfile(profileId);
        generatorSessionManager.addGenerator(session, generators);
    }
}