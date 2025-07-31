package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.listeners;

import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.HideNSeekPlugin;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.game.PlayerCosmetics;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.gui.CosmeticsMenu;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.gui.MainMenu;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.utils.ChatUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;

import java.util.Arrays;
import java.util.Optional;

public class MenuClickListener implements Listener {

    private final HideNSeekPlugin plugin;

    public MenuClickListener(HideNSeekPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        String title = event.getView().getTitle();
        Player player = (Player) event.getWhoClicked();

        if (title.equals(MainMenu.GUI_TITLE)) {
            handleMainMenuClick(event, player);
        } else if (title.equals(CosmeticsMenu.GUI_TITLE)) {
            handleCosmeticsMenuClick(event, player);
        } else if (plugin.getGameManager().isPlayerInGame(player)) {
            // Verhindert, dass Spieler im Spiel Items im Inventar bewegen
            event.setCancelled(true);
        }

        // Zuschauer Teleport-Logik
        if(plugin.getGameManager().isPlayerInGame(player) &&
                plugin.getGameManager().getArena().getGamePlayer(player).getRole() == org.examplecodecamp.de.demjan.hidenseek.HideNSeekPlugin.game.Role.SPECTATOR) {
            handleSpectatorClick(event, player);
        }
    }

    private void handleMainMenuClick(InventoryClickEvent event, Player player) {
        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;

        switch (clickedItem.getType()) {
            case EMERALD, EMERALD_BLOCK, GRAY_DYE:
                handleJoinStartClick(player);
                break;
            case NETHERITE_CHESTPLATE:
                new CosmeticsMenu(plugin, player).open();
                break;
            case BOOK:
                player.closeInventory();
                ChatUtils.sendHelpMessage(player);
                break;
            default:
                break;
        }
    }

    private void handleJoinStartClick(Player player) {
        if(plugin.getGameManager().isPlayerInGame(player)) {
            plugin.getGameManager().attemptToStartGame();
        } else {
            plugin.getGameManager().addPlayer(player);
        }
        player.closeInventory();
    }

    private void handleCosmeticsMenuClick(InventoryClickEvent event, Player player) {
        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR || !clickedItem.hasItemMeta()) return;

        PlayerCosmetics cosmetics = plugin.getCosmeticsManager().getPlayerCosmetics(player);
        boolean needsUpdate = false;

        if (clickedItem.getType() == Material.ARROW) {
            new MainMenu(plugin, player).open();
            return;
        }

        if (clickedItem.getType().name().endsWith("_WOOL")) {
            cosmetics.setWoolColor(clickedItem.getType());
            needsUpdate = true;
        }

        Optional<TrimMaterial> clickedMaterial = Arrays.stream(TrimMaterial.values()).filter(m -> m.getIngredient() == clickedItem.getType()).findFirst();
        if (clickedMaterial.isPresent()) {
            cosmetics.setTrimMaterial(clickedMaterial.get());
            needsUpdate = true;
        }

        Optional<TrimPattern> clickedPattern = Arrays.stream(TrimPattern.values()).filter(p -> p.getTemplate() == clickedItem.getType()).findFirst();
        if (clickedPattern.isPresent()) {
            cosmetics.setTrimPattern(clickedPattern.get());
            needsUpdate = true;
        }

        if (needsUpdate) {
            new CosmeticsMenu(plugin, player).open();
        }
    }

    private void handleSpectatorClick(InventoryClickEvent event, Player spectator) {
        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || clickedItem.getType() != Material.PLAYER_HEAD) return;

        SkullMeta meta = (SkullMeta) clickedItem.getItemMeta();
        if (meta == null || meta.getOwningPlayer() == null) return;

        Player target = meta.getOwningPlayer().getPlayer();
        if (target != null && target.isOnline()) {
            spectator.teleport(target.getLocation());
            spectator.sendMessage(ChatUtils.format("§7Du schaust nun §e" + target.getName() + " §7zu."));
        } else {
            spectator.sendMessage(ChatUtils.format("§cDieser Spieler ist nicht mehr online."));
        }
    }
}