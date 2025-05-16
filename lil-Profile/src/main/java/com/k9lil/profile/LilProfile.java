package com.k9lil.profile;

import com.k9lil.profile.permissions.RankManager;
import com.k9lil.profile.player.ProfileManager;
import org.bukkit.plugin.java.JavaPlugin;

public class LilProfile extends JavaPlugin {
    private static LilProfile plugin;

    private ProfileManager profileManager;
    private RankManager rankManager;

    @Override
    public void onEnable() {
        plugin = this;

        rankManager = new RankManager(this);
        profileManager = new ProfileManager(this);
    }

    public static LilProfile getInstance() {
        return plugin;
    }

    public ProfileManager getProfileManager() {
        return profileManager;
    }

    public RankManager getRankManager() {
        return rankManager;
    }
}
