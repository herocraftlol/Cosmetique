package com.tututte.cosmetics.model;

import org.bukkit.Material;
import org.bukkit.Particle;

/**
 * Types de trails de particules disponibles.
 * Chaque trail est lie a une permission "cosmetics.trail.<id>".
 * Ajoute ici tes futurs cosmetiques payants sans toucher au reste du code.
 */
public enum TrailType {
    NONE("none", "Aucun", Material.BARRIER, null),
    FLAME("flame", "Flammes", Material.BLAZE_POWDER, Particle.FLAME),
    HEART("heart", "Coeurs", Material.RED_DYE, Particle.HEART),
    NOTE("note", "Notes de musique", Material.NOTE_BLOCK, Particle.NOTE),
    PORTAL("portal", "Portail", Material.OBSIDIAN, Particle.PORTAL),
    WITCH("witch", "Magie noire", Material.CAULDRON, Particle.WITCH),
    SNOW("snow", "Neige", Material.SNOWBALL, Particle.SNOWFLAKE),
    CLOUD("cloud", "Nuage", Material.WHITE_WOOL, Particle.CLOUD),
    SOUL("soul", "Ames", Material.SOUL_SAND, Particle.SOUL);

    private final String id;
    private final String displayName;
    private final Material icon;
    private final Particle particle;

    TrailType(String id, String displayName, Material icon, Particle particle) {
        this.id = id;
        this.displayName = displayName;
        this.icon = icon;
        this.particle = particle;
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

    public Particle getParticle() {
        return particle;
    }

    /** Nom de la permission Bukkit associee, ex: cosmetics.trail.flame */
    public String getPermission() {
        return "cosmetics.trail." + id;
    }

    public static TrailType fromId(String id) {
        for (TrailType t : values()) {
            if (t.id.equalsIgnoreCase(id)) {
                return t;
            }
        }
        return NONE;
    }
}
