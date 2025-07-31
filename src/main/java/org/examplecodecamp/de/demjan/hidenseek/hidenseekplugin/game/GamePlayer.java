package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.game;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public class GamePlayer {
    private final UUID uuid;
    private Role role;
    private boolean isAlive;

    public GamePlayer(Player player) {
        this.uuid = player.getUniqueId();
        this.isAlive = true;
    }

    public UUID getUuid() {
        return uuid;
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(uuid);
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isAlive() {
        return isAlive;
    }

    public void setAlive(boolean alive) {
        isAlive = alive;
    }
}