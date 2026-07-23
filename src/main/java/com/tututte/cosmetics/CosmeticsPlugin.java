package com.tututte.cosmetics;

import com.tututte.cosmetics.commands.CosmeticsCommand;
import com.tututte.cosmetics.commands.HatCommand;
import com.tututte.cosmetics.database.DatabaseManager;
import com.tututte.cosmetics.gui.CosmeticsGuiListener;
import com.tututte.cosmetics.listeners.DeathEffectListener;
import com.tututte.cosmetics.listeners.PlayerConnectionListener;
import com.tututte.cosmetics.model.PlayerCosmeticData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CosmeticsPlugin extends JavaPlugin {

    private static CosmeticsPlugin instance;

    private DatabaseManager databaseManager;
    private final Map<UUID, PlayerCosmeticData> cache = new ConcurrentHashMap<>();
    private int trailTaskId = -1;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        this.databaseManager = new DatabaseManager(this);
        if (!databaseManager.connect()) {
            getLogger().severe("Le plugin est desactive car la connexion MySQL a echoue.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // Listeners
        getServer().getPluginManager().registerEvents(new PlayerConnectionListener(this), this);
        getServer().getPluginManager().registerEvents(new DeathEffectListener(this), this);
        getServer().getPluginManager().registerEvents(new CosmeticsGuiListener(this), this);

        // Commandes
        getCommand("cosmetics").setExecutor(new CosmeticsCommand(this));
        getCommand("hat").setExecutor(new HatCommand());

        startTrailTask();

        getLogger().info("CosmeticsPlugin active.");
    }

    @Override
    public void onDisable() {
        if (trailTaskId != -1) {
            Bukkit.getScheduler().cancelTask(trailTaskId);
        }
        // Sauvegarde synchrone de tout le cache au shutdown pour ne rien perdre
        if (databaseManager != null) {
            for (PlayerCosmeticData data : cache.values()) {
                databaseManager.savePlayerData(data);
            }
            databaseManager.close();
        }
        getLogger().info("CosmeticsPlugin desactive.");
    }

    /**
     * Tache repetee qui fait apparaitre les particules de trail pour
     * tous les joueurs en ligne ayant un trail equipe et active.
     * On utilise une tache globale plutot qu'un PlayerMoveEvent
     * pour eviter toute charge inutile sur un evenement tres frequent.
     */
    private void startTrailTask() {
        int intervalTicks = getConfig().getInt("trail-interval-ticks", 4);
        trailTaskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                PlayerCosmeticData data = cache.get(player.getUniqueId());
                if (data == null || !data.isTrailEnabled()) continue;
                if (data.getEquippedTrail() == com.tututte.cosmetics.model.TrailType.NONE) continue;
                if (!player.hasPermission(data.getEquippedTrail().getPermission())) continue;

                var loc = player.getLocation().add(0, 0.1, 0);
                player.getWorld().spawnParticle(
                        data.getEquippedTrail().getParticle(),
                        loc,
                        6, 0.3, 0.1, 0.3, 0.01
                );
            }
        }, 20L, intervalTicks);
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public Map<UUID, PlayerCosmeticData> getCache() {
        return cache;
    }

    public PlayerCosmeticData getData(UUID uuid) {
        return cache.computeIfAbsent(uuid, PlayerCosmeticData::defaultData);
    }

    public static CosmeticsPlugin getInstance() {
        return instance;
    }
}
