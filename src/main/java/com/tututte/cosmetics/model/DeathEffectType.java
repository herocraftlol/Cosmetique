package com.tututte.cosmetics.model;

import org.bukkit.Material;

public enum DeathEffectType {
    NONE("none", "Aucun", Material.BARRIER),
    FIREWORK("firework", "Feu d'artifice", Material.FIREWORK_ROCKET),
    EXPLOSION("explosion", "Explosion de particules", Material.TNT),
    TOTEM("totem", "Eclat de totem", Material.TOTEM_OF_UNDYING),
    LIGHTNING_FX("lightning_fx", "Foudre (visuel, sans degats)", Material.TRIDENT);

    private final String id;
    private final String displayName;
    private final Material icon;

    DeathEffectType(String id, String displayName, Material icon) {
        this.id = id;
        this.displayName = displayName;
        this.icon = icon;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Material getIcon() {
        return icon;
    }

    public String getPermission() {
        return "cosmetics.death." + id;
    }

    public static DeathEffectType fromId(String id) {
        for (DeathEffectType t : values()) {
            if (t.id.equalsIgnoreCase(id)) {
                return t;
            }
        }
        return NONE;
    }
}
