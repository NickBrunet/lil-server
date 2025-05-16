package com.k9lil.generators.commands;

import com.k9lil.generators.LilGenerator;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class GeneratorsReloadCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        LilGenerator plugin = LilGenerator.getInstance();
        plugin.reloadConfig();
        plugin.getGeneratorInitializer().initialize(plugin);
        sender.sendMessage("§aGenerator config and systems reloaded.");
        return true;
    }
}
