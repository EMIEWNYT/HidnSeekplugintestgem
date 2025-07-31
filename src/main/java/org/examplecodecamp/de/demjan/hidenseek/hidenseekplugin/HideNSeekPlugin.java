package org.examplecodecamp.de.demjan.hidenseek;

import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.commands.HideNSeekCommand;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.game.GameManager;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.listeners.GameLifecycleListener;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.listeners.GrapplingHookListener;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.listeners.MenuClickListener;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.listeners.PlayerConnectionListener;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.systems.ConfigManager;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.systems.CosmeticsManager;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.systems.StatsManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Logger;

public final class HideNSeekPlugin extends JavaPlugin {

    private static HideNSeekPlugin instance;
    private final Logger logger = getLogger();

    private ConfigManager configManager;
    private StatsManager statsManager;
    private CosmeticsManager cosmeticsManager;
    private GameManager gameManager;

    @Override
    public void onEnable() {
        instance = this;
        logger.info("========================================");
        logger.info("  HideNSeekDemjan wird aktiviert...");
        logger.info("  Version: " + getDescription().getVersion());
        logger.info("  Entwickler: " + getDescription().getAuthors().toString());
        logger.info("========================================");

        // 1. Manager initialisieren
        saveDefaultConfig();
        configManager = new ConfigManager(this);
        statsManager = new StatsManager(this);
        cosmeticsManager = new CosmeticsManager(this);
        gameManager = new GameManager(this);

        // 2. Konfiguration & Daten laden
        configManager.loadConfig();
        statsManager.loadAllStats();
        cosmeticsManager.loadAllCosmetics();

        // 3. Befehle registrieren
        getCommand("hidendemjan").setExecutor(new HideNSeekCommand(this));

        // 4. Event-Listener registrieren
        registerListeners();

        logger.info("HideNSeekDemjan wurde erfolgreich aktiviert!");
    }

    @Override
    public void onDisable() {
        if (gameManager.isGameRunning()) {
            gameManager.getArena().forceEndGame("Server-Neustart");
        }
        statsManager.saveAllStats();
        cosmeticsManager.saveAllCosmetics();

        logger.info("========================================");
        logger.info("  HideNSeekDemjan wurde deaktiviert.");
        logger.info("========================================");
    }

    private void registerListeners() {
        PluginManager pm = Bukkit.getPluginManager();
        pm.registerEvents(new PlayerConnectionListener(this), this);
        pm.registerEvents(new MenuClickListener(this), this);
        pm.registerEvents(new GameLifecycleListener(this), this);
        pm.registerEvents(new GrapplingHookListener(this), this);
    }

    public static HideNSeekPlugin getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public StatsManager getStatsManager() {
        return statsManager;
    }

    public CosmeticsManager getCosmeticsManager() {
        return cosmeticsManager;
    }

    public GameManager getGameManager() {
        return gameManager;
    }
}