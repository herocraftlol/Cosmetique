package com.tututte.cosmetics.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/**
 * InventoryHolder dedie pour identifier de facon fiable nos GUIs
 * dans l'InventoryClickEvent, sans dependre du titre de l'inventaire
 * (qui peut changer) ni de comparaisons fragiles.
 *
 * C'est le meme pattern qui a resolu le souci de compatibilite
 * GUI holder rencontre sur PushArena avec Paper 1.21+.
 */
public class CosmeticsMenuHolder implements InventoryHolder {

    public enum MenuType {
        MAIN,
        TRAILS,
        DEATH_EFFECTS
    }

    private final MenuType type;
    private Inventory inventory;

    public CosmeticsMenuHolder(MenuType type) {
        this.type = type;
    }

    public MenuType getType() {
        return type;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
