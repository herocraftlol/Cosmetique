package com.tututte.cosmetics.gui;

import com.tututte.cosmetics.CosmeticsPlugin;
import com.tututte.cosmetics.integration.LoyaltyMobsHook;
import com.tututte.cosmetics.model.DeathEffectType;
import com.tututte.cosmetics.model.PlayerCosmeticData;
import com.tututte.cosmetics.model.TrailType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.UUID;

public class CosmeticsGuiListener implements Listener {

    private final CosmeticsPlugin plugin;

    public CosmeticsGuiListener(CosmeticsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof CosmeticsMenuHolder holder)) return;
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) return;
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;

        PlayerCosmeticData data = plugin.getData(player.getUniqueId());

        switch (holder.getType()) {
            case MAIN -> handleMainClick(player, clicked);
            case TRAILS -> handleTrailClick(player, clicked, data);
            case DEATH_EFFECTS -> handleDeathEffectClick(player, clicked, data);
        }
    }

    private void handleMainClick(Player player, ItemStack clicked) {
        String name = plainName(clicked);
        if (name.equalsIgnoreCase("Trails de particules")) {
            PlayerCosmeticData data = plugin.getData(player.getUniqueId());
            player.openInventory(CosmeticsMenuFactory.buildTrailsMenu(player, data));
        } else if (name.equalsIgnoreCase("Effets de mort")) {
            PlayerCosmeticData data = plugin.getData(player.getUniqueId());
            player.openInventory(CosmeticsMenuFactory.buildDeathEffectsMenu(player, data));
        }
    }

    private void handleTrailClick(Player player, ItemStack clicked, PlayerCosmeticData data) {
        String name = plainName(clicked);

        if (name.equalsIgnoreCase("Retirer mon trail")) {
            data.setEquippedTrail(TrailType.NONE);
            player.sendMessage(Component.text("Trail retire.", NamedTextColor.YELLOW));
            saveAsync(data);
            player.closeInventory();
            return;
        }

        for (TrailType trail : TrailType.values()) {
            if (trail == TrailType.NONE) continue;
            if (trail.getDisplayName().equalsIgnoreCase(name)) {
                if (!plugin.isUnlocked(player, trail)) {
                    if (tenterAchat(player, trail.getDisplayName())) {
                        data.unlockTrail(trail);
                        data.setEquippedTrail(trail);
                        data.setTrailEnabled(true);
                        saveAsync(data);
                        player.closeInventory();
                    }
                    return;
                }
                data.setEquippedTrail(trail);
                data.setTrailEnabled(true);
                player.sendMessage(Component.text("Trail \"" + trail.getDisplayName() + "\" equipe !", NamedTextColor.GREEN));
                saveAsync(data);
                player.closeInventory();
                return;
            }
        }
    }

    private void handleDeathEffectClick(Player player, ItemStack clicked, PlayerCosmeticData data) {
        String name = plainName(clicked);

        if (name.equalsIgnoreCase("Retirer mon effet de mort")) {
            data.setEquippedDeathEffect(DeathEffectType.NONE);
            player.sendMessage(Component.text("Effet de mort retire.", NamedTextColor.YELLOW));
            saveAsync(data);
            player.closeInventory();
            return;
        }

        for (DeathEffectType effect : DeathEffectType.values()) {
            if (effect == DeathEffectType.NONE) continue;
            if (effect.getDisplayName().equalsIgnoreCase(name)) {
                if (!plugin.isUnlocked(player, effect)) {
                    if (tenterAchat(player, effect.getDisplayName())) {
                        data.unlockDeathEffect(effect);
                        data.setEquippedDeathEffect(effect);
                        saveAsync(data);
                        player.closeInventory();
                    }
                    return;
                }
                data.setEquippedDeathEffect(effect);
                player.sendMessage(Component.text("Effet de mort \"" + effect.getDisplayName() + "\" equipe !", NamedTextColor.GREEN));
                saveAsync(data);
                player.closeInventory();
                return;
            }
        }
    }

    /**
     * Tente d'acheter le cosmetique nomme {@code displayName} avec les points de fidelite
     * LoyaltyMobs. Renvoie true si l'achat a reussi (le montant a ete debite) ; dans ce
     * cas c'est a l'appelant de debloquer/equiper le cosmetique et de sauvegarder les donnees.
     * Envoie lui-meme au joueur le message d'erreur ou de succes.
     */
    private boolean tenterAchat(Player player, String displayName) {
        if (!plugin.getConfig().getBoolean("shop.enabled", true) || !LoyaltyMobsHook.isDisponible()) {
            player.sendMessage(Component.text("Tu n'as pas debloque ce cosmetique.", NamedTextColor.RED));
            return false;
        }

        int cout = Math.max(0, plugin.getConfig().getInt("shop.cost-points", 1000));
        UUID uuid = player.getUniqueId();

        if (!LoyaltyMobsHook.retirerPoints(uuid, cout)) {
            int solde = LoyaltyMobsHook.getPoints(uuid);
            player.sendMessage(Component.text("Il te manque des points ! Solde : " + solde
                    + " / " + cout + " points requis.", NamedTextColor.RED));
            return false;
        }

        player.sendMessage(Component.text("Cosmetique \"" + displayName + "\" achete et equipe pour "
                + cout + " points !", NamedTextColor.GREEN));
        return true;
    }

    private void saveAsync(PlayerCosmeticData data) {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin,
                () -> plugin.getDatabaseManager().savePlayerData(data));
    }

    /** Recupere le nom affiche d'un item sans les codes couleur, pour comparaison fiable. */
    private String plainName(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null || meta.displayName() == null) return "";
        return net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
                .serialize(meta.displayName());
    }
}
