package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.systems;

import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.HideNSeekPlugin;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.game.PlayerCosmetics;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CosmeticsManager {

    private final HideNSeekPlugin plugin;
    private final Map<UUID, PlayerCosmetics> playerCosmeticsMap = new HashMap<>();
    private final File cosmeticsFile;
    private FileConfiguration cosmeticsConfig;

    public CosmeticsManager(HideNSeekPlugin plugin) {
        this.plugin = plugin;
        this.cosmeticsFile = new File(plugin.getDataFolder(), "cosmetics.yml");
        if (!cosmeticsFile.exists()) {
            plugin.saveResource("cosmetics.yml", false);
        }
        this.cosmeticsConfig = YamlConfiguration.loadConfiguration(cosmeticsFile);
    }

    public PlayerCosmetics getPlayerCosmetics(Player player) {
        return playerCosmeticsMap.computeIfAbsent(player.getUniqueId(), k -> new PlayerCosmetics());
    }

    public void loadPlayerCosmetics(Player player) {
        UUID uuid = player.getUniqueId();
        if (cosmeticsConfig.contains(uuid.toString())) {
            PlayerCosmetics cosmetics = new PlayerCosmetics();
            String path = uuid.toString() + ".";
            cosmetics.setWoolColor(Material.valueOf(cosmeticsConfig.getString(path + "wool", "LIME_WOOL")));
            cosmetics.setTrimMaterial(TrimMaterial.valueOf(cosmeticsConfig.getString(path + "trim-material", "QUARTZ").toUpperCase()));
            cosmetics.setTrimPattern(TrimPattern.valueOf(cosmeticsConfig.getString(path + "trim-pattern", "SENTRY").toUpperCase()));
            playerCosmeticsMap.put(uuid, cosmetics);
        }
    }

    public void savePlayerCosmetics(Player player) {
        UUID uuid = player.getUniqueId();
        if (playerCosmeticsMap.containsKey(uuid)) {
            PlayerCosmetics cosmetics = playerCosmeticsMap.get(uuid);
            String path = uuid.toString() + ".";
            cosmeticsConfig.set(path + "wool", cosmetics.getWoolColor().name());
            cosmeticsConfig.set(path + "trim-material", cosmetics.getTrimMaterial().toString());
            cosmeticsConfig.set(path + "trim-pattern", cosmetics.getTrimPattern().toString());
        }
    }

    public void loadAllCosmetics() {
        this.cosmeticsConfig = YamlConfiguration.loadConfiguration(cosmeticsFile);
    }

    public void saveAllCosmetics() {
        plugin.getServer().getOnlinePlayers().forEach(this::savePlayerCosmetics);
        try {
            cosmeticsConfig.save(cosmeticsFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save cosmetics.yml!");
            e.printStackTrace();
        }
    }
}