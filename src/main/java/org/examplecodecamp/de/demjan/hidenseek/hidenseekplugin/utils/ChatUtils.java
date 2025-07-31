package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.time.Duration;

public class ChatUtils {

    private static final String PREFIX = ChatColor.DARK_GRAY + "[" + ChatColor.AQUA + "H&S" + ChatColor.DARK_GRAY + "] " + ChatColor.GRAY;

    public static String format(String message) {
        return PREFIX + message;
    }

    public static Component formatAsComponent(String message) {
        return Component.text(PREFIX).append(Component.text(message, NamedTextColor.GRAY));
    }

    public static void broadcast(String message) {
        Bukkit.broadcastMessage(format(message));
    }

    public static void broadcastTitle(String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        Title.Times times = Title.Times.of(Duration.ofMillis(fadeIn * 50L), Duration.ofMillis(stay * 50L), Duration.ofMillis(fadeOut * 50L));
        Title t = Title.title(Component.text(ChatColor.translateAlternateColorCodes('&', title)),
                Component.text(ChatColor.translateAlternateColorCodes('&', subtitle)), times);
        Bukkit.getOnlinePlayers().forEach(p -> p.showTitle(t));
    }

    public static void sendHelpMessage(Player player) {
        player.sendMessage("§8§m----------------------------------------------------");
        player.sendMessage("                  §b§lHide and Seek Regeln");
        player.sendMessage("");
        player.sendMessage("§6§lAls Verstecker (Hider):");
        player.sendMessage("§7- Du bist unsichtbar! Nur deine Schuhe und dein Wollblock sind sichtbar.");
        player.sendMessage("§7- Finde das beste Versteck auf der Karte.");
        player.sendMessage("§7- Überlebe, bis die Zeit abläuft, um zu gewinnen!");
        player.sendMessage("");
        player.sendMessage("§c§lAls Sucher (Seeker):");
        player.sendMessage("§7- Finde und eliminiere alle Verstecker, bevor die Zeit abläuft.");
        player.sendMessage("§7- Du bist schneller und erhältst am Ende einen Kompass, der dir hilft.");
        player.sendMessage("");
        player.sendMessage("§a§lAllgemein:");
        player.sendMessage("§7- Nutze deinen Enterhaken, um dich schnell zu bewegen.");
        player.sendMessage("§7- Sammle Power-Ups für kurzzeitige Vorteile.");
        player.sendMessage("§7- Die Weltgrenze schrumpft am Ende des Spiels!");
        player.sendMessage("§8§m----------------------------------------------------");
    }
}