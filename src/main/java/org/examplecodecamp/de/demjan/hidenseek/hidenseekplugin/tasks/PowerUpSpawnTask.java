package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.tasks;

import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.HideNSeekPlugin;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.game.Arena;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.Random;

public class PowerUpSpawnTask extends BukkitRunnable {

    private final Arena arena;
    private final List<Location> spawnLocations;
    private final Random random = new Random();

    public PowerUpSpawnTask(HideNSeekPlugin plugin, Arena arena) {
        this.arena = arena;
        this.spawnLocations = plugin.getConfigManager().getPowerUpSpawnLocations();
    }

    @Override
    public void run() {
        if (spawnLocations.isEmpty()) return;

        Location spawnLoc = spawnLocations.get(random.nextInt(spawnLocations.size())).clone();

        // Spawn an invisible ArmorStand as a marker
        ArmorStand armorStand = (ArmorStand) spawnLoc.getWorld().spawnEntity(spawnLoc, EntityType.ARMOR_STAND);
        armorStand.setVisible(false);
        armorStand.setGravity(false);
        armorStand.setInvulnerable(true);
        armorStand.setCustomName("powerup");

        // Particle and sound effect
        new BukkitRunnable() {
            int duration = 20 * 20; // 20 seconds

            @Override
            public void run() {
                if (duration <= 0 || armorStand.isDead()) {
                    if (!armorStand.isDead()) armorStand.remove();
                    this.cancel();
                    return;
                }

                armorStand.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, armorStand.getLocation().add(0, 1, 0), 10, 0.5, 1, 0.5, 0);

                // Check for nearby players to pick up
                for (Player player : armorStand.getWorld().getPlayers()) {
                    if (arena.getGamePlayer(player) != null && arena.getGamePlayer(player).isAlive()) {
                        if (player.getLocation().distanceSquared(armorStand.getLocation()) < 2.25) { // 1.5 block radius
                            applyPowerUp(player);
                            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.5f);
                            armorStand.remove();
                            this.cancel();
                            return;
                        }
                    }
                }
                duration--;
            }
        }.runTaskTimer(HideNSeekPlugin.getInstance(), 0L, 1L);
    }

    private void applyPowerUp(Player player) {
        int effect = random.nextInt(3);
        switch(effect) {
            case 0:
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 10 * 20, 1));
                player.sendMessage(ChatUtils.format("§bPower-Up! §fDu hast Speed II für 10 Sekunden erhalten."));
                break;
            case 1:
                player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 15 * 20, 2));
                player.sendMessage(ChatUtils.format("§bPower-Up! §fDu hast Jump Boost III für 15 Sekunden erhalten."));
                break;
            case 2:
                player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 5 * 20, 2));
                player.sendMessage(ChatUtils.format("§bPower-Up! §fDu hast Regeneration III für 5 Sekunden erhalten."));
                break;
        }
    }
}