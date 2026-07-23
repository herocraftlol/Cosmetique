package com.tututte.cosmetics.model;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

/**
 * Represente les cosmetiques actuellement equipes par un joueur, ainsi que ceux
 * qu'il a debloques en les achetant avec ses points de fidelite (LoyaltyMobs).
 * Instance mise en cache en memoire (ConcurrentHashMap dans le plugin principal)
 * et persistee en base a chaque changement.
 *
 * Note : un cosmetique peut aussi etre debloque via une permission Bukkit
 * (cosmetics.trail.<id> / cosmetics.death.<id>), typiquement liee a un grade.
 * Les deux methodes de deblocage se cumulent : voir CosmeticsPlugin#isUnlocked.
 */
public class PlayerCosmeticData {

    private final UUID uuid;
    private TrailType equippedTrail;
    private DeathEffectType equippedDeathEffect;
    private boolean trailEnabled;
    private final Set<TrailType> unlockedTrails;
    private final Set<DeathEffectType> unlockedDeathEffects;

    public PlayerCosmeticData(UUID uuid, TrailType equippedTrail, DeathEffectType equippedDeathEffect,
                               boolean trailEnabled, Set<TrailType> unlockedTrails,
                               Set<DeathEffectType> unlockedDeathEffects) {
        this.uuid = uuid;
        this.equippedTrail = equippedTrail;
        this.equippedDeathEffect = equippedDeathEffect;
        this.trailEnabled = trailEnabled;
        this.unlockedTrails = unlockedTrails != null ? unlockedTrails : EnumSet.noneOf(TrailType.class);
        this.unlockedDeathEffects = unlockedDeathEffects != null ? unlockedDeathEffects : EnumSet.noneOf(DeathEffectType.class);
    }

    public static PlayerCosmeticData defaultData(UUID uuid) {
        return new PlayerCosmeticData(uuid, TrailType.NONE, DeathEffectType.NONE, true,
                EnumSet.noneOf(TrailType.class), EnumSet.noneOf(DeathEffectType.class));
    }

    public UUID getUuid() {
        return uuid;
    }

    public TrailType getEquippedTrail() {
        return equippedTrail;
    }

    public void setEquippedTrail(TrailType equippedTrail) {
        this.equippedTrail = equippedTrail;
    }

    public DeathEffectType getEquippedDeathEffect() {
        return equippedDeathEffect;
    }

    public void setEquippedDeathEffect(DeathEffectType equippedDeathEffect) {
        this.equippedDeathEffect = equippedDeathEffect;
    }

    public boolean isTrailEnabled() {
        return trailEnabled;
    }

    public void setTrailEnabled(boolean trailEnabled) {
        this.trailEnabled = trailEnabled;
    }

    // ---- Cosmetiques achetes avec des points de fidelite ----

    public Set<TrailType> getUnlockedTrails() {
        return unlockedTrails;
    }

    public boolean hasUnlockedTrail(TrailType trail) {
        return unlockedTrails.contains(trail);
    }

    public void unlockTrail(TrailType trail) {
        unlockedTrails.add(trail);
    }

    public Set<DeathEffectType> getUnlockedDeathEffects() {
        return unlockedDeathEffects;
    }

    public boolean hasUnlockedDeathEffect(DeathEffectType effect) {
        return unlockedDeathEffects.contains(effect);
    }

    public void unlockDeathEffect(DeathEffectType effect) {
        unlockedDeathEffects.add(effect);
    }
}
