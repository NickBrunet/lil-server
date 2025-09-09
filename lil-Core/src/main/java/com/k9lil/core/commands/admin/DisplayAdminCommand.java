package com.k9lil.core.commands.admin;

import com.k9lil.core.LilCore;
import com.k9lil.core.displays.FancyTextDisplay;
import com.k9lil.core.displays.FancyTextManager;
import com.k9lil.profile.player.ProfileManager;
import org.bukkit.Location;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.*;

public class DisplayAdminCommand implements CommandExecutor {

    private final LilCore lilCore;
    private final FancyTextManager fancyTextManager;
    private final ProfileManager profileManager;

    private final String rankId;

    public DisplayAdminCommand(LilCore lilCore, String rankId) {
        this.lilCore = lilCore;
        this.fancyTextManager = lilCore.getFancyTextManager();
        this.profileManager = lilCore.getProfileManager();

        this.rankId = rankId;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players may use this command.");
            return true;
        }

        if (!profileManager.hasRank(player, rankId)) {
            lilCore.sendCoreMessage(player, "&7You must be staff rank &e" + rankId + "&7 or higher to use this command.");
            return true;
        }

        if (args.length == 0) {
            lilCore.sendCoreMessage(player, "&7Usage&8: &e/display-admin <create|remove|addtitle|removetitle|addbody|removebody|clear|scale|opacity|list> ...");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "create" -> {
                if (args.length < 3 || !args[1].equalsIgnoreCase("FancyText")) {
                    lilCore.sendCoreMessage(player, "&7Usage&8: &e/display-admin create FancyText <name>");
                    return true;
                }
                UUID id = UUID.randomUUID();
                String name = args[2];
                Location location = player.getLocation();
                location.setPitch(0);
                FancyTextDisplay display = new FancyTextDisplay(id, name, location);
                fancyTextManager.register(display);
                lilCore.sendCoreMessage(player, "&7Created FancyText display named &a" + name + " &7with ID: &a" + id);
            }
            case "remove" -> {
                if (args.length < 2) {
                    lilCore.sendCoreMessage(player, "&7Usage&8: &e/display-admin remove <name>");
                    return true;
                }
                String name = args[1];
                if (!fancyTextManager.removeByName(name)) {
                    lilCore.sendCoreMessage(player, "&cNo display found with name: &a" + name);
                    return true;
                }
                lilCore.sendCoreMessage(player, "&7Removed display: &a" + name);
            }
            case "addtitle" -> {
                if (args.length < 3) {
                    lilCore.sendCoreMessage(player, "&7Usage&8: &e/display-admin addtitle <name> <line>");
                    return true;
                }
                String name = args[1];
                String line = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
                Optional<FancyTextDisplay> opt = fancyTextManager.getByName(name);
                if (opt.isEmpty()) {
                    lilCore.sendCoreMessage(player, "&cNo display found with that name.");
                    return true;
                }
                FancyTextDisplay display = opt.get();
                display.addTitleLine(line);
                fancyTextManager.update(display);
                lilCore.sendCoreMessage(player, "&7Added title line to: &a" + name);
            }
            case "addbody" -> {
                if (args.length < 3) {
                    lilCore.sendCoreMessage(player, "&7Usage&8: &e/display-admin addbody <name> <line>");
                    return true;
                }
                String name = args[1];
                String line = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
                Optional<FancyTextDisplay> opt = fancyTextManager.getByName(name);
                if (opt.isEmpty()) {
                    lilCore.sendCoreMessage(player, "&cNo display found with that name.");
                    return true;
                }
                FancyTextDisplay display = opt.get();
                display.addBodyLine(line);
                fancyTextManager.update(display);
                lilCore.sendCoreMessage(player, "&7Added body line to: &a" + name);
            }
            case "removetitle" -> {
                if (args.length < 3) {
                    lilCore.sendCoreMessage(player, "&7Usage&8: &e/display-admin removetitle <name> <index>");
                    return true;
                }
                String name = args[1];
                int index;
                try {
                    index = Integer.parseInt(args[2]);
                } catch (NumberFormatException e) {
                    lilCore.sendCoreMessage(player, "&cIndex must be a number.");
                    return true;
                }
                Optional<FancyTextDisplay> opt = fancyTextManager.getByName(name);
                if (opt.isEmpty()) {
                    lilCore.sendCoreMessage(player, "&cNo display found with that name.");
                    return true;
                }
                FancyTextDisplay display = opt.get();
                if (index < 0 || index >= display.getTitleLines().size()) {
                    lilCore.sendCoreMessage(player, "&cInvalid index. Range is 0–" + (display.getTitleLines().size() - 1));
                    return true;
                }
                display.getTitleLines().remove(index);
                fancyTextManager.update(display);
                lilCore.sendCoreMessage(player, "&7Removed title line &a#" + index + " &7from: &a" + name);
            }
            case "removebody" -> {
                if (args.length < 3) {
                    lilCore.sendCoreMessage(player, "&7Usage&8: &e/display-admin removebody <name> <index>");
                    return true;
                }
                String name = args[1];
                int index;
                try {
                    index = Integer.parseInt(args[2]);
                } catch (NumberFormatException e) {
                    lilCore.sendCoreMessage(player, "&cIndex must be a number.");
                    return true;
                }
                Optional<FancyTextDisplay> opt = fancyTextManager.getByName(name);
                if (opt.isEmpty()) {
                    lilCore.sendCoreMessage(player, "&cNo display found with that name.");
                    return true;
                }
                FancyTextDisplay display = opt.get();
                if (index < 0 || index >= display.getBodyLines().size()) {
                    lilCore.sendCoreMessage(player, "&cInvalid index. Range is 0–" + (display.getBodyLines().size() - 1));
                    return true;
                }
                display.getBodyLines().remove(index);
                fancyTextManager.update(display);
                lilCore.sendCoreMessage(player, "&7Removed body line &a#" + index + " &7from: &a" + name);
            }

            case "clear" -> {
                if (args.length < 3 || (!args[1].equalsIgnoreCase("title") && !args[1].equalsIgnoreCase("body"))) {
                    lilCore.sendCoreMessage(player, "&7Usage&8: &e/display-admin clear <title|body> <name>");
                    return true;
                }
                String name = args[2];
                Optional<FancyTextDisplay> opt = fancyTextManager.getByName(name);
                if (opt.isEmpty()) {
                    lilCore.sendCoreMessage(player, "&cNo display found with that name.");
                    return true;
                }
                FancyTextDisplay display = opt.get();
                int cleared = 0;
                if (args[1].equalsIgnoreCase("title")) {
                    cleared = display.getTitleLines().size();
                    display.clearTitle();
                } else {
                    cleared = display.getBodyLines().size();
                    display.clearBody();
                }
                fancyTextManager.update(display);
                lilCore.sendCoreMessage(player, "&7Cleared &a" + cleared + " &7" + args[1].toLowerCase() + " lines from: &a" + name);
            }
            case "scale" -> {
                if (args.length < 3) {
                    lilCore.sendCoreMessage(player, "&7Usage&8: &e/display-admin scale <name> <float>");
                    return true;
                }
                String name = args[1];
                try {
                    float scale = Float.parseFloat(args[2]);
                    fancyTextManager.setUnifiedScale(name, scale);
                    lilCore.sendCoreMessage(player, "&7Set scale to &a" + scale + " &7for: &a" + name);
                } catch (NumberFormatException e) {
                    lilCore.sendCoreMessage(player, "&cInvalid number format.");
                }
            }
            case "opacity" -> {
                if (args.length < 3) {
                    lilCore.sendCoreMessage(player, "&7Usage&8: &e/display-admin opacity <name> <float>");
                    return true;
                }
                String name = args[1];
                try {
                    float opacity = Float.parseFloat(args[2]);
                    fancyTextManager.setOpacity(name, opacity);
                    lilCore.sendCoreMessage(player, "&7Set opacity to &a" + opacity + " &7for: &a" + name);
                } catch (NumberFormatException e) {
                    lilCore.sendCoreMessage(player, "&cInvalid number format.");
                }
            }
            case "move" -> {
                if (args.length < 2) {
                    lilCore.sendCoreMessage(player, "&7Usage&8: &e/display-admin move <name>");
                    return true;
                }
                String name = args[1];
                Optional<FancyTextDisplay> opt = fancyTextManager.getByName(name);
                if (opt.isEmpty()) {
                    lilCore.sendCoreMessage(player, "&cNo display found with that name.");
                    return true;
                }
                FancyTextDisplay display = opt.get();
                Location newLocation = player.getLocation();
                newLocation.setPitch(0); // lock pitch to 0
                display.setLocation(newLocation);
                fancyTextManager.update(display);
                lilCore.sendCoreMessage(player, "&7Moved display &a" + name + " &7to your current location.");
            }
            case "setcommand" -> {
                if (args.length < 3) {
                    lilCore.sendCoreMessage(player, "&7Usage&8: &e/display-admin setcommand <name> <command>");
                    return true;
                }
                String name = args[1];
                String commandString = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
                Optional<FancyTextDisplay> opt = fancyTextManager.getByName(name);
                if (opt.isEmpty()) {
                    lilCore.sendCoreMessage(player, "&cNo display found with that name.");
                    return true;
                }
                FancyTextDisplay display = opt.get();
                display.setClickCommand(commandString.replace("/", ""));
                fancyTextManager.update(display);
                lilCore.sendCoreMessage(player, "&7Click command set for: &a" + name);
            }

            case "list" -> {
                lilCore.sendCoreMessage(player, "&6FancyText Displays:");
                for (FancyTextDisplay display : fancyTextManager.getAll()) {
                    lilCore.sendCoreMessage(player, "&7- &a" + display.getName() + " &8(ID: " + display.getId() + ")");
                }
            }
            default -> lilCore.sendCoreMessage(player, "&cUnknown subcommand.");
        }

        return true;
    }
}
