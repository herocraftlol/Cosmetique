package com.tututte.cosmetics.integration;

import fr.fidelmobs.LoyaltyMobsPlugin;
import fr.fidelmobs.data.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.util.UUID;

/**
 * Pont optionnel vers LoyaltyMobs, pour acheter les cosmetiques avec les points
 * de fidelite PvP de ce plugin (softdepend : CosmeticsPlugin reste parfaitement
 * fonctionnel si LoyaltyMobs n'est pas installe, l'achat est juste indisponible).
 */
public final class LoyaltyMobsHook {

    private LoyaltyMobsHook() {
    }

    private static LoyaltyMobsPlugin resolve() {
        Plugin plugin = Bukkit.getPluginManager().getPlugin("LoyaltyMobs");
        if (plugin != null && plugin.isEnabled() && plugin instanceof LoyaltyMobsPlugin loyaltyMobsPlugin) {
            return loyaltyMobsPlugin;
        }
        return null;
    }

    /** True si LoyaltyMobs est installe, active, et peut donc servir de boutique a points. */
    public static boolean isDisponible() {
        return resolve() != null;
    }

    /** Solde de points de fidelite du joueur, ou 0 si LoyaltyMobs est indisponible. */
    public static int getPoints(UUID uuid) {
        LoyaltyMobsPlugin plugin = resolve();
        if (plugin == null) return 0;
        return plugin.getPlayerDataManager().getPoints(uuid);
    }

    /**
     * Tente de debiter {@code cout} points au joueur. Ne modifie rien et renvoie false
     * si LoyaltyMobs est indisponible ou si le solde est insuffisant. Sauvegarde
     * immediatement les donnees LoyaltyMobs du joueur en cas de succes.
     */
    public static boolean retirerPoints(UUID uuid, int cout) {
        LoyaltyMobsPlugin plugin = resolve();
        if (plugin == null) return false;

        PlayerDataManager data = plugin.getPlayerDataManager();
        boolean ok = data.retirerPoints(uuid, cout);
        if (ok) {
            data.save(uuid);
        }
        return ok;
    }
}
