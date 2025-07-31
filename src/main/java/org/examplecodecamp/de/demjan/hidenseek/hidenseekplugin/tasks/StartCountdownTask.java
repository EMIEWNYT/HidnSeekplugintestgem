package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.tasks;

import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.HideNSeekPlugin;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.game.Arena;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.utils.ChatUtils;
import org.bukkit.scheduler.BukkitRunnable;

public class StartCountdownTask extends BukkitRunnable {

    private final Arena arena;
    private int timeLeft;

    public StartCountdownTask(HideNSeekPlugin plugin, Arena arena) {
        this.arena = arena;
        this.timeLeft = plugin.getConfigManager().getStartCountdownSeconds();
    }

    @Override
    public void run() {
        if (timeLeft <= 0) {
            this.cancel();
            arena.startHidingPhase();
            return;
        }

        ChatUtils.broadcastTitle(String.format("§aDas Spiel startet in %d...", timeLeft), "", 0, 22, 0);
        timeLeft--;
    }
}