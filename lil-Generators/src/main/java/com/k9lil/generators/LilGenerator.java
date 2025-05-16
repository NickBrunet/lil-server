package com.k9lil.generators;

import com.k9lil.core.LilCore;
import com.k9lil.core.listeners.ProfileLoadListener;
import com.k9lil.generators.commands.DebugGeneratorsCommand;
import com.k9lil.generators.commands.GenStatusCommand;
import com.k9lil.generators.commands.GeneratorsReloadCommand;
import com.k9lil.generators.commands.GiveGeneratorCommand;
import com.k9lil.generators.generators.GeneratorManager;
import com.k9lil.generators.items.GeneratorItemFactory;
import com.k9lil.generators.listeners.GeneratorBreakListener;
import com.k9lil.generators.listeners.GeneratorPlaceListener;
import com.k9lil.generators.storage.GeneratorStorage;
import com.k9lil.generators.utils.GeneratorInitializer;
import com.k9lil.profile.player.*;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class LilGenerator extends JavaPlugin {

    private GeneratorInitializer generatorInitializer;
    private GeneratorManager generatorManager;
    private GeneratorItemFactory generatorItemFactory;
    private ProfileManager profileManager;
    private GeneratorStorage generatorStorage;

    private static LilGenerator instance;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        // == INITIALIZE/CREATE MANAGERS ==
        generatorInitializer = new GeneratorInitializer();
        generatorManager = new GeneratorManager();
        generatorItemFactory = new GeneratorItemFactory(this);
        generatorStorage = new GeneratorStorage(this);
        profileManager = LilCore.getLilCore().getProfileManager();

        // == INITIALIZE GENERATOR CONFIG ==
        generatorInitializer.initialize(this);
        List<String> allowedWorlds = generatorInitializer.getAllowedWorlds();

        // == LOAD GENERATORS FROM FILE ==
        generatorStorage.loadAll(generatorManager, profileManager);

        // == VALIDATE GENERATORS ==
        generatorManager.validateAllGenerators(generatorInitializer.getTierData(), allowedWorlds);

        // == GENERATOR LOOP ==
        generatorInitializer.startGeneratorSystem(this, generatorManager);

        // == REGISTER GENERATOR PLACE/BREAK LISTENERS ==
        getServer().getPluginManager().registerEvents(
                new GeneratorPlaceListener(this, generatorItemFactory, generatorManager, profileManager, generatorInitializer), this);
        getServer().getPluginManager().registerEvents(
                new GeneratorBreakListener(generatorManager, generatorItemFactory), this);

        // == REGISTER PLAYER PROFILE LOADING EVENT ==
        // will fix generator linkage problems on joining/leaving
        getServer().getPluginManager().registerEvents(
                new ProfileLoadListener(LilCore.getLilCore()), this);

        // == COMMANDS ==
        getCommand("debuggens").setExecutor(new DebugGeneratorsCommand(generatorManager, profileManager));
        getCommand("givegen").setExecutor(new GiveGeneratorCommand(generatorInitializer, generatorItemFactory, profileManager));
        getCommand("generatorsreload").setExecutor(new GeneratorsReloadCommand());
        getCommand("genstatus").setExecutor(new GenStatusCommand(
                generatorManager, generatorInitializer, profileManager
        ));

    }

    @Override
    public void onDisable() {
        // == VALIDATE GENERATORS ==
        List<String> allowedWorlds = generatorInitializer.getAllowedWorlds();
        generatorManager.validateAllGenerators(generatorInitializer.getTierData(), allowedWorlds);

        // == SAVE ALL GENERATORS TO FILE ==
        if (generatorStorage != null && generatorManager != null) {
            generatorStorage.saveAll(generatorManager);
        }

        // == STOP GENERATOR LOOP ==
        if (generatorInitializer != null) {
            generatorInitializer.stopGeneratorSystem();
        }
    }

    // == Accessors if needed elsewhere ==
    public GeneratorManager getGeneratorManager() {
        return generatorManager;
    }

    public GeneratorInitializer getGeneratorInitializer() {
        return generatorInitializer;
    }

    public GeneratorItemFactory getGeneratorItemFactory() {
        return generatorItemFactory;
    }

    public ProfileManager getProfileManager() {
        return profileManager;
    }

    // Returns the current instance being used
    public static LilGenerator getInstance() {
        return instance;
    }
}
