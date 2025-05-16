package com.k9lil.core.essentials;

import com.k9lil.core.LilCore;
import com.k9lil.profile.permissions.*;
import com.k9lil.profile.player.*;
import com.k9lil.core.utils.ColorText;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.*;

import java.util.*;

public class ScoreboardProfile {

    private final LilCore plugin;
    private FileConfiguration config;
    private final ProfileManager profileManager;
    private final RankManager rankManager;
    private final String profileId;
    private final Scoreboard scoreboard;
    private final Map<UUID, String> assignedPlayers = new HashMap<>(); // player UUID → teamId
    private final Map<String, Team> teamsById = new HashMap<>();       // teamId → Team

    private String sidebarTitle;
    private List<String> sidebarLines;
    private String tabHeader;
    private String tabFooter;

    private BukkitTask sidebarTask;

    public ScoreboardProfile(LilCore plugin, String profileId) {
        this.profileId = profileId;
        this.plugin = plugin;
        this.config = plugin.getConfig();
        this.profileManager = plugin.getProfileManager();
        this.rankManager = plugin.getRankManager();
        this.scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        initializeTeams(rankManager);
        reloadScoreboardConfig();
    }

    public void reloadScoreboardConfig() {
        config = plugin.getConfig();
        sidebarTitle = config.getString("scoreboard.title", "&6&lYour Stats");
        sidebarLines = config.getStringList("scoreboard.lines");
        tabHeader = config.getString("tablist.header", "");
        tabFooter = config.getString("tablist.footer", "");
    }

    private void initializeTeams(RankManager rankManager) {
        for (Rank rank : rankManager.getAllRanks()) {
            String teamId = getTeamId(rank);
            Team team = scoreboard.registerNewTeam(teamId);
            team.setPrefix(ColorText.format(rank.getPrefix()));
            team.setColor(ColorText.getLastColor(rank.getPrefix()));
            team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.ALWAYS);
            team.setSuffix(""); // Optional
            teamsById.put(teamId, team);
        }
    }

    private String getTeamId(Rank rank) {
        return "w" + String.format("%03d", rank.getWeight()); // For sorting
    }

    public void assignPlayerToRank(Player target, Rank rank) {
        String currentTeamId = assignedPlayers.get(target.getUniqueId());
        String newTeamId = getTeamId(rank);

        if (currentTeamId != null && currentTeamId.equals(newTeamId)) return;

        // Remove from previous team
        if (currentTeamId != null) {
            Team previous = teamsById.get(currentTeamId);
            if (previous != null) previous.removeEntry(target.getName());
        }

        // Add to new team
        Team team = teamsById.get(newTeamId);
        if (team != null) {
            team.addEntry(target.getName());
            assignedPlayers.put(target.getUniqueId(), newTeamId);
        }
    }

    public boolean isPlayerAssignedToRank(Player player, Rank rank) {
        String expectedTeamId = getTeamId(rank);
        String currentTeamId = assignedPlayers.get(player.getUniqueId());
        return expectedTeamId.equals(currentTeamId);
    }

    public void stopSidebarLoop() {
        if (sidebarTask != null) {
            Bukkit.getLogger().info("Stoping sidebar loop for profile: " + profileId);
            sidebarTask.cancel();
            sidebarTask = null;
        }
    }

    public void startSidebarLoop(Player player, PlayerProfile profile) {
        if (sidebarTask != null) sidebarTask.cancel();

        Bukkit.getLogger().info("Starting sidebar loop for profile: " + profileId + ", player: " + player.getName());

        sidebarTask = Bukkit.getScheduler().runTaskTimer(
                plugin, // Replace if needed
                () -> {
                    PlayerProfile liveProfile = profileManager.getActiveProfile(player.getUniqueId());
                    if (liveProfile == null) return;

                    List<String> formatted = sidebarLines.stream()
                            .map(line -> applyPlaceholders(line, liveProfile))
                            .toList();

                    setSidebar(applyPlaceholders(sidebarTitle, liveProfile), formatted);
                    setTablistHeaderFooter(player, liveProfile);
                },
                0L, 100L // every 5 seconds
        );
    }

    public void setTablistHeaderFooter(Player player, PlayerProfile profile) {
        player.setPlayerListHeaderFooter(
                ColorText.format(applyPlaceholders(tabHeader, profile)),
                ColorText.format(applyPlaceholders(tabFooter, profile))
        );
    }


    public void setSidebar(String title, List<String> lines) {
        // Unregister any existing sidebar
        Objective existing = scoreboard.getObjective(DisplaySlot.SIDEBAR);
        if (existing != null) {
            existing.unregister();
        }

        // Register a new sidebar objective
        Objective sidebar = scoreboard.registerNewObjective("sidebar", "dummy", ColorText.format(title));
        sidebar.setDisplaySlot(DisplaySlot.SIDEBAR);

        // Display lines in reverse order (top → bottom = highest score → 1)
        int score = lines.size();
        for (String line : lines) {
            if (line.length() > 40) line = line.substring(0, 40); // scoreboard limit
            sidebar.getScore(ColorText.format(line)).setScore(score--);
        }
    }

    public Scoreboard getScoreboard() {
        return scoreboard;
    }

    public String getProfileId() {
        return profileId;
    }

    public String getSidebarTitle() {
        return sidebarTitle;
    }
    public List<String> getSidebarLines() {
        return sidebarLines;
    }

    public String applyPlaceholders(String input, PlayerProfile profile){
        return input
                .replace("{serverName}", "Test Server")
                .replace("{serverIp}", "test.minehut.com")
                .replace("{profileId}", profile.getProfileId())
                .replace("{rankPrefix}", profile.getRank().getPrefix())
                .replace("{coins}", String.valueOf(profile.getCoins()))
                .replace("{souls}", String.valueOf(profile.getSouls()))
                .replace("{level}", String.valueOf(profile.getLevel()))
                .replace("{xpTotal}", String.valueOf(profile.getTotalXP()));
    }
}
