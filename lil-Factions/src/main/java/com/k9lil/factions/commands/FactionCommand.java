package com.k9lil.factions.commands;

import com.k9lil.core.utils.ColorUtil;
import com.k9lil.factions.LilFactions;
import com.k9lil.factions.managers.FactionManager;
import com.k9lil.factions.models.Claim;
import com.k9lil.factions.models.Faction;
import com.k9lil.factions.models.FactionMember;
import com.k9lil.factions.models.FactionRank;
import com.k9lil.profile.player.*;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;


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
            sendFactionMessage(sender, "&7Usages:");
            sendMessage(sender, "&8- &e/faction create <faction name>");
            sendMessage(sender, "&8- &e/faction invite <player>");
            sendMessage(sender, "&8- &e/faction join <faction name>");
            sendMessage(sender, "&8- &e/faction leave");
            sendMessage(sender, "&8- &e/faction kick <member>");
            sendMessage(sender, "&8- &e/faction promote <member>");
            sendMessage(sender, "&8- &e/faction demote <member>");
            sendMessage(sender, "&8- &e/faction disband");
            sendMessage(sender, "&8- &e/faction list");
            sendMessage(sender, "&8- &e/faction info <faction name>");
            sendMessage(sender, "&8- &e/faction claim &7# current location");
            sendMessage(sender, "&8- &e/faction unclaim &7# current location");
            sendMessage(sender, "&8- &e/faction claims");
            sendMessage(sender, "&8- &e/faction raid <faction name>");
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
            case "claim" -> handleClaim(player, profile, args);
            case "unclaim" -> handleUnclaim(player, profile, args);
            case "claims" -> handleClaims(player, profile, args);
            case "raid" -> handleRaid(player, profile, args);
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
            Player p = Bukkit.getPlayer(member.getPlayerUUID());
            if (p != null) {
                sendFactionMessage(p, inviterProfile.getPlayer().getName() + " &7has invited &b" + target.getName() + " &7to the faction.");
            }
        }

        // Send clickable invite message to target
        TextComponent msg = new TextComponent(ColorUtil.format(plugin.getFactionPrefix() + "&eYou have been invited to join faction &c" + faction.getName() + " &eby &c" + player.getName() + " &8[&a&lJOIN&8]"));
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

        factionManager.addMemberToFaction(profile.getProfileId(), player.getUniqueId(), faction, FactionRank.MEMBER);
        pendingInvites.remove(profileId);

        // Notify faction
        for (FactionMember member : faction.getMembers().values()) {
            Player p = Bukkit.getPlayer(member.getPlayerUUID());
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

        factionManager.removeMemberFromFaction(profile.getProfileId());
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
        factionManager.removeMemberFromFaction(targetProfile.getProfileId());

        // Notify online members
        for (FactionMember member : faction.getMembers().values()) {
            Player p = Bukkit.getPlayer(member.getPlayerUUID());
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
        sendMessage(player, ("&8- &eAre you sure you want to disband your faction?"));
        sendMessage(player, ("&8- &eType &c/faction disband &eagain within &c10 seconds &eto confirm."));
    }


    private void handleList(Player player) {
        sendFactionMessage(player, "");
        sendMessage(player, "&7List of factions:");
        for (Faction faction : factionManager.getAllFactions()) {
            sendMessage(player, ("&8- &e" + faction.getName()));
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

        sendFactionMessage(player, "&7Faction Info: &e" + faction.getName());
        sendMessage(player, "&8- &eStats:");
        sendMessage(player, "&8- &7Strength&8: &c" + faction.getTotalStrength());
        sendMessage(player, "&8- &7Claims&8: &e" + faction.getClaimCount());
        sendMessage(player, "&8- &eMembers:");
        for (var member : faction.getMembers().values()) {
            String memberName = Bukkit.getPlayer(member.getPlayerUUID()).getName();
            memberName = memberName == null ? Bukkit.getOfflinePlayer(member.getPlayerUUID()).getName() : memberName ;

            sendMessage(player, ("&8- &7" + memberName + " &8(&a&l" + member.getRank() + "&8)"));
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

    private void handleClaim(Player player, PlayerProfile profile, String[] args) {
        Faction faction = factionManager.getFactionByProfile(profile.getProfileId());
        if (faction == null) {
            sendFactionMessage(player, "&eYou are not in a faction.");
            return;
        }

        FactionRank rank = faction.getRank(profile.getProfileId());
        if (rank != FactionRank.LEADER && rank != FactionRank.TRUSTED) {
            sendFactionMessage(player, "&eOnly leaders or trusted members can claim land.");
            return;
        }

        Chunk chunk = player.getLocation().getChunk();

        // Check if already claimed
        Faction owner = factionManager.getClaimAssistant().getOwner(chunk);
        if (owner == null) { } // means chunk is unclaimed so skip next checks due to null exception
        else if (!owner.equals(faction)) {
            sendFactionMessage(player, "&eThis chunk is already claimed by &c" + owner.getName());
            return;
        }
        else if (owner.equals(faction)){
            sendFactionMessage(player, "&eYour faction already owns this chunk!");
            return;
        }

        // Check strength
        int claimCost = plugin.getClaimCost();
        int claimCount = faction.getClaimCount();
        int totalStrength = faction.getTotalStrength();
        if (totalStrength < (claimCount + 1) * claimCost) {
            sendFactionMessage(player, "&eNot enough strength to claim this chunk.");
            sendMessage(player, "&8- &7Requires: &c" + ((claimCount + 1) * claimCost));
            sendMessage(player, "&8- &7Have: &a" + totalStrength);
            return;
        }

        // Attempt claim
        boolean success = factionManager.claimChunk(faction, chunk);
        if (!success) {
            sendFactionMessage(player, "&eFailed to claim the chunk for unknown reason.");
            return;
        }

        for (var member : faction.getMembers().values()) {
            Player memberP = Bukkit.getPlayer(member.getPlayerUUID());
            if (memberP == null) continue;
            sendFactionMessage(memberP, "&eChunk &ax: " + chunk.getX() + ", z: " + chunk.getZ() + " &eclaimed &asuccessfully.");
        }
    }

    private void handleUnclaim(Player player, PlayerProfile profile, String[] args) {
        Faction faction = factionManager.getFactionByProfile(profile.getProfileId());
        if (faction == null) {
            sendFactionMessage(player, "&eYou are not in a faction.");
            return;
        }

        FactionRank rank = faction.getRank(profile.getProfileId());
        if (rank != FactionRank.LEADER && rank != FactionRank.TRUSTED) {
            sendFactionMessage(player, "&eOnly leaders or trusted members can unclaim land.");
            return;
        }

        Chunk chunk = player.getLocation().getChunk();

        // Check owner
        Faction owner = factionManager.getClaimAssistant().getOwner(chunk);
        if (owner == null) {
            sendFactionMessage(player, "&eThis chunk is not claimed by any faction.");
            return;
        }
        if (!owner.equals(faction)) {
            sendFactionMessage(player, "&eThis chunk is claimed by &c" + owner.getName() + "&e. You cannot unclaim it.");
            return;
        }

        // Attempt unclaim
        boolean success = factionManager.unclaimChunk(faction, chunk);
        if (!success) {
            sendFactionMessage(player, "&cFailed &eto unclaim the chunk for unknown reason.");
            return;
        }

        sendFactionMessage(player, "&eChunk unclaimed &asuccessfully.");
    }

    private void handleClaims(Player player, PlayerProfile profile, String[] args) {
        Faction targetFaction;

        // Check if a faction name was provided
        if (args.length >= 2) {
            String factionName = args[1];
            targetFaction = factionManager.getFactionByName(factionName);
            if (targetFaction == null) {
                sendFactionMessage(player, "&eNo faction found with name: &c" + factionName);
                return;
            }
        } else {
            targetFaction = factionManager.getFactionByProfile(profile.getProfileId());
            if (targetFaction == null) {
                sendFactionMessage(player, "&eYou are not in a faction.");
                return;
            }
        }

        Set<Claim> claims = targetFaction.getClaims();
        if (claims.isEmpty()) {
            sendFactionMessage(player, "&eFaction &c" + targetFaction.getName() + " &ehas not claimed any land.");
            return;
        }

        sendFactionMessage(player, "");
        sendMessage(player, "&7Claims of faction &c" + targetFaction.getName() + " &8(&e" + claims.size() + "&8)");

        Chunk current = player.getLocation().getChunk();
        for (Claim claim : claims) {
            String prefix = "";
            if (claim.matches(current)) {
                prefix = "&a(You are here) ";
            }
            sendMessage(player, "&8- " + prefix + "&7Chunk&8: &ex: " + claim.getX() + " z: " + claim.getZ());
        }
    }

    private void handleRaid(Player player, PlayerProfile profile, String[] args) {
        if (args.length < 2) {
            sendFactionMessage(player, "&eUsage: /faction raid <faction>");
            return;
        }

        Faction attacker = factionManager.getFactionByProfile(profile.getProfileId());
        if (attacker == null) {
            sendFactionMessage(player, "&eYou are not in a faction.");
            return;
        }

        if (attacker.getRank(profile.getProfileId()) != FactionRank.LEADER) {
            sendFactionMessage(player, "&eOnly faction leaders can initiate raids.");
            return;
        }

        String targetName = args[1];
        Faction victim = factionManager.getFactionByName(targetName);

        if (victim == null) {
            sendFactionMessage(player, "&cNo faction found with that name.");
            return;
        }

        if (attacker.equals(victim)) {
            sendFactionMessage(player, "&eYou cannot raid your own faction.");
            return;
        }

        if (factionManager.getRaidAssistant().isFactionInRaid(attacker.getId())) {
            sendFactionMessage(player, "&cYour faction is already involved in a raid.");
            return;
        }

        if (factionManager.getRaidAssistant().isFactionInRaid(victim.getId())) {
            sendFactionMessage(player, "&cThe target faction is currently in a raid.");
            return;
        }

        long raidDuration = plugin.getRaidDurationMillis(); // e.g. 5 minutes = 300_000L
        long raidCooldown = plugin.getRaidCooldownMillis(); // e.g. 10 minutes = 600_000L

        if (factionManager.getRaidAssistant().isFactionInCooldown(attacker.getId())) {
            long remaining = factionManager.getRaidAssistant().getCooldownRemainingMillis(attacker.getId());
            long minutes = (remaining + 59999) / 60000; // round up to nearest minute
            sendFactionMessage(player, "&7You must wait &c" + minutes + " minute(s) &7before starting another raid.");
            return;
        }

        boolean started = factionManager.getRaidAssistant().startRaid(attacker.getId(), victim.getId(), raidDuration, raidCooldown);
        if (!started) {
            sendFactionMessage(player, "&cFailed to start raid due to an internal error.");
            return;
        }

        for (FactionMember member : attacker.getMembers().values()) {
            Player p = Bukkit.getPlayer(member.getPlayerUUID());
            if (p != null) sendFactionMessage(p, "&cRaid started! &7You have begun raiding &c" + victim.getName());
        }

        for (FactionMember member : victim.getMembers().values()) {
            Player p = Bukkit.getPlayer(member.getPlayerUUID());
            if (p != null) sendFactionMessage(p, "&cRaid started! &7your faction is being raided by &c" + attacker.getName() + "!");
        }
    }




    // == HELPER METHODS ==

    private void sendFactionMessage(CommandSender sender, String message) {
        plugin.sendFactionMessage(sender, message);
    }

    private void sendMessage(CommandSender sender, String message){
        plugin.sendMessage(sender, message);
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

