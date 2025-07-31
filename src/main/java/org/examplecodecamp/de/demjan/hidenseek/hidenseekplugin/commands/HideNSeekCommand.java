package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.commands;

import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.HideNSeekPlugin;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.gui.MainMenu;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class HideNSeekCommand implements CommandExecutor {

    private final HideNSeekPlugin plugin;

    public HideNSeekCommand(HideNSeekPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Dieser Befehl kann nur von Spielern ausgeführt werden.");
            return true;
        }

        // Öffne das Hauptmenü für den Spieler.
        // Das Menü wird jedes Mal neu erstellt, um aktuelle Spielinformationen anzuzeigen.
        new MainMenu(plugin, player).open();

        return true;
    }
}