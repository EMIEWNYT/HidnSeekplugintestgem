package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.tasks;

import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.HideNSeekPlugin;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.game.Arena;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.utils.ChatUtils;
import org.bukkit.scheduler.BukkitRunnable;

public class HidingPhaseTask extends BukkitRunnable {

    private final Arena arena;
    private int timeLeft;

    public HidingPhaseTask(HideNSeekPlugin plugin, Arena arena) {
        this.arena = arena;
        this.timeLeft = plugin.getConfigManager().getHidingDuration();
        ChatUtils.broadcastTitle("§9VERSTECKPHASE!", String.format("§7Der Sucher wird in %ds freigelassen!", timeLeft), 10, 70, 20);
    }

    @Override
    public void run() {
        if (timeLeft <= 0) {
            this.cancel();
            arena.startHuntingPhase();
            return;
        }

        arena.getBossBar().setTitle(String.format("§9Versteckphase... §f%d Sekunden verbleibend", timeLeft));
        arena.getBossBar().setProgress((double) timeLeft / HideNSeekPlugin.getInstance().getConfigManager().getHidingDuration());

        timeLeft--;
    }
}