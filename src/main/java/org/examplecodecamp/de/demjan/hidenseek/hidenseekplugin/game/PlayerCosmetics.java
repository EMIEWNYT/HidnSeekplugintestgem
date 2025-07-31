package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.game;

import org.bukkit.Material;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;

public class PlayerCosmetics {

    private Material woolColor = Material.LIME_WOOL;
    private TrimMaterial trimMaterial = TrimMaterial.QUARTZ;
    private TrimPattern trimPattern = TrimPattern.SENTRY;

    public Material getWoolColor() { return woolColor; }
    public TrimMaterial getTrimMaterial() { return trimMaterial; }
    public TrimPattern getTrimPattern() { return trimPattern; }

    public void setWoolColor(Material woolColor) { this.woolColor = woolColor; }
    public void setTrimMaterial(TrimMaterial trimMaterial) { this.trimMaterial = trimMaterial; }
    public void setTrimPattern(TrimPattern trimPattern) { this.trimPattern = trimPattern; }

    public ArmorTrim getArmorTrim() {
        return new ArmorTrim(this.trimMaterial, this.trimPattern);
    }
}