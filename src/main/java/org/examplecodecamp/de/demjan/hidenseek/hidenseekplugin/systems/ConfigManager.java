package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.systems;

import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.HideNSeekPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ConfigManager {

    private final HideNSeekPlugin plugin;
    private FileConfiguration config;

    // Game Settings
    private int minPlayers;
    private int startCountdownSeconds;
    private int hidingDuration;
    private int huntDurationMinutes;
    private int playersForTwoSeekers;
    private int pointsPerKill;
    private int pointsPerSurvivalPeriod;
    private int pointsOnWin;

    // Arena Settings
    private Location arenaCenter;
    private double borderStartRadius;
    private double borderEndRadius;
    private int borderShrinkStartSeconds;
    private int outOfBorderEliminationSeconds;

    // Item Settings
    private int grapplingHookCooldown;

    // Power-Up Settings
    private int powerUpSpawnInterval;
    private List<Location> powerUpSpawnLocations = new ArrayList<>();

    public ConfigManager(HideNSeekPlugin plugin) {
        this.plugin = plugin;
    }

    public void loadConfig() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();

        minPlayers = config.getInt("game-settings.min-players", 2);
        startCountdownSeconds = config.getInt("game-settings.start-countdown-seconds", 5);
        hidingDuration = config.getInt("game-settings.hiding-duration-seconds", 20);
        huntDurationMinutes = config.getInt("game-settings.hunt-duration-minutes", 5);
        playersForTwoSeekers = config.getInt("game-settings.players-for-two-seekers", 6);
        pointsPerKill = config.getInt("game-settings.points.per-kill-as-seeker", 10);
        pointsPerSurvivalPeriod = config.getInt("game-settings.points.per-survival-period-as-hider", 5);
        pointsOnWin = config.getInt("game-settings.points.on-win", 25);

        loadArenaSettings();

        grapplingHookCooldown = config.getInt("grappling-hook.cooldown-seconds", 4);

        powerUpSpawnInterval = config.getInt("power-up-settings.spawn-interval-seconds", 60);
        loadPowerUpLocations();

        plugin.getLogger().info("Konfiguration erfolgreich geladen.");
    }

    private void loadArenaSettings() {
        ConfigurationSection centerSection = config.getConfigurationSection("arena-settings.center");
        if (centerSection != null) {
            String world = centerSection.getString("world", "world");
            double x = centerSection.getDouble("x", 0.5);
            double y = centerSection.getDouble("y", 100.0);
            double z = centerSection.getDouble("z", 0.5);
            float yaw = (float) centerSection.getDouble("yaw", 0.0);
            float pitch = (float) centerSection.getDouble("pitch", 0.0);
            arenaCenter = new Location(Bukkit.getWorld(world), x, y, z, yaw, pitch);
        } else {
            arenaCenter = new Location(Bukkit.getWorlds().get(0), 0.5, 100, 0.5);
        }

        borderStartRadius = config.getDouble("arena-settings.world-border.start-radius", 100.0);
        borderEndRadius = config.getDouble("arena-settings.world-border.end-radius", 25.0);
        borderShrinkStartSeconds = config.getInt("arena-settings.world-border.shrink-start-seconds-before-end", 90);
        outOfBorderEliminationSeconds = config.getInt("arena-settings.world-border.out-of-border-elimination-seconds", 10);
    }

    private void loadPowerUpLocations() {
        List<String> locationsStr = config.getStringList("power-up-settings.spawn-locations");
        powerUpSpawnLocations = locationsStr.stream().map(s -> {
            String[] parts = s.split(",");
            if (parts.length == 4) {
                return new Location(Bukkit.getWorld(parts[0]), Double.parseDouble(parts[1]), Double.parseDouble(parts[2]), Double.parseDouble(parts[3]));
            }
            return null;
        }).filter(java.util.Objects::nonNull).collect(Collectors.toList());
    }

    // Getters
    public int getMinPlayers() { return minPlayers; }
    public int getStartCountdownSeconds() { return startCountdownSeconds; }
    public int getHidingDuration() { return hidingDuration; }
    public int getHuntDurationMinutes() { return huntDurationMinutes; }
    public int getPlayersForTwoSeekers() { return playersForTwoSeekers; }
    public int getPointsPerKill() { return pointsPerKill; }
    public int getPointsPerSurvivalPeriod() { return pointsPerSurvivalPeriod; }
    public int getPointsOnWin() { return pointsOnWin; }
    public Location getArenaCenter() { return arenaCenter; }
    public double getBorderStartRadius() { return borderStartRadius; }
    public double getBorderEndRadius() { return borderEndRadius; }
    public int getBorderShrinkStartSeconds() { return borderShrinkStartSeconds; }
    public int getOutOfBorderEliminationSeconds() { return outOfBorderEliminationSeconds; }
    public int getGrapplingHookCooldown() { return grapplingHookCooldown; }
    public int getPowerUpSpawnInterval() { return powerUpSpawnInterval; }
    public List<Location> getPowerUpSpawnLocations() { return powerUpSpawnLocations; }
}