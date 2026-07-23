package com.tututte.cosmetics.database;

import com.tututte.cosmetics.CosmeticsPlugin;
import com.tututte.cosmetics.model.DeathEffectType;
import com.tututte.cosmetics.model.PlayerCosmeticData;
import com.tututte.cosmetics.model.TrailType;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Gere la connexion a la meme base MySQL que le reste de ton infra
 * (grades, site web) mais dans une table dediee "player_cosmetics"
 * pour ne rien casser de l'existant.
 */
public class DatabaseManager {

    private final CosmeticsPlugin plugin;
    private HikariDataSource dataSource;

    public DatabaseManager(CosmeticsPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean connect() {
        var config = plugin.getConfig();
        String host = config.getString("mysql.host", "localhost");
        int port = config.getInt("mysql.port", 3306);
        String database = config.getString("mysql.database", "minecraft");
        String username = config.getString("mysql.username", "root");
        String password = config.getString("mysql.password", "");
        boolean useSSL = config.getBoolean("mysql.useSSL", false);

        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=" + useSSL + "&autoReconnect=true&characterEncoding=utf8");
        hikariConfig.setUsername(username);
        hikariConfig.setPassword(password);
        hikariConfig.setMaximumPoolSize(config.getInt("mysql.pool-size", 6));
        hikariConfig.setPoolName("CosmeticsPluginPool");
        hikariConfig.setConnectionTimeout(10000);

        try {
            this.dataSource = new HikariDataSource(hikariConfig);
            createTables();
            plugin.getLogger().info("Connexion MySQL etablie pour CosmeticsPlugin.");
            return true;
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Impossible de se connecter a la base MySQL", e);
            return false;
        }
    }

    private void createTables() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS player_cosmetics (
                    uuid VARCHAR(36) NOT NULL PRIMARY KEY,
                    equipped_trail VARCHAR(32) NOT NULL DEFAULT 'none',
                    equipped_death_effect VARCHAR(32) NOT NULL DEFAULT 'none',
                    trail_enabled BOOLEAN NOT NULL DEFAULT TRUE,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
                )
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        }
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }

    /** Charge les donnees d'un joueur, ou cree une entree par defaut si absente. Appel async uniquement. */
    public PlayerCosmeticData loadPlayerData(UUID uuid) {
        String select = "SELECT equipped_trail, equipped_death_effect, trail_enabled FROM player_cosmetics WHERE uuid = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(select)) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TrailType trail = TrailType.fromId(rs.getString("equipped_trail"));
                    DeathEffectType death = DeathEffectType.fromId(rs.getString("equipped_death_effect"));
                    boolean enabled = rs.getBoolean("trail_enabled");
                    return new PlayerCosmeticData(uuid, trail, death, enabled);
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.WARNING, "Erreur lors du chargement des cosmetiques de " + uuid, e);
        }
        // Aucune entree existante -> on insere une ligne par defaut
        PlayerCosmeticData defaultData = PlayerCosmeticData.defaultData(uuid);
        savePlayerData(defaultData);
        return defaultData;
    }

    /** Sauvegarde (upsert) les donnees d'un joueur. Appel async uniquement. */
    public void savePlayerData(PlayerCosmeticData data) {
        String upsert = """
                INSERT INTO player_cosmetics (uuid, equipped_trail, equipped_death_effect, trail_enabled)
                VALUES (?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    equipped_trail = VALUES(equipped_trail),
                    equipped_death_effect = VALUES(equipped_death_effect),
                    trail_enabled = VALUES(trail_enabled)
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(upsert)) {
            ps.setString(1, data.getUuid().toString());
            ps.setString(2, data.getEquippedTrail().getId());
            ps.setString(3, data.getEquippedDeathEffect().getId());
            ps.setBoolean(4, data.isTrailEnabled());
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.WARNING, "Erreur lors de la sauvegarde des cosmetiques de " + data.getUuid(), e);
        }
    }
}
