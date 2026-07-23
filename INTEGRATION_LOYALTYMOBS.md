# Intégration boutique de points LoyaltyMobs

Ce plugin peut désormais vendre ses cosmétiques (trails + effets de mort) contre
des points de fidélité PvP gérés par le plugin **LoyaltyMobs**.

## Fonctionnement

- Un cosmétique reste débloquable comme avant via une permission Bukkit
  (`cosmetics.trail.<id>`, `cosmetics.death.<id>`), typiquement liée à un grade.
- Il peut **en plus** être débloqué en l'achetant : un clic sur un cosmétique
  verrouillé dans le menu tente automatiquement l'achat pour **1000 points**
  (configurable) via `LoyaltyMobsHook`, qui appelle
  `PlayerDataManager#retirerPoints` du plugin LoyaltyMobs.
- Un achat réussi débloque le cosmétique définitivement pour ce joueur
  (persisté en MySQL, colonnes `unlocked_trails` / `unlocked_death_effects`
  de la table `player_cosmetics`) et l'équipe immédiatement.
- Si LoyaltyMobs n'est pas installé/actif, ou si la boutique est désactivée
  dans la config, l'achat est simplement indisponible — le reste du plugin
  fonctionne normalement (softdepend, aucun crash).

## Configuration (`config.yml`)

```yaml
shop:
  enabled: true
  cost-points: 1000
```

## Étapes de build (IMPORTANT)

Le plugin cosmetics-plugin a maintenant besoin des classes de LoyaltyMobs
à la compilation (pour appeler `getPlayerDataManager()`), mais PAS au runtime
dans son propre jar (LoyaltyMobs doit tourner comme plugin séparé sur le serveur).

1. Compile d'abord LoyaltyMobs :
   ```
   cd LoyaltyMobs-source-modifie
   mvn clean package
   ```
   Le jar `target/LoyaltyMobs.jar` est généré.

2. Copie ce jar dans `cosmetics-plugin/libs/LoyaltyMobs.jar` :
   ```
   cp LoyaltyMobs-source-modifie/target/LoyaltyMobs.jar cosmetics-plugin/libs/LoyaltyMobs.jar
   ```

3. Compile cosmetics-plugin normalement :
   ```
   cd cosmetics-plugin
   mvn clean package
   ```

4. Déploie les DEUX jars sur le serveur (`plugins/LoyaltyMobs.jar` et
   `plugins/CosmeticsPlugin.jar`). L'ordre de chargement est géré
   automatiquement par le `softdepend: [LoyaltyMobs]` dans le plugin.yml
   de CosmeticsPlugin.

## Fichiers modifiés / ajoutés

- `pom.xml` — dépendance `system` vers `libs/LoyaltyMobs.jar` (exclue du shading)
- `src/main/resources/plugin.yml` — `softdepend: [LoyaltyMobs]`
- `src/main/resources/config.yml` — section `shop`
- `model/PlayerCosmeticData.java` — ajout des sets de cosmétiques achetés
- `database/DatabaseManager.java` — colonnes `unlocked_trails` / `unlocked_death_effects`
- `CosmeticsPlugin.java` — méthodes `isUnlocked(...)`
- `listeners/DeathEffectListener.java` — utilise `isUnlocked` au lieu de la permission brute
- `gui/CosmeticsMenuFactory.java` — affiche le prix sur les items verrouillés
- `gui/CosmeticsGuiListener.java` — logique d'achat au clic
- `integration/LoyaltyMobsHook.java` **(nouveau)** — pont vers LoyaltyMobs
