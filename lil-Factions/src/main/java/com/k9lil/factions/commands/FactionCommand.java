package com.k9lil.factions.commands;

import com.k9lil.core.utils.ColorText;
import com.k9lil.factions.LilFactions;
import com.k9lil.factions.managers.FactionManager;
import com.k9lil.factions.models.Faction;
import com.k9lil.factions.models.FactionMember;
import com.k9lil.factions.models.FactionRank;
import com.k9lil.profile.player.*;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;


public class FactionCommand implements CommandExecutor {

    private final LilFactions plugin;

    private final FactionManager factionManager;
    private final ProfileManager profileManager;

    private final Map<String, Long> disbandConfirm = new HashMap<>();
    private final Map<String, String> pendingInvites = new HashMap<>();
    private final Map<String, Long> inviteCooldowns = new HashMap<>();

    public FactionCommand(LilFactions plugin) {
        this.plugin = plugin;
        this.profileManager = plugin.getProfileManager();
        this.factionManager = plugin.getFactionManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sendFactionMessage(sender, "&eOnly players can use this command.");
            return true;
        }

        PlayerProfile profile = profileManager.getActiveProfile(player.getUniqueId());
        if (profile == null) {
            sendFactionMessage(sender, "&eNo active profile found.");
            return true;
        }

        if (args.length == 0) {
            sendFactionMessage(sender, "&e/faction <create|invite|join|leave|kick|promote|demote|disband|list|info>");
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "create" -> handleCreate(player, profile, args);
            case "invite" -> handleInvite(player, profile, args);
            case "join" -> handleJoin(player, profile, args);
            case "leave" -> handleLeave(player, profile);
            case "kick" -> handleKick(player, profile, args);
            case "promote" -> handlePromote(player, profile, args);
            case "demote" -> handleDemote(player, profile, args);
            case "disband" -> handleDisband(player, profile);
            case "list" -> handleList(player);
            case "info" -> handleInfo(player, args);
            default -> sendFactionMessage(sender, "&eUnknown subcommand.");
        }

        return true;
    }

    private void handleCreate(Player player, PlayerProfile profile, String[] args) {
        if (args.length < 2) {
            sendFactionMessage(player, "&eUsage: /faction create <name>");
            return;
        }

        if (factionManager.getFactionByProfile(profile.getProfileId()) != null) {
            sendFactionMessage(player, "&eYou are already in a faction.");
            return;
        }

        String name = args[1];
        if (factionManager.isNameTaken(name)) {
            sendFactionMessage(player, "&eThat faction name is already taken.");
            return;
        }

        Faction faction = factionManager.createFaction(name, profile);
        sendFactionMessage(player, "&eFaction &a" + name + " &ecreated!");
    }

    private void handleInvite(Player player, PlayerProfile inviterProfile, String[] args) {
        String senderId = inviterProfile.getProfileId();
        long now = System.currentTimeMillis();

        if (inviteCooldowns.containsKey(senderId)) {
            long last = inviteCooldowns.get(senderId);
            if (now - last < 30_000) {
                long remaining = (30_000 - (now - last)) / 1000;
                sendFactionMessage(player, "&eYou must wait &c" + remaining + "s &ebefore sending another invite.");
                return;
            }
        }

        // Passed cooldown — record timestamp
        inviteCooldowns.put(senderId, now);


        if (args.length < 2) {
            sendFactionMessage(player, "&eUsage: /faction invite <player>");
            return;
        }

        Faction faction = factionManager.getFactionByProfile(inviterProfile.getProfileId());
        if (faction == null) {
            sendFactionMessage(player, "&eYou are not in a faction.");
            return;
        }

        FactionRank rank = faction.getRank(inviterProfile.getProfileId());
        if (rank != FactionRank.LEADER && rank != FactionRank.TRUSTED) {
            sendFactionMessage(player, "&eOnly faction leaders or trusted members can invite.");
            return;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sendFactionMessage(player, "&ePlayer not found or not online.");
            return;
        }

        PlayerProfile targetProfile = profileManager.getActiveProfile(target.getUniqueId());
        if (targetProfile == null) {
            sendFactionMessage(player, "&ePlayer has no active profile.");
            return;
        }

        String targetId = targetProfile.getProfileId();

        if (factionManager.getFactionByProfile(targetId) != null) {
            sendFactionMessage(player, "&eThat player is already in a faction.");
            return;
        }

        pendingInvites.put(targetId, faction.getName());

        // Notify faction members
        for (FactionMember member : faction.getMembers().values()) {
            PlayerProfile prof = member.getProfile();
            Player p = Bukkit.getPlayer(prof.getUuid());
            if (p != null) {
                sendFactionMessage(p, inviterProfile.getPlayer().getName() + " &7has invited &b" + target.getName() + " &7to the faction.");
            }
        }

        // Send clickable invite message to target
        TextComponent msg = new TextComponent(ColorText.format(plugin.getFactionPrefix() + "&eYou have been invited to join faction &c" + faction.getName() + " &eby &c" + player.getName() + " &8[&a&lJOIN&8]"));
        msg.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/faction join " + faction.getName()));

        target.spigot().sendMessage(msg);
    }

    private void handleJoin(Player player, PlayerProfile profile, String[] args) {
        if (args.length < 2) {
            sendFactionMessage(player, "&eUsage: /faction join <name>");
            return;
        }

        String targetFactionName = args[1];
        String profileId = profile.getProfileId();

        if (factionManager.getFactionByProfile(profileId) != null) {
            sendFactionMessage(player, "&eYou are already in a faction.");
            return;
        }

        String invitedTo = pendingInvites.get(profileId);
        if (invitedTo == null || !invitedTo.equalsIgnoreCase(targetFactionName)) {
            sendFactionMessage(player, "&eYou do not have an invitation to that faction.");
            return;
        }

        Faction faction = factionManager.getFactionByName(targetFactionName);
        if (faction == null) {
            sendFactionMessage(player, "&cFaction not found.");
            return;
        }

        factionManager.addMemberToFaction(profile, faction, FactionRank.MEMBER);
        pendingInvites.remove(profileId);

        // Notify faction
        for (FactionMember member : faction.getMembers().values()) {
            Player p = Bukkit.getPlayer(member.getProfile().getUuid());
            if (p != null) {
                sendFactionMessage(p, "&c" + player.getName() + " &ehas joined the faction!");
            }
        }
    }

    private void handleLeave(Player player, PlayerProfile profile) {
        String profileId = profile.getProfileId();
        Faction faction = factionManager.getFactionByProfile(profileId);

        if (faction == null) {
            sendFactionMessage(player, "&eYou are not in a faction.");
            return;
        }

        FactionRank rank = faction.getRank(profileId);
        if (rank == FactionRank.LEADER) {
            sendFactionMessage(player, "&eLeaders must disband the faction to leave.");
            return;
        }

        factionManager.removeMemberFromFaction(profile);
        sendFactionMessage(player, "&eYou have left faction &c" + faction.getName());
    }


    private void handleKick(Player player, PlayerProfile kickerProfile, String[] args) {
        if (args.length < 2) {
            sendFactionMessage(player, "&eUsage: /faction kick <member>");
            return;
        }

        Faction faction = factionManager.getFactionByProfile(kickerProfile.getProfileId());
        if (faction == null) {
            sendFactionMessage(player, "&eYou are not in a faction.");
            return;
        }

        FactionRank kickerRank = faction.getRank(kickerProfile.getProfileId());
        if (kickerRank != FactionRank.LEADER && kickerRank != FactionRank.TRUSTED) {
            sendFactionMessage(player, "&eOnly leaders or trusted members can kick others.");
            return;
        }

        String targetName = args[1];
        Player targetPlayer = Bukkit.getPlayer(targetName);
        PlayerProfile targetProfile = null;

        if (targetPlayer != null) {
            targetProfile = profileManager.getActiveProfile(targetPlayer.getUniqueId());
        }

        if (targetProfile == null) {
            sendFactionMessage(player, "&eCould not find that player.");
            return;
        }

        String targetId = targetProfile.getProfileId();
        if (!faction.isMember(targetId)) {
            sendFactionMessage(player, "&eThat player is not in your faction.");
            return;
        }

        if (targetId.equals(kickerProfile.getProfileId())) {
            sendFactionMessage(player, "&eYou cannot kick yourself.");
            return;
        }

        FactionRank targetRank = faction.getRank(targetId);
        if (targetRank.ordinal() <= kickerRank.ordinal()) {
            sendFactionMessage(player, "&eYou cannot kick a member of equal or higher rank.");
            return;
        }

        // Remove member
        factionManager.removeMemberFromFaction(targetProfile);

        // Notify online members
        for (FactionMember member : faction.getMembers().values()) {
            Player p = Bukkit.getPlayer(member.getProfile().getUuid());
            if (p != null) {
                sendFactionMessage(p, "&c" + targetProfile.getPlayer().getName() + "&e has been kicked by &c" + kickerProfile.getPlayer().getName());
            }
        }

        // Notify target if online
        if (targetPlayer != null) {
            sendFactionMessage(targetPlayer, "&eYou have been kicked from faction &c" + faction.getName() + " &eby &c" + kickerProfile.getPlayer().getName());
        }
    }


    private void handleDisband(Player player, PlayerProfile profile) {
        String profileId = profile.getProfileId();
        Faction faction = factionManager.getFactionByProfile(profileId);

        if (faction == null) {
            sendFactionMessage(player, "&eYou are not in a faction.");
            return;
        }

        if (faction.getRank(profileId) != FactionRank.LEADER) {
            sendFactionMessage(player, "&eOnly the faction leader can disband.");
            return;
        }

        // Check if within 10 seconds of previous confirmation
        if (disbandConfirm.containsKey(profileId)) {
            long last = disbandConfirm.get(profileId);
            if (System.currentTimeMillis() - last <= 10_000) {
                factionManager.deleteFaction(faction);
                disbandConfirm.remove(profileId);
                sendFactionMessage(player, "&eyour faction &c" + faction.getName() + " &ehas been disbanded.");
                return;
            }
        }

        // Else: ask to confirm
        disbandConfirm.put(profileId, System.currentTimeMillis());
        sendFactionMessage(player, "&7Confirm Disband:");
        player.sendMessage(ColorText.format("&8- &eAre you sure you want to disband your faction?"));
        player.sendMessage(ColorText.format("&8- &eType &c/faction disband &eagain within &c10 seconds &eto confirm."));
    }


    private void handleList(Player player) {
        sendFactionMessage(player, "&7List of factions:");
        for (Faction faction : factionManager.getAllFactions()) {
            player.sendMessage(ColorText.format("&8- &e" + faction.getName()));
        }
    }

    private void handleInfo(Player player, String[] args) {
        if (args.length < 2) {
            sendFactionMessage(player, "&eUsage: /faction info <name>");
            return;
        }

        String name = args[1];
        Faction faction = factionManager.getFactionByName(name);
        if (faction == null) {
            sendFactionMessage(player, "&eNo faction found with that name.");
            return;
        }

        sendFactionMessage(player, "\n&7Faction Info: &e" + faction.getName());
        for (var member : faction.getMembers().values()) {
            String memberPrefix = member.getProfile().getRank().getPrefix();
            String memberName = member.getProfile().getPlayer() == null ? member.getProfile().getOfflinePlayer().getName() : member.getProfile().getPlayer().getName();
            player.sendMessage(ColorText.format("&8- &7" + memberPrefix + memberName + "&8:&e" + member.getProfile().getProfileId() + " &8(&a" + member.getRank() + "&8)"));
        }
    }

    private void handlePromote(Player sender, PlayerProfile senderProfile, String[] args) {
        if (args.length < 2) {
            sendFactionMessage(sender, "&eUsage: /faction promote <member>");
            return;
        }

        Faction faction = factionManager.getFactionByProfile(senderProfile.getProfileId());
        if (faction == null) {
            sendFactionMessage(sender, "&eYou are not in a faction.");
            return;
        }

        FactionRank senderRank = faction.getRank(senderProfile.getProfileId());
        if (senderRank != FactionRank.LEADER) {
            sendFactionMessage(sender, "&eOnly the faction leader can promote members.");
            return;
        }

        String targetName = args[1];
        Player targetPlayer =  Bukkit.getPlayer(targetName);
        PlayerProfile targetProfile = null;

        if (targetPlayer != null) {
            targetProfile = profileManager.getActiveProfile(targetPlayer.getUniqueId());
        }

        if (targetProfile == null) {
            sendFactionMessage(sender, "&eCould not find that player.");
            return;
        }

        // verified that targetProfile is not null otherwise it returned.
        String targetId = targetProfile.getProfileId();

        if (!faction.isMember(targetId)) {
            sendFactionMessage(sender, "&eThat player is not in your faction.");
            return;
        }

        FactionRank current = faction.getRank(targetId);
        FactionRank next = getNextRank(current);

        if (current == next) {
            sendFactionMessage(sender, "&e" + targetProfile.getPlayer().getName() + " &cis already the highest rank.");
            return;
        }

        faction.getMembers().get(targetId).setRank(next);
        sendFactionMessage(sender, "&ePromoted &a" + targetProfile.getPlayer().getName() + " &eto &a" + next);
    }

    private void handleDemote(Player sender, PlayerProfile senderProfile, String[] args) {
        if (args.length < 2) {
            sendFactionMessage(sender, "&eUsage: /faction demote <member>");
            return;
        }

        Faction faction = factionManager.getFactionByProfile(senderProfile.getProfileId());
        if (faction == null) {
            sendFactionMessage(sender, "&eYou are not in a faction.");
            return;
        }

        FactionRank senderRank = faction.getRank(senderProfile.getProfileId());
        if (senderRank != FactionRank.LEADER) {
            sendFactionMessage(sender, "&eOnly the faction leader can demote members.");
            return;
        }

        String targetName = args[1];
        Player targetPlayer = Bukkit.getPlayerExact(targetName);
        PlayerProfile targetProfile = null;

        if (targetPlayer != null) {
            targetProfile = profileManager.getActiveProfile(targetPlayer.getUniqueId());
        }

        if (targetProfile == null) {
            sendFactionMessage(sender, "&eCould not find that player online with an active profile.");
            return;
        }

        String targetId = targetProfile.getProfileId();

        if (!faction.isMember(targetId)) {
            sendFactionMessage(sender, "&eThat player is not in your faction.");
            return;
        }

        if (targetId.equals(senderProfile.getProfileId())) {
            sendFactionMessage(sender, "&eYou cannot demote yourself.");
            return;
        }

        FactionRank current = faction.getRank(targetId);
        FactionRank next = getPreviousRank(current);

        if (current == next) {
            sendFactionMessage(sender, "&c" + targetProfile.getPlayer().getName() + " &eis already the lowest rank.");
            return;
        }

        faction.getMembers().get(targetId).setRank(next);
        sendFactionMessage(sender, "&eDemoted &c" + targetProfile.getPlayer().getName() + " &eto &c" + next);
    }



    // == HELPER METHODS ==

    private void sendFactionMessage(CommandSender sender, String message) {
        String formatted = ColorText.format(plugin.getFactionPrefix() + message);
        sender.sendMessage(formatted);
    }


    public Map<String, String> getPendingInvites() {
        return pendingInvites;
    }

    private FactionRank getNextRank(FactionRank current) {
        return switch (current) {
            case MEMBER -> FactionRank.TRUSTED;
            case TRUSTED -> FactionRank.LEADER;
            default -> current; // Already max
        };
    }

    private FactionRank getPreviousRank(FactionRank current) {
        return switch (current) {
            case LEADER -> FactionRank.TRUSTED;
            case TRUSTED -> FactionRank.MEMBER;
            default -> current; // Already lowest
        };
    }

}

