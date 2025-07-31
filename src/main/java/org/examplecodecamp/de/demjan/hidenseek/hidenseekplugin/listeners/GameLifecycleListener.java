package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.listeners;

import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.HideNSeekPlugin;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.game.Arena;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.PlayerInventory;

public class GameLifecycleListener implements Listener {

    private final HideNSeekPlugin plugin;

    public GameLifecycleListener(HideNSeekPlugin plugin) {
        this.plugin = plugin;
    }

    // Verhindert Block-Interaktionen
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (plugin.getGameManager().isPlayerInGame(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if (plugin.getGameManager().isPlayerInGame(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    // Verhindert Item-Drops
    @EventHandler
    public void onItemDrop(PlayerDropItemEvent event) {
        if (plugin.getGameManager().isPlayerInGame(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    // Verhindert das Öffnen von Inventaren für Zuschauer
    @EventHandler
    public void onInventoryOpen(InventoryOpenEvent event) {
        Player player = (Player) event.getPlayer();
        if (plugin.getGameManager().isPlayerInGame(player) &&
                plugin.getGameManager().getArena().getGamePlayer(player).getRole() == org.examplecodecamp.de.demjan.hidenseek.HideNSeekPlugin.game.Role.SPECTATOR) {
            if (!(event.getInventory() instanceof PlayerInventory)) {
                event.setCancelled(true);
            }
        }
    }

    // Verhindert Hunger
    @EventHandler
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (plugin.getGameManager().isPlayerInGame(player)) {
                event.setCancelled(true);
                player.setFoodLevel(20);
            }
        }
    }

    // Verarbeitet Schaden und Tod
    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (!plugin.getGameManager().isPlayerInGame(player)) return;

        Arena arena = plugin.getGameManager().getArena();
        if (arena.getState() != org.examplecodecamp.de.demjan.hidenseek.HideNSeekPlugin.game.GameState.HUNTING) {
            event.setCancelled(true);
            return;
        }

        if (event instanceof EntityDamageByEntityEvent e) {
            if (!(e.getDamager() instanceof Player damager)) {
                event.setCancelled(true); // Nur Spieler-Schaden erlauben
                return;
            }
            // Team-Schaden verhindern
            var playerRole = arena.getGamePlayer(player).getRole();
            var damagerRole = arena.getGamePlayer(damager).getRole();
            if (playerRole == damagerRole) {
                event.setCancelled(true);
                return;
            }
        }

        // Spieler stirbt
        if (player.getHealth() - event.getFinalDamage() <= 0) {
            event.setCancelled(true);
            String reason = "unbekannt";
            if (player.getKiller() != null) {
                reason = "von " + player.getKiller().getName() + " gefunden";
            } else {
                reason = "einen unglücklichen Unfall";
            }
            arena.handlePlayerDeath(player, reason, true);
        }
    }
}