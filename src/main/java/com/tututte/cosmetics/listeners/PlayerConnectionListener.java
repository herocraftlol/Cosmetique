package com.tututte.cosmetics.listeners;

import com.tututte.cosmetics.CosmeticsPlugin;
import com.tututte.cosmetics.model.PlayerCosmeticData;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerConnectionListener implements Listener {

    private final CosmeticsPlugin plugin;

    public PlayerConnectionListener(CosmeticsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        var uuid = event.getPlayer().getUniqueId();
        // Chargement async pour ne pas bloquer le thread principal (I/O MySQL)
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            PlayerCosmeticData data = plugin.getDatabaseManager().loadPlayerData(uuid);
            plugin.getCache().put(uuid, data);
        });
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        var uuid = event.getPlayer().getUniqueId();
        PlayerCosmeticData data = plugin.getCache().remove(uuid);
        if (data != null) {
            plugin.getServer().getScheduler().runTaskAsynchronously(plugin,
                    () -> plugin.getDatabaseManager().savePlayerData(data));
        }
    }
}
