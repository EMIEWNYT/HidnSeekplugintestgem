package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.game;

import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.HideNSeekPlugin;
import org.bukkit.entity.Player;

public class GameManager {

    private final HideNSeekPlugin plugin;
    private Arena arena;

    public GameManager(HideNSeekPlugin plugin) {
        this.plugin = plugin;
        this.arena = new Arena(plugin);
    }

    public void addPlayer(Player player) {
        arena.addPlayer(player);
    }

    public void removePlayer(Player player) {
        arena.removePlayer(player);
    }

    public void attemptToStartGame() {
        arena.startGame();
    }

    public Arena getArena() {
        return arena;
    }

    public boolean isGameRunning() {
        GameState state = arena.getState();
        return state != GameState.LOBBY && state != GameState.ENDING;
    }

    public boolean isPlayerInGame(Player player) {
        return arena.getGamePlayer(player) != null;
    }
}