# CosmeticsPlugin

Plugin Paper 1.21 pour gerer des cosmetiques (trails de particules, effets de mort, hats)
independamment de ton systeme de grades existant.

## Fonctionnalités

- Trails de particules (flame, heart, note, portal, witch, snow, cloud, soul)
- Effets de mort (firework, explosion, totem, lightning_fx)
- Système de hats
- **Integration LoyaltyMobs** : acheter les cosmetiques avec les points de fidelite PvP
- Stockage MySQL partagé avec HikariCP
- Menu GUI interactif

## Compilation

```bash
mvn clean package
```

Le jar final est genere dans `target/CosmeticsPlugin.jar` (HikariCP + driver MySQL sont
embarques via maven-shade-plugin, aucune autre dependance a installer sur le serveur).

### Note sur LoyaltyMobs

Le plugin utilise des stubs pour LoyaltyMobs. Pour une integration complete avec le vrai
plugin LoyaltyMobs :

1. Compilez d'abord LoyaltyMobs et copiez le jar dans `libs/LoyaltyMobs.jar`
2. Decommentez la section correspondante dans `pom.xml`
3. Supprimez la section utilisant `libs-stub/LoyaltyMobs-stub.jar`

## Configuration

Editer `plugins/CosmeticsPlugin/config.yml` apres le premier lancement :

```yaml
mysql:
  host: "localhost"
  port: 3306
  database: "minecraft"   # la meme base que ton systeme de grades
  username: "root"
  password: "..."
```

Le plugin cree automatiquement sa propre table `player_cosmetics` au demarrage.
Elle ne touche a aucune de tes tables existantes (grades, comptes, etc.).

## Lier les cosmetiques a tes packs Stripe

Chaque cosmetique correspond a une permission Bukkit, par exemple :

- `cosmetics.trail.flame`
- `cosmetics.death.totem`

La liste complete est dans `plugin.yml`. Tu peux les attribuer :

1. **Via ton systeme de grades existant** : ajoute ces permissions aux grades qui incluent
   le cosmetique (ex: le grade "VIP" obtient `cosmetics.trail.flame`).
2. **A la carte** : si tu veux vendre les cosmetiques independamment des grades (ce qui
   est recommande pour ne pas complexifier ta hierarchie de rangs), attribue la permission
   directement au joueur via LuckPerms (ou equivalent) au moment du paiement Stripe, exactement
   comme tu le fais deja pour les grades.

## Commandes

- `/cosmetics` — ouvre le menu principal (trails / effets de mort)
- `/hat` — porte l'item tenu en main sur la tete (necessite `cosmetics.hat`, donne a tous par defaut)

## Ajouter un nouveau cosmetique

1. Ajouter une entree dans l'enum `TrailType` ou `DeathEffectType`
2. Ajouter la permission correspondante dans `plugin.yml`
3. (Pour un effet de mort) ajouter le `case` correspondant dans `DeathEffectListener`

Aucune migration de base de donnees necessaire : la colonne stocke juste l'id texte
du cosmetique (ex: `"flame"`), donc les nouvelles valeurs sont geres nativement.

## Notes de perf

Les trails de particules sont geres par une seule tache repetee globale (toutes les
`trail-interval-ticks` ticks, 4 par defaut) plutot que par un `PlayerMoveEvent`, pour
eviter toute charge sur un evenement tres frequent avec beaucoup de joueurs.
