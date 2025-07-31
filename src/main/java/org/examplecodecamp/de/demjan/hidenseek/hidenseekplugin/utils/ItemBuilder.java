package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.utils;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ItemBuilder {

    public static final Material GRAPPLING_HOOK_MATERIAL = Material.FISHING_ROD;
    private final ItemStack itemStack;
    private ItemMeta itemMeta;

    public ItemBuilder(Material material) {
        this.itemStack = new ItemStack(material);
        this.itemMeta = itemStack.getItemMeta();
    }

    public ItemBuilder setDisplayName(String name) {
        itemMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
        return this;
    }

    public ItemBuilder setLore(String... loreLines) {
        List<String> lore = Arrays.stream(loreLines)
                .map(line -> ChatColor.translateAlternateColorCodes('&', line))
                .collect(Collectors.toList());
        itemMeta.setLore(lore);
        return this;
    }

    public ItemBuilder setLore(List<String> loreLines) {
        List<String> lore = loreLines.stream()
                .map(line -> ChatColor.translateAlternateColorCodes('&', line))
                .collect(Collectors.toList());
        itemMeta.setLore(lore);
        return this;
    }

    public ItemBuilder setAmount(int amount) {
        itemStack.setAmount(amount);
        return this;
    }

    public ItemBuilder addGlow() {
        itemMeta.addEnchant(Enchantment.DURABILITY, 1, true);
        itemMeta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        return this;
    }

    public ItemBuilder setSkullOwner(Player owner) {
        if (itemStack.getType() == Material.PLAYER_HEAD && itemMeta instanceof SkullMeta skullMeta) {
            skullMeta.setOwningPlayer(owner);
        }
        return this;
    }

    public ItemStack build() {
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    // --- Static Item Getters ---

    public static ItemStack getGrapplingHook() {
        return new ItemBuilder(GRAPPLING_HOOK_MATERIAL)
                .setDisplayName("§aEnterhaken")
                .setLore("§7Zieh dich durch die Welt!")
                .build();
    }

    public static boolean isGrapplingHook(ItemStack item) {
        if (item == null || item.getType() != GRAPPLING_HOOK_MATERIAL) return false;
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.hasDisplayName() && meta.getDisplayName().equals("§aEnterhaken");
    }

    public static ItemStack getSeekerSword() {
        ItemStack sword = new ItemBuilder(Material.NETHERITE_SWORD)
                .setDisplayName("§c§lSucher-Schwert")
                .build();
        sword.addUnsafeEnchantment(Enchantment.SHARPNESS, 255);
        ItemMeta meta = sword.getItemMeta();
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        sword.setItemMeta(meta);
        return sword;
    }

    public static ItemStack getPlayerTracker() {
        return new ItemBuilder(Material.COMPASS)
                .setDisplayName("§cSpieler-Tracker")
                .addGlow()
                .build();
    }
}