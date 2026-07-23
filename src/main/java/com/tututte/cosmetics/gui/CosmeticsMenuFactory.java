package com.tututte.cosmetics.gui;

import com.tututte.cosmetics.CosmeticsPlugin;
import com.tututte.cosmetics.model.DeathEffectType;
import com.tututte.cosmetics.model.PlayerCosmeticData;
import com.tututte.cosmetics.model.TrailType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * Construit les differents menus GUI du plugin.
 * Chaque appel cree un nouvel inventaire lie a un CosmeticsMenuHolder,
 * ce qui permet a CosmeticsGuiListener d'identifier le menu sans ambiguite.
 */
public class CosmeticsMenuFactory {

    public static Inventory buildMainMenu(Player player) {
        CosmeticsMenuHolder holder = new CosmeticsMenuHolder(CosmeticsMenuHolder.MenuType.MAIN);
        Inventory inv = Bukkit.createInventory(holder, 27, Component.text("Cosmetiques", NamedTextColor.DARK_PURPLE));
        holder.setInventory(inv);

        inv.setItem(11, namedItem(Material.BLAZE_POWDER, "Trails de particules", NamedTextColor.AQUA,
                List.of("Clique pour choisir ton trail de deplacement")));
        inv.setItem(15, namedItem(Material.TOTEM_OF_UNDYING, "Effets de mort", NamedTextColor.AQUA,
                List.of("Clique pour choisir ton effet visuel a la mort")));

        return inv;
    }

    public static Inventory buildTrailsMenu(Player player, PlayerCosmeticData data) {
        CosmeticsMenuHolder holder = new CosmeticsMenuHolder(CosmeticsMenuHolder.MenuType.TRAILS);
        Inventory inv = Bukkit.createInventory(holder, 36, Component.text("Trails de particules", NamedTextColor.DARK_PURPLE));
        holder.setInventory(inv);

        int slot = 10;
        for (TrailType trail : TrailType.values()) {
            if (trail == TrailType.NONE) continue;

            boolean unlocked = CosmeticsPlugin.getInstance().isUnlocked(player, trail);
            boolean equipped = data.getEquippedTrail() == trail;

            List<String> lore = new ArrayList<>();
            if (!unlocked) {
                lore.add("§cNon debloque");
                lore.addAll(loreAchat());
            } else if (equipped) {
                lore.add("§aEquipe");
            } else {
                lore.add("§7Clique pour equiper");
            }

            Material icon = unlocked ? trail.getIcon() : Material.GRAY_DYE;
            inv.setItem(slot, namedItem(icon, trail.getDisplayName(),
                    unlocked ? NamedTextColor.GREEN : NamedTextColor.GRAY, lore));
            slot = nextSlot(slot);
        }

        // Item "Retirer le trail"
        inv.setItem(31, namedItem(Material.BARRIER, "Retirer mon trail", NamedTextColor.RED, List.of()));

        return inv;
    }

    public static Inventory buildDeathEffectsMenu(Player player, PlayerCosmeticData data) {
        CosmeticsMenuHolder holder = new CosmeticsMenuHolder(CosmeticsMenuHolder.MenuType.DEATH_EFFECTS);
        Inventory inv = Bukkit.createInventory(holder, 36, Component.text("Effets de mort", NamedTextColor.DARK_PURPLE));
        holder.setInventory(inv);

        int slot = 10;
        for (DeathEffectType effect : DeathEffectType.values()) {
            if (effect == DeathEffectType.NONE) continue;

            boolean unlocked = CosmeticsPlugin.getInstance().isUnlocked(player, effect);
            boolean equipped = data.getEquippedDeathEffect() == effect;

            List<String> lore = new ArrayList<>();
            if (!unlocked) {
                lore.add("§cNon debloque");
                lore.addAll(loreAchat());
            } else if (equipped) {
                lore.add("§aEquipe");
            } else {
                lore.add("§7Clique pour equiper");
            }

            Material icon = unlocked ? effect.getIcon() : Material.GRAY_DYE;
            inv.setItem(slot, namedItem(icon, effect.getDisplayName(),
                    unlocked ? NamedTextColor.GREEN : NamedTextColor.GRAY, lore));
            slot = nextSlot(slot);
        }

        inv.setItem(31, namedItem(Material.BARRIER, "Retirer mon effet de mort", NamedTextColor.RED, List.of()));

        return inv;
    }

    /** Lore affichee sous "Non debloque" pour indiquer que le cosmetique est achetable avec des points. */
    private static List<String> loreAchat() {
        CosmeticsPlugin plugin = CosmeticsPlugin.getInstance();
        if (!plugin.getConfig().getBoolean("shop.enabled", true)
                || !com.tututte.cosmetics.integration.LoyaltyMobsHook.isDisponible()) {
            return List.of();
        }
        int cout = Math.max(0, plugin.getConfig().getInt("shop.cost-points", 1000));
        return List.of("§7Clique pour l'acheter : §d" + cout + " points");
    }

    /** Avance de slot en slot en sautant les bordures d'un inventaire 4 lignes. */
    private static int nextSlot(int current) {
        int next = current + 1;
        if (next % 9 == 8) next += 2; // saute la colonne de droite et retombe sur la ligne suivante
        return next;
    }

    private static ItemStack namedItem(Material material, String name, NamedTextColor color, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(name, color).decoration(TextDecoration.ITALIC, false));

        List<Component> loreComponents = new ArrayList<>();
        for (String line : lore) {
            loreComponents.add(Component.text(line).decoration(TextDecoration.ITALIC, false));
        }
        meta.lore(loreComponents);

        item.setItemMeta(meta);
        return item;
    }
}
