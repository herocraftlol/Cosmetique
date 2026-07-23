package com.tututte.cosmetics.listeners;

import com.tututte.cosmetics.CosmeticsPlugin;
import com.tututte.cosmetics.model.DeathEffectType;
import com.tututte.cosmetics.model.PlayerCosmeticData;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Particle;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.meta.FireworkMeta;

public class DeathEffectListener implements Listener {

    private final CosmeticsPlugin plugin;

    public DeathEffectListener(CosmeticsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        PlayerCosmeticData data = plugin.getData(player.getUniqueId());
        DeathEffectType effect = data.getEquippedDeathEffect();

        if (effect == DeathEffectType.NONE) return;
        if (!player.hasPermission(effect.getPermission())) return;

        var loc = player.getLocation();
        var world = player.getWorld();

        switch (effect) {
            case FIREWORK -> {
                Firework fw = world.spawn(loc, Firework.class);
                FireworkMeta meta = fw.getFireworkMeta();
                meta.addEffect(FireworkEffect.builder()
                        .withColor(Color.RED, Color.ORANGE)
                        .with(FireworkEffect.Type.BURST)
                        .trail(true)
                        .build());
                meta.setPower(1);
                fw.setFireworkMeta(meta);
                // Detonation immediate pour un effet visuel instantane a la mort
                fw.detonate();
            }
            case EXPLOSION -> world.spawnParticle(Particle.EXPLOSION, loc, 3, 0.5, 0.5, 0.5, 0);
            case TOTEM -> world.spawnParticle(Particle.TOTEM_OF_UNDYING, loc, 40, 0.5, 1, 0.5, 0.3);
            case LIGHTNING_FX -> {
                // Foudre purement visuelle, sans degats ni impact sur le jeu (isEffect = true)
                world.strikeLightningEffect(loc);
            }
            default -> {
            }
        }
    }
}
