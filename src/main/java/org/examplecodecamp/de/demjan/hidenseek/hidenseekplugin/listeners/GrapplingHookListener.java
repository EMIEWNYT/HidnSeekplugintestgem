package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.listeners;

import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.HideNSeekPlugin;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.utils.ItemBuilder;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GrapplingHookListener implements Listener {

    private final HideNSeekPlugin plugin;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public GrapplingHookListener(HideNSeekPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerFish(PlayerFishEvent event) {
        Player player = event.getPlayer();
        if (!plugin.getGameManager().isPlayerInGame(player)) return;

        if (event.getState() == PlayerFishEvent.State.REEL_IN || event.getState() == PlayerFishEvent.State.IN_GROUND) {
            if (ItemBuilder.isGrapplingHook(player.getInventory().getItemInMainHand()) || ItemBuilder.isGrapplingHook(player.getInventory().getItemInOffHand())) {

                long cooldownTime = plugin.getConfigManager().getGrapplingHookCooldown() * 1000L;
                if (cooldowns.containsKey(player.getUniqueId())) {
                    long secondsLeft = ((cooldowns.get(player.getUniqueId()) + cooldownTime) - System.currentTimeMillis()) / 1000;
                    if (secondsLeft > 0) {
                        return; // Noch im Cooldown
                    }
                }

                cooldowns.put(player.getUniqueId(), System.currentTimeMillis());
                player.setCooldown(ItemBuilder.GRAPPLING_HOOK_MATERIAL, plugin.getConfigManager().getGrapplingHookCooldown() * 20);

                Location hookLocation = event.getHook().getLocation();
                Location playerLocation = player.getLocation();
                Vector vector = hookLocation.toVector().subtract(playerLocation.toVector());

                player.setVelocity(vector.normalize().multiply(1.8D).setY(0.8D));
            }
        }
    }
}