package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.gui;

import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.HideNSeekPlugin;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.game.GameState;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.systems.StatsManager;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.utils.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class MainMenu {

    public static final String GUI_TITLE = "§8Hide and Seek Menü";
    private final Inventory inventory;
    private final HideNSeekPlugin plugin;
    private final Player player;

    public MainMenu(HideNSeekPlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
        this.inventory = Bukkit.createInventory(null, 3 * 9, GUI_TITLE);
        createMenuItems();
    }

    private void createMenuItems() {
        // Füll-Item
        ItemStack filler = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).setDisplayName(" ").build();
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, filler);
        }

        // Start/Join-Knopf
        boolean isInGame = plugin.getGameManager().isPlayerInGame(player);
        boolean canStart = plugin.getGameManager().getArena().getState() == GameState.LOBBY &&
                plugin.getGameManager().getArena().getPlayers().size() >= plugin.getConfigManager().getMinPlayers();

        ItemBuilder startItemBuilder;
        if (isInGame) {
            if (canStart) {
                startItemBuilder = new ItemBuilder(Material.EMERALD_BLOCK)
                        .setDisplayName("§aSpiel starten!")
                        .setLore("§7Klicke, um das Spiel zu starten.");
            } else {
                startItemBuilder = new ItemBuilder(Material.GRAY_DYE)
                        .setDisplayName("§cWarten auf Spieler...")
                        .setLore(
                                String.format("§7Es werden mindestens %d Spieler benötigt.", plugin.getConfigManager().getMinPlayers()),
                                String.format("§7Aktuell: §e%d", plugin.getGameManager().getArena().getPlayers().size())
                        );
            }
        } else {
            startItemBuilder = new ItemBuilder(Material.EMERALD)
                    .setDisplayName("§aSpiel beitreten")
                    .setLore("§7Klicke, um der nächsten Runde beizutreten.");
        }
        inventory.setItem(11, startItemBuilder.build());

        // Kosmetik anpassen
        inventory.setItem(13, new ItemBuilder(Material.NETHERITE_CHESTPLATE)
                .setDisplayName("§5Kosmetik anpassen")
                .setLore("§7Passe dein Aussehen im Spiel an!")
                .build());

        // Hilfe & Regeln
        inventory.setItem(15, new ItemBuilder(Material.BOOK)
                .setDisplayName("§eHilfe & Regeln")
                .setLore("§7Klicke, um die Spielregeln im Chat zu sehen.")
                .build());

        // Deine Statistiken
        StatsManager.PlayerStats stats = plugin.getStatsManager().getPlayerStats(player);
        List<String> lore = new ArrayList<>();
        lore.add("§7Punkte: §e" + stats.getPoints());
        lore.add("§7Siege: §e" + stats.getWins());
        lore.add("§7Gefundene Spieler: §e" + stats.getKills());
        lore.add("§7Überlebte Runden: §e" + stats.getSurvivedRounds());

        inventory.setItem(22, new ItemBuilder(Material.PLAYER_HEAD)
                .setDisplayName("§aDeine Statistiken")
                .setLore(lore)
                .setSkullOwner(player)
                .build());
    }

    public void open() {
        player.openInventory(inventory);
    }
}