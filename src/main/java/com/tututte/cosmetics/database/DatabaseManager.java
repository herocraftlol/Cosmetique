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
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import java.util.stream.Collectors;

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
                    unlocked_trails VARCHAR(255) NOT NULL DEFAULT '',
                    unlocked_death_effects VARCHAR(255) NOT NULL DEFAULT '',
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
                )
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        }
        // Ajoute les colonnes si la table existait deja depuis avant la boutique a points
        // (MySQL 8+ : "ADD COLUMN IF NOT EXISTS" ignore l'erreur si la colonne est deja presente).
        ajouterColonneSiAbsente("unlocked_trails", "VARCHAR(255) NOT NULL DEFAULT ''");
        ajouterColonneSiAbsente("unlocked_death_effects", "VARCHAR(255) NOT NULL DEFAULT ''");
    }

    private void ajouterColonneSiAbsente(String colonne, String definition) {
        String sql = "ALTER TABLE player_cosmetics ADD COLUMN IF NOT EXISTS " + colonne + " " + definition;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.WARNING, "Impossible d'ajouter la colonne " + colonne
                    + " (peut deja exister selon ta version de MySQL) : " + e.getMessage());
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
        String select = "SELECT equipped_trail, equipped_death_effect, trail_enabled, "
                + "unlocked_trails, unlocked_death_effects FROM player_cosmetics WHERE uuid = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(select)) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TrailType trail = TrailType.fromId(rs.getString("equipped_trail"));
                    DeathEffectType death = DeathEffectType.fromId(rs.getString("equipped_death_effect"));
                    boolean enabled = rs.getBoolean("trail_enabled");
                    Set<TrailType> unlockedTrails = parseTrails(rs.getString("unlocked_trails"));
                    Set<DeathEffectType> unlockedDeaths = parseDeathEffects(rs.getString("unlocked_death_effects"));
                    return new PlayerCosmeticData(uuid, trail, death, enabled, unlockedTrails, unlockedDeaths);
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

    private Set<TrailType> parseTrails(String csv) {
        Set<TrailType> result = EnumSet.noneOf(TrailType.class);
        if (csv == null || csv.isBlank()) return result;
        for (String id : csv.split(",")) {
            TrailType trail = TrailType.fromId(id.trim());
            if (trail != TrailType.NONE) result.add(trail);
        }
        return result;
    }

    private Set<DeathEffectType> parseDeathEffects(String csv) {
        Set<DeathEffectType> result = EnumSet.noneOf(DeathEffectType.class);
        if (csv == null || csv.isBlank()) return result;
        for (String id : csv.split(",")) {
            DeathEffectType effect = DeathEffectType.fromId(id.trim());
            if (effect != DeathEffectType.NONE) result.add(effect);
        }
        return result;
    }

    /** Sauvegarde (upsert) les donnees d'un joueur. Appel async uniquement. */
    public void savePlayerData(PlayerCosmeticData data) {
        String upsert = """
                INSERT INTO player_cosmetics (uuid, equipped_trail, equipped_death_effect, trail_enabled,
                    unlocked_trails, unlocked_death_effects)
                VALUES (?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    equipped_trail = VALUES(equipped_trail),
                    equipped_death_effect = VALUES(equipped_death_effect),
                    trail_enabled = VALUES(trail_enabled),
                    unlocked_trails = VALUES(unlocked_trails),
                    unlocked_death_effects = VALUES(unlocked_death_effects)
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(upsert)) {
            ps.setString(1, data.getUuid().toString());
            ps.setString(2, data.getEquippedTrail().getId());
            ps.setString(3, data.getEquippedDeathEffect().getId());
            ps.setBoolean(4, data.isTrailEnabled());
            ps.setString(5, joinTrails(data.getUnlockedTrails()));
            ps.setString(6, joinDeathEffects(data.getUnlockedDeathEffects()));
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.WARNING, "Erreur lors de la sauvegarde des cosmetiques de " + data.getUuid(), e);
        }
    }

    private String joinTrails(Set<TrailType> trails) {
        return trails.stream().map(TrailType::getId).collect(Collectors.joining(","));
    }

    private String joinDeathEffects(Set<DeathEffectType> effects) {
        return effects.stream().map(DeathEffectType::getId).collect(Collectors.joining(","));
    }
}
