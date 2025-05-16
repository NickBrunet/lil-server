package com.k9lil.core.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import com.k9lil.core.LilCore;

public class CoreReloadCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // GET PLUGIN TO ACCESS METHODS
        LilCore plugin = LilCore.getLilCore();
        // RELOAD LIL-CORE CORE SYSTEMS
        plugin.reloadCoreConfig();
        // DISPLAY CONFIRMATION MESSAGE
        sender.sendMessage("§aConfig and core systems reloaded.");
        return true;
    }
}
