package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.listeners;

import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.HideNSeekPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerConnectionListener implements Listener {

    private final HideNSeekPlugin plugin;

    public PlayerConnectionListener(HideNSeekPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getStatsManager().loadPlayerStats(player);
        plugin.getCosmeticsManager().loadPlayerCosmetics(player);
        // Spieler standardmäßig in die Lobby hinzufügen, kann angepasst werden
        plugin.getGameManager().addPlayer(player);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.getGameManager().removePlayer(player);
        plugin.getStatsManager().savePlayerStats(player);
        plugin.getCosmeticsManager().savePlayerCosmetics(player);
    }
}