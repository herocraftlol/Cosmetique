package com.tututte.cosmetics.gui;

import com.tututte.cosmetics.CosmeticsPlugin;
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
                if (!player.hasPermission(trail.getPermission())) {
                    player.sendMessage(Component.text("Tu n'as pas debloque ce cosmetique.", NamedTextColor.RED));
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
                if (!player.hasPermission(effect.getPermission())) {
                    player.sendMessage(Component.text("Tu n'as pas debloque ce cosmetique.", NamedTextColor.RED));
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
