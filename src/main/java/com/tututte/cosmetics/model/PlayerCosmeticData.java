package com.tututte.cosmetics.model;

import java.util.UUID;

/**
 * Represente les cosmetiques actuellement equipes par un joueur.
 * Instance mise en cache en memoire (ConcurrentHashMap dans le plugin principal)
 * et persistee en base a chaque changement.
 */
public class PlayerCosmeticData {

    private final UUID uuid;
    private TrailType equippedTrail;
    private DeathEffectType equippedDeathEffect;
    private boolean trailEnabled;

    public PlayerCosmeticData(UUID uuid, TrailType equippedTrail, DeathEffectType equippedDeathEffect, boolean trailEnabled) {
        this.uuid = uuid;
        this.equippedTrail = equippedTrail;
        this.equippedDeathEffect = equippedDeathEffect;
        this.trailEnabled = trailEnabled;
    }

    public static PlayerCosmeticData defaultData(UUID uuid) {
        return new PlayerCosmeticData(uuid, TrailType.NONE, DeathEffectType.NONE, true);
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
}
