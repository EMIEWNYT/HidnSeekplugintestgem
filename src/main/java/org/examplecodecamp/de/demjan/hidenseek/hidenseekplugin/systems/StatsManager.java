package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.systems;

import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.HideNSeekPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class StatsManager {

    private final HideNSeekPlugin plugin;
    private final Map<UUID, PlayerStats> statsMap = new HashMap<>();
    private final File statsFile;
    private FileConfiguration statsConfig;

    public StatsManager(HideNSeekPlugin plugin) {
        this.plugin = plugin;
        this.statsFile = new File(plugin.getDataFolder(), "stats.yml");
        if (!statsFile.exists()) {
            plugin.saveResource("stats.yml", false);
        }
        this.statsConfig = YamlConfiguration.loadConfiguration(statsFile);
    }

    public PlayerStats getPlayerStats(Player player) {
        return statsMap.computeIfAbsent(player.getUniqueId(), k -> new PlayerStats());
    }

    public void addPoints(Player player, int amount) {
        getPlayerStats(player).addPoints(amount);
    }

    public void addWin(Player player) {
        getPlayerStats(player).incrementWins();
    }

    public void addKill(Player player) {
        getPlayerStats(player).incrementKills();
    }

    public void addSurvivedRound(Player player) {
        getPlayerStats(player).incrementSurvivedRounds();
    }

    public void loadPlayerStats(Player player) {
        UUID uuid = player.getUniqueId();
        if (statsConfig.contains(uuid.toString())) {
            PlayerStats stats = new PlayerStats();
            String path = uuid.toString() + ".";
            stats.setPoints(statsConfig.getInt(path + "points", 0));
            stats.setWins(statsConfig.getInt(path + "wins", 0));
            stats.setKills(statsConfig.getInt(path + "kills", 0));
            stats.setSurvivedRounds(statsConfig.getInt(path + "survived-rounds", 0));
            statsMap.put(uuid, stats);
        }
    }

    public void savePlayerStats(Player player) {
        UUID uuid = player.getUniqueId();
        if (statsMap.containsKey(uuid)) {
            PlayerStats stats = statsMap.get(uuid);
            String path = uuid.toString() + ".";
            statsConfig.set(path + "points", stats.getPoints());
            statsConfig.set(path + "wins", stats.getWins());
            statsConfig.set(path + "kills", stats.getKills());
            statsConfig.set(path + "survived-rounds", stats.getSurvivedRounds());
        }
    }

    public void loadAllStats() {
        this.statsConfig = YamlConfiguration.loadConfiguration(statsFile);
    }

    public void saveAllStats() {
        plugin.getServer().getOnlinePlayers().forEach(this::savePlayerStats);
        try {
            statsConfig.save(statsFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save stats.yml!");
            e.printStackTrace();
        }
    }

    public static class PlayerStats {
        private int points = 0;
        private int wins = 0;
        private int kills = 0;
        private int survivedRounds = 0;

        public int getPoints() { return points; }
        public void setPoints(int points) { this.points = points; }
        public void addPoints(int amount) { this.points += amount; }

        public int getWins() { return wins; }
        public void setWins(int wins) { this.wins = wins; }
        public void incrementWins() { this.wins++; }

        public int getKills() { return kills; }
        public void setKills(int kills) { this.kills = kills; }
        public void incrementKills() { this.kills++; }

        public int getSurvivedRounds() { return survivedRounds; }
        public void setSurvivedRounds(int survivedRounds) { this.survivedRounds = survivedRounds; }
        public void incrementSurvivedRounds() { this.survivedRounds++; }
    }
}