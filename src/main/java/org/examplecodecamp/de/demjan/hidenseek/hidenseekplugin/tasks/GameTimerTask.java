package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.tasks;

import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.HideNSeekPlugin;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.game.Arena;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.game.Role;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.systems.ConfigManager;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.utils.ChatUtils;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.utils.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitRunnable;

public class GameTimerTask extends BukkitRunnable {

    private final Arena arena;
    private int timeLeft;
    private final int totalTime;
    private final ConfigManager cm;
    private boolean compassGiven = false;
    private final int survivalPeriod = 150; // 2:30 in seconds
    private int survivalTimer = 0;

    public GameTimerTask(HideNSeekPlugin plugin, Arena arena, int startTimeInSeconds) {
        this.arena = arena;
        this.timeLeft = startTimeInSeconds;
        this.totalTime = startTimeInSeconds;
        this.cm = plugin.getConfigManager();
    }

    @Override
    public void run() {
        if (timeLeft <= 0) {
            this.cancel();
            arena.endGame(Role.HIDER, "Die Zeit ist abgelaufen!");
            return;
        }

        // BossBar Update
        arena.getBossBar().setTitle(String.format("§cJagdphase! §f%d:%02d", timeLeft / 60, timeLeft % 60));
        arena.getBossBar().setProgress((double) timeLeft / totalTime);

        // Scoreboard Update
        arena.updateScoreboard();

        // World Border Schrumpfung
        if (timeLeft == cm.getBorderShrinkStartSeconds()) {
            World world = cm.getArenaCenter().getWorld();
            world.getWorldBorder().setSize(cm.getBorderEndRadius(), timeLeft);
            ChatUtils.broadcast("§c§lDie Weltgrenze beginnt zu schrumpfen!");
        }

        // Spieler-Tracker Kompass
        if (timeLeft <= 60 && !compassGiven) {
            arena.getPlayers().values().stream()
                    .filter(gp -> gp.getRole() == Role.SEEKER && gp.isAlive())
                    .map(gp -> Bukkit.getPlayer(gp.getUuid()))
                    .filter(java.util.Objects::nonNull)
                    .forEach(p -> {
                        p.getInventory().addItem(ItemBuilder.getPlayerTracker());
                        p.sendActionBar(ChatUtils.formatAsComponent("§cDu hast einen Kompass erhalten! Er zeigt zum nächsten Verstecker."));
                    });
            compassGiven = true;
        }

        // Kompass-Ziel aktualisieren
        if (compassGiven) {
            updateCompassTargets();
        }

        // Überlebenspunkte für Hider
        survivalTimer++;
        if (survivalTimer >= survivalPeriod) {
            survivalTimer = 0;
            arena.getLivingHiders().stream()
                    .map(Bukkit::getPlayer)
                    .filter(java.util.Objects::nonNull)
                    .forEach(hider -> {
                        HideNSeekPlugin.getInstance().getStatsManager().addSurvivedRound(hider);
                        HideNSeekPlugin.getInstance().getStatsManager().addPoints(hider, cm.getPointsPerSurvivalPeriod());
                        hider.sendMessage(ChatUtils.format("§a+5 Punkte §7fürs Überleben!"));
                    });
        }

        // Außerhalb der Border Logik
        checkOutOfBounds();

        timeLeft--;
    }

    private void updateCompassTargets() {
        arena.getPlayers().values().stream()
                .filter(gp -> gp.getRole() == Role.SEEKER && gp.isAlive())
                .map(gp -> Bukkit.getPlayer(gp.getUuid()))
                .filter(java.util.Objects::nonNull)
                .forEach(seeker -> {
                    arena.getLivingHiders().stream()
                            .map(Bukkit::getPlayer)
                            .filter(java.util.Objects::nonNull)
                            .min(java.util.Comparator.comparingDouble(hider -> hider.getLocation().distanceSquared(seeker.getLocation())))
                            .ifPresent(closestHider -> seeker.setCompassTarget(closestHider.getLocation()));
                });
    }

    private void checkOutOfBounds() {
        // Diese Logik ist eine Erweiterung und hier nicht voll implementiert,
        // da die Standard-World-Border bereits Schaden verursacht.
        // Ein Countdown wäre in einer separaten Task pro Spieler zu verwalten.
    }
}