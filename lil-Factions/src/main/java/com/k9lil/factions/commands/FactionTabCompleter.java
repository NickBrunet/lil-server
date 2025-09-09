package com.k9lil.factions.commands;

import com.k9lil.profile.player.PlayerProfile;
import com.k9lil.factions.LilFactions;
import com.k9lil.factions.models.*;
import com.k9lil.factions.managers.FactionManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.*;

public class FactionTabCompleter implements TabCompleter {

    private static final List<String> SUBCOMMANDS = Arrays.asList(
            "create", "invite", "join", "kick", "leave", "list", "info", "promote", "demote", "disband", "claim", "unclaim", "claims"
    );

    private final LilFactions plugin;
    private final FactionManager factionManager;
    private final FactionCommand factionCommand;

    // You must inject this map from the invite system (e.g. from FactionCommand)
    private final Map<String, String> pendingInvites;

    public FactionTabCompleter(LilFactions plugin) {
        this.plugin = plugin;
        this.factionManager = plugin.getFactionManager();
        this.factionCommand = plugin.getFactionCommand();
        this.pendingInvites = factionCommand.getPendingInvites();
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return Collections.emptyList();

        if (args.length == 1) {
            return filter(SUBCOMMANDS, args[0]);
        }

        String sub = args[0].toLowerCase();

        if (args.length == 2) {
            switch (sub) {
                case "invite" -> {
                    return filter(getOnlineNames(), args[1]);
                }
                case "kick", "promote", "demote" -> {
                    return filter(getFactionMemberNames(player), args[1]);
                }
                case "join" -> {
                    return filter(getInvitedFaction(player), args[1]);
                }
                case "info", "claims", "raid" -> {
                    return filter(getAllFactionNames(), args[1]);
                }
            }
        }

        return Collections.emptyList();
    }

    private List<String> filter(List<String> options, String input) {
        String lower = input.toLowerCase();
        List<String> result = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase().startsWith(lower)) {
                result.add(option);
            }
        }
        return result;
    }

    private List<String> getOnlineNames() {
        List<String> names = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            names.add(player.getName());
        }
        return names;
    }

    private List<String> getFactionMemberNames(Player player) {
        PlayerProfile profile = plugin.getProfileManager().getActiveProfile(player.getUniqueId());
        if (profile == null) return Collections.emptyList();

        Faction faction = factionManager.getFactionByProfile(profile.getProfileId());
        if (faction == null) return Collections.emptyList();

        List<String> names = new ArrayList<>();
        for (FactionMember member : faction.getMembers().values()) {
            Player p = Bukkit.getPlayer(member.getPlayerUUID());
            if (p != null) {
                names.add(p.getName());
            }
        }
        return names;
    }

    private List<String> getInvitedFaction(Player player) {
        PlayerProfile profile = plugin.getProfileManager().getActiveProfile(player.getUniqueId());
        if (profile == null) return Collections.emptyList();

        String profileId = profile.getProfileId();
        if (!pendingInvites.containsKey(profileId)) return Collections.emptyList();

        return List.of(pendingInvites.get(profileId));
    }

    private List<String> getAllFactionNames() {
        return factionManager.getAllFactions().stream().map(Faction::getName).toList();
    }
}
