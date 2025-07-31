package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.gui;

import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.HideNSeekPlugin;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.game.PlayerCosmetics;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.utils.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;

import java.util.List;

public class CosmeticsMenu {

    public static final String GUI_TITLE = "§8Kosmetik anpassen";
    private final Inventory inventory;
    private final Player player;
    private final PlayerCosmetics cosmetics;
    private final HideNSeekPlugin plugin;

    public CosmeticsMenu(HideNSeekPlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
        this.inventory = Bukkit.createInventory(null, 5 * 9, GUI_TITLE);
        this.cosmetics = plugin.getCosmeticsManager().getPlayerCosmetics(player);
        createMenu();
    }

    private void createMenu() {
        ItemStack filler = new ItemBuilder(Material.BLACK_STAINED_GLASS_PANE).setDisplayName(" ").build();
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, filler);
        }

        setupWoolSelection(1);
        setupTrimMaterialSelection(2);
        setupTrimPatternSelection(3);

        inventory.setItem(40, new ItemBuilder(Material.ARROW).setDisplayName("§cZurück").build());

        updatePreview();
    }

    private void setupWoolSelection(int row) {
        List<Material> wools = List.of(Material.LIME_WOOL, Material.RED_WOOL, Material.BLUE_WOOL, Material.YELLOW_WOOL, Material.ORANGE_WOOL, Material.WHITE_WOOL, Material.BLACK_WOOL, Material.CYAN_WOOL, Material.PURPLE_WOOL);
        for (int i = 0; i < wools.size(); i++) {
            Material wool = wools.get(i);
            ItemBuilder builder = new ItemBuilder(wool).setDisplayName("§a" + wool.name().replace("_WOOL", ""));
            if (cosmetics.getWoolColor() == wool) {
                builder.addGlow().setLore("§eAusgewählt");
            }
            inventory.setItem(row * 9 + i, builder.build());
        }
    }

    private void setupTrimMaterialSelection(int row) {
        List<TrimMaterial> materials = List.of(TrimMaterial.QUARTZ, TrimMaterial.IRON, TrimMaterial.GOLD, TrimMaterial.DIAMOND, TrimMaterial.EMERALD, TrimMaterial.AMETHYST, TrimMaterial.REDSTONE, TrimMaterial.LAPIS, TrimMaterial.COPPER);
        for (int i = 0; i < materials.size(); i++) {
            TrimMaterial mat = materials.get(i);
            ItemBuilder builder = new ItemBuilder(mat.getIngredient()).setDisplayName("§b" + mat.toString());
            if (cosmetics.getTrimMaterial().equals(mat)) {
                builder.addGlow().setLore("§eAusgewählt");
            }
            inventory.setItem(row * 9 + i, builder.build());
        }
    }

    private void setupTrimPatternSelection(int row) {
        List<TrimPattern> patterns = List.of(TrimPattern.SENTRY, TrimPattern.DUNE, TrimPattern.COAST, TrimPattern.WILD, TrimPattern.WARD, TrimPattern.VEX, TrimPattern.TIDE, TrimPattern.SNOUT, TrimPattern.RIB);
        for (int i = 0; i < patterns.size(); i++) {
            TrimPattern pat = patterns.get(i);
            ItemBuilder builder = new ItemBuilder(pat.getTemplate()).setDisplayName("§d" + pat.toString());
            if (cosmetics.getTrimPattern().equals(pat)) {
                builder.addGlow().setLore("§eAusgewählt");
            }
            inventory.setItem(row * 9 + i, builder.build());
        }
    }

    public void updatePreview() {
        ItemStack boots = new ItemBuilder(Material.NETHERITE_BOOTS)
                .setDisplayName("§6Vorschau")
                .setLore("§7So werden deine Schuhe", "§7im Spiel aussehen.")
                .build();

        ArmorMeta meta = (ArmorMeta) boots.getItemMeta();
        meta.setTrim(cosmetics.getArmorTrim());
        boots.setItemMeta(meta);

        inventory.setItem(4, boots);
    }

    public void open() {
        player.openInventory(inventory);
    }
}