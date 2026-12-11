# Wiki Rustling Spots

> **Documentation ciblée :** Rustling Spots **v6.1** pour Minecraft **1.21.1** et Cobblemon **1.8.0+**.
>
> English: [rustling-spots-wiki.md](./rustling-spots-wiki.md)

---

## Présentation

**Rustling Spots** est un mod d'exploration pour Cobblemon inspiré du système d'herbes frémissantes de **Pokémon Noir & Blanc**.

Il ajoute des spots temporaires dynamiques autour des joueurs pendant l'exploration. Les spots sont représentés directement dans le monde avec des effets visuels et peuvent déclencher une **rencontre Cobblemon**, du **loot thématique**, une **récompense shiny**, ou un **résultat vide** optionnel selon la configuration.

Rustling Spots ne modifie **pas** la génération du monde, ce qui permet de l'ajouter sans régénérer une sauvegarde existante.

---

## Fonctionnalités principales

### Événements dynamiques d'exploration

- Apparition temporaire de spots autour des joueurs pendant l'exploration
- Particules visuelles pour signaler leur présence
- Rencontres Pokémon via Cobblemon
- Loot thématique selon la famille du spot
- Spots temporaires supprimés après interaction ou nettoyage de cycle de vie
- Les addons peuvent créer un spot à une position donnée et recevoir ses événements de cycle de vie
- Les définitions external-only restent exclues des apparitions naturelles tant qu'un addon ne les déclenche pas
- Aucun besoin de régénérer les mondes existants

### Familles de spots intégrées

Rustling Spots comprend **12 familles intégrées**. Chacune possède sa propre identité visuelle, ses règles de surface, ses particules, ses pools Pokémon et ses pools de loot.

| Famille | Surface typique par défaut | Thématique |
| --- | --- | --- |
| **Grass** | `grass_block`, `dirt_path`, petites fleurs | Rencontres classiques d'extérieur |
| **Sand** | `sand`, `red_sand` | Espèces désertiques, fossiles et loot sec |
| **Water** | Eau source avec espace libre au-dessus | Pokémon aquatiques et récompenses liées à l'eau |
| **Underwater** | Eau source sous la surface, à toute profondeur | Pokémon capables de respirer et nager sous l'eau, signalés par des bulles |
| **Snow** | `snow`, `snow_block`, `powder_snow` | Rencontres et récompenses glaciales |
| **Leaves** | Blocs taggés `#leaves`, y compris les poches d'air dans les canopées | Rencontres forestières, spots dans les arbres et spores discrètes |
| **Cave** | Surfaces de pierre ou de deepslate en grotte | Exploration souterraine et loot minier |
| **Geode** | Améthyste bourgeonnante exposée dans les géodes souterraines | Rencontres cristallines, carillon d'améthyste et particules vanilla |
| **Flying** | Air libre sous le ciel | Rencontres aériennes et zones en hauteur |
| **NetherFlamme** | `netherrack` ou lave source | Feu et récompenses thématiques du Nether |
| **SoulFlame** | `soul_sand`, `soul_soil` | Ambiance sombre, spectrale et liée aux âmes |
| **End** | End Stone, End Stone Bricks et Purpur dans l'End vanilla | Rencontres cosmiques, particules de portail vanilla et étincelles d'End Rod |

Chaque famille peut être activée, désactivée ou rééquilibrée via configuration.

La recherche de spots **Underwater** est systématique lorsque les yeux du joueur sont sous l'eau. Elle est aussi tentée lors de 10 % des tentatives de spawn normales par défaut lorsque le joueur est hors de l'eau; les propriétaires du serveur peuvent régler cette probabilité de 0 à 100 % dans les paramètres généraux. Si aucun emplacement sous-marin ne convient, la recherche de canopée, de surface ou de grotte continue. Le spot peut se trouver dans n'importe quel bloc d'eau source immergé à portée, sans bande de profondeur fixe. Le pool par défaut contient 126 Pokémon dont les assets vérifiés dans Cobblemon 1.8.3 permettent de respirer et nager sous l'eau, y compris les 64 espèces amphibies. Ces spots affichent des bulles et n'ont pas l'ombre plate des spots de surface.

Les spots **End** apparaissent uniquement dans la dimension vanilla de l'End. Ils peuvent se poser sur de l'End Stone, des briques d'End Stone ou du Purpur lorsque le sol est sûr; les vérifications normales rejettent les emplacements au-dessus du vide. L'animation reprend les deux impulsions ascendantes du spot Grass, avec une ascension plus marquée des particules vanilla de téléportation Enderman (`PORTAL`), de portail inversé évoquant le chorus (`REVERSE_PORTAL`), de souffle du dragon (`DRAGON_BREATH`) et des étincelles d'End Rod. Les spots End affichent la même ombre douce que les autres familles.

Les spots **Geode** apparaissent dans les géodes souterraines de l'Overworld, au-dessus d'améthyste bourgeonnante exposée avec assez d'espace libre. Ce bloc vanilla impossible à déplacer ancre les spots dans les géodes générées. L'animation reprend les deux impulsions ascendantes du spot Grass avec des particules d'enchantement vanilla, accompagnées de quelques particules Witch et End Rod mieux réparties autour du spot. La famille possède son pool de Pokémon minéraux, le carillon d'améthyste et des récompenses liées aux cristaux, ainsi que la même ombre douce que les autres familles.

Quand le joueur explore sous terre dans l'Overworld, le mod recherche une géode à chaque tentative de spawn et privilégie le spot **Geode** s'il en trouve une à portée. Le spot **Cave** sert de repli si aucune géode convenable n'est trouvée. Les spots de surface et de canopée restent possibles comme solution de repli occasionnelle (10 % des recherches souterraines).

---

## Fonctionnement en jeu

Une interaction typique fonctionne comme ceci :

1. Un Rustling Spot apparaît à proximité d'un joueur pendant l'exploration.
2. Des particules indiquent sa position.
3. Le joueur s'approche et interagit avec le spot.
4. Le spot se résout en rencontre Cobblemon, loot thématique, résultat vide, ou autre résultat configuré.
5. Le spot est consommé puis supprimé.

Le cycle de vie comprend aussi des limites et du nettoyage côté serveur :

- durée de vie limitée
- suppression après interaction
- suppression possible lorsque les joueurs ne sont plus à proximité
- limites par joueur et globales pour éviter l'accumulation
- depuis la v4.3, les spots actifs sont resynchronisés après connexion, respawn et changement de dimension

### Valeurs par défaut importantes

| Réglage | Valeur par défaut |
| --- | --- |
| Rayon des spots autour du joueur | `200` blocs |
| Distance minimale entre deux spots | `16` blocs |
| Maximum de spots par joueur | `8` |
| Maximum de spots sur le serveur | `64` |
| Durée de vie d'un spot | `6000` ticks, environ 5 minutes |
| Rayon d'interaction | `2` blocs |
| Tolérance verticale d'interaction | `3` blocs |

---

## Récompenses et variantes

Un spot ne se limite pas à un simple spawn Pokémon.

### Résultats possibles

- **Rencontre Cobblemon**
- **Loot thématique**
- **Spot vide** si activé
- **Spot shiny** avec annonce globale optionnelle

### Réglages importants par défaut

| Option | Valeur par défaut |
| --- | --- |
| Chance d'un spot shiny | `0.0025`, soit 0,25 % |
| Annonce globale des découvertes shiny | `true` |
| Spots vides activés | `true` |
| Chance d'un spot vide | `0.02`, soit 2 % |
| Chance de rencontre Pokémon | `0.35`, soit 35 % |
| Niveau Pokémon minimum | `5` |
| Niveau Pokémon maximum | `75` |
| Chance shiny Pokémon par défaut | `0.01`, soit 1 % |
| Récompenses multiples | désactivées par défaut |

Un spot shiny force un résultat shiny lorsque le type de récompense le permet et peut annoncer la découverte au serveur si les annonces globales sont activées.

---

## Configuration

Tous les réglages normaux sont désormais disponibles uniquement dans l'écran **Cloth Config** en jeu.

- Sur Fabric, installez Mod Menu puis ouvrez **Rustling Spots > Configure**.
- Sur NeoForge, ouvrez **Mods > Rustling Spots > Config**.
- Les préférences client sont toujours modifiables.
- Les réglages serveur sont modifiables uniquement par le propriétaire du monde local ou un opérateur de niveau 2.
- La sauvegarde applique immédiatement les réglages serveur.

L'écran contient les catégories Client, Général, Pokémon, Récompenses et sons, et Familles de spots. Cloth Config contrôle les limites numériques avant la sauvegarde, puis le serveur vérifie à nouveau chaque valeur reçue.

Les anciens réglages JSON de la v4.x sont chargés et conservés automatiquement pendant la mise à jour. Ils restent sur le disque uniquement comme format de stockage interne du mod ; leur modification manuelle n'est plus la méthode supportée. Les pools Pokémon, pools de loot, données de surface/biome et spots custom par datapack restent du contenu avancé piloté par les données, pas des réglages ordinaires.

La catégorie Général expose une blacklist de dimensions séparées par des virgules. En JSON, elle s'appelle `blacklisted_dimensions` dans `config/rustlingspots/rustlingspots-server.json`; utilisez un ID exact ou un wildcard de namespace. La liste est vide par défaut : CobbleSafari n'est donc pas bloqué automatiquement. Pour exclure toutes ses dimensions :

```json
"blacklisted_dimensions": ["cobblesafari:*"]
```

Une exclusion explicite est prioritaire sur l'option Raid Dens existante. Les définitions naturelles, commandes admin et créations par API addon suivent la même politique. Après reload, les spots actifs dans les dimensions nouvellement exclues sont supprimés et les clients reçoivent le paquet de suppression habituel.

Les règles de biome des familles intégrées utilisent `config/rustlingspots/biome_tags/<family>.json`, format version 2. Avec `replace: true`, seuls les IDs/tags de `values` sont autorisés; une liste vide n'autorise aucun biome. `replace: false` ajoute ces entrées aux biomes intégrés de la famille. Les anciens fichiers non vides sont migrés en remplacement afin de préserver leur liste autorisée. La première sauvegarde utilise `<family>.json.v1.bak`; si elle existe déjà, des suffixes numérotés comme `<family>.json.v1.2.bak` sont utilisés. Un ancien fichier vide est marqué explicitement comme sans restriction pour garder son ancien comportement. Les fichiers mal formés bloquent la famille; les entrées invalides sont journalisées et ignorées sans supprimer le fichier. Les IDs/tags moddés valides sont conservés même si le mod est absent. Underwater hérite des biomes intégrés de Water.

Les spots Flying naturels exigent maintenant un support configuré non-air, une exposition au ciel et une case d'air libre. Les candidats respectent les limites de build réelles de la dimension; une colonne vide ne produit plus de spot à la hauteur maximale. Cela corrige les dimensions vides comme Dungeon Paris de CobbleSafari sans dépendance ni traitement propre à ce mod. Voir la [définition Dungeon Paris épinglée](https://raw.githubusercontent.com/maxigregrze/CobbleSafari/0ed65564d9a2d4642f6b0acfe403c164bcf9fbc5/common/src/main/resources/data/cobblesafari/dimension/dungeon_paris.json) et son [type de dimension](https://raw.githubusercontent.com/maxigregrze/CobbleSafari/0ed65564d9a2d4642f6b0acfe403c164bcf9fbc5/common/src/main/resources/data/cobblesafari/dimension_type/dungeon_paris_type.json).

### Récupération plus sûre des configs en v4.3

Depuis la v4.3, un ancien fichier JSON invalide est sauvegardé avec le suffixe `.invalid.bak` avant la régénération des valeurs par défaut.

Cela évite d'écraser silencieusement un fichier mal formé sans en conserver une copie pour diagnostic.

### Multiplicateurs de spawn par famille

- `grass`: `1.0`
- `sand`: `1.0`
- `water`: `0.6`
- `snow`: `1.0`
- `leaves`: `0.7`
- `cave`: `1.0`
- `flying`: `0.25`
- `netherflamme`: `0.6`
- `soulflame`: `1.0`

### Préférences de messages joueur

Chaque joueur peut contrôler les messages Rustling Spots qu'il reçoit, notamment :

- messages de rencontre Pokémon
- messages de loot
- messages de spot vide

---

## Commandes

### Commandes joueur

```mcfunction
/rustlingspots messages
/rustlingspots messages on
/rustlingspots messages off
/rustlingspots messages pokemon on
/rustlingspots messages loot off
/rustlingspots messages empty on
```

### Commandes admin et debug

```mcfunction
/rustlingspots spawn grass
/rustlingspots spawn rustlingspots:grass
/rustlingspots spawn <namespace:spot_id>
/rustlingspots spawnshiny rustlingspots:grass
/rustlingspots reload
/rustlingspots stats
/rustlingspots stats <player>
/rustlingspots scan 64
/rustlingspots scan 64 grass
```

Notes utiles :

- `spawn` accepte les familles intégrées comme `grass` et `water`, ainsi que les IDs complets de spots custom
- `spawnshiny` force un spot shiny pour les tests
- `reload` recharge les configs, règles de familles, pools de loot, pools Pokémon et définitions de spots custom
- `stats` expose les statistiques Rustling Spots
- `scan` aide les admins à inspecter les spots actifs dans un rayon proche
- la v4.3 corrige **Total Spots** afin que plusieurs récompenses issues d'un seul spot ne soient plus comptées comme plusieurs spots

---

## Spots custom via datapacks

Rustling Spots comprend un système de spots custom piloté par les données. Les serveurs et modpacks peuvent créer de nouveaux spots sans écrire d'addon Java et sans modifier le worldgen.

Un datapack custom peut définir :

- IDs de spots custom
- dimensions
- biomes
- blocs et règles de surface
- priorité de sélection
- poids de sélection
- noms affichés
- familles Pokémon
- familles de loot
- particules pondérées
- mode d'apparition naturel ou external-only
- son d'ambiance enregistré facultatif
- options shiny
- famille visuelle

### Famille visuelle, particules et sons

Depuis la v4.3, les spots custom peuvent utiliser le champ optionnel `visual_family` afin de sélectionner la base visuelle intégrée la plus adaptée au spot.

Valeurs supportées :

```text
grass, sand, water, underwater, snow, leaves, cave, geode, end,
netherflamme, soulflame, flying
```

Si `visual_family` est absent ou invalide, le spot custom conserve le fallback historique `grass`.

Les particules custom restent utilisables pour donner une identité visuelle plus forte à un spot datapack.

Le champ optionnel `spawn_mode` accepte `natural` ou `external_only`. Les anciennes définitions qui l'omettent restent naturelles. Le champ `ambient_sound` choisit un événement sonore enregistré; si le client ne dispose pas de cet enregistrement, le son de la famille visuelle est utilisé en fallback.

## API Addon

L'API Java commune crée un spot à partir d'une définition personnalisée chargée, à une position exacte, avec une durée de vie dédiée et un identifiant de source optionnel. Les addons peuvent consulter les spots actifs d'une dimension, les supprimer via le paquet de suppression normal et écouter les événements `CREATED`, `INTERACTED`, `EXPIRED` et `REMOVED`. La création vérifie que le chunk est chargé, valide la position selon la définition, rejette les doublons proches et respecte la limite globale configurée.

```java
RustlingSpotAddonApi.createSpot(level, position, definitionId, 20 * 60, sourceId);
RustlingSpotAddonApi.registerLifecycleCallback(event -> handle(event));
```

Pour un groupe lié à un événement, passez `RustlingSpotSpawnOptions` avec sa distance entre spots de même source et sa règle de suppression en l'absence de joueurs. Sans suppression anticipée, le spot reste enregistré pendant le déchargement de son chunk jusqu'à son expiration, mais ne peut pas être consommé avant le rechargement du chunk. Une définition peut aussi fournir `reward_chances`; les callbacks de poids adaptent les entrées Pokémon ou items selon le joueur. Les interactions revendiquent le spot une seule fois avant les callbacks et les récompenses, et les spectateurs ne peuvent pas l'activer. Les spots, cooldowns, préférences et caches datapack de la session sont vidés à l'arrêt du serveur; les listeners globaux des addons restent inscrits. Le callback d'interaction existant reste compatible et peut renvoyer `PASS` pour conserver les récompenses normales. Consultez le [guide de l'API Addon](./addon-api-guide-fr.md) et le [datapack external-only d'exemple](../example_datapacks/external_only_spot_pack).

Les spots créés par API respectent également `blacklisted_dimensions`; une règle ajoutée au reload supprime les spots actifs correspondants et émet les événements de cycle de vie et de synchronisation habituels.

### Structure d'un datapack

Le système custom repose sur trois dossiers principaux :

```text
<your_datapack>/
|- pack.mcmeta
`- data/
   `- <namespace>/
      `- rustling_spots/
         |- spot_definitions/
         |- pokemon_families/
         `- loot_families/
```

### Guides complets

- [Custom Spot Definitions Guide, English](./custom-spot-definitions-guide-en.md)
- [Custom Spot Definitions Guide, Français](./custom-spot-definitions-guide.md)

Un datapack d'exemple prêt à l'emploi est fourni dans :

```text
example_datapacks/custom_swamp_spot_pack
```

Cet exemple comprend un spot custom, une famille Pokémon custom, une famille de loot custom et un exemple de particules mixtes.

Un [datapack external-only d'exemple](../example_datapacks/external_only_spot_pack) montre une définition contrôlée par un addon.
L'[exemple d'addon Java correspondant](../examples/java/RustlingSpotsAddonExample.java) montre la création et les callbacks.

Téléchargements officiels du datapack exemple :

- [CurseForge - Rustling Spots Example Addon Datapack](https://www.curseforge.com/minecraft/data-packs/rustling-spots-example-addon-datapack)
- [Modrinth - Rustling Spots Addon Datapack](https://modrinth.com/datapack/rustling-spots-addon-datapack)

---

## Add-ons officiels

### Rustling Spots: Team Rocket

**Rustling Spots: Team Rocket** est l'add-on officiel dédié à la Team Rocket pour Rustling Spots. Il ajoute des rencontres et du contenu sur le thème de la Team Rocket directement dans la boucle de gameplay des Rustling Spots. Le mod Rustling Spots principal est requis.

- [CurseForge - Rustling Spots: Team Rocket](https://www.curseforge.com/minecraft/mc-mods/rs-teamrocket-addon)
- [Modrinth - Rustling Spots: Team Rocket](https://modrinth.com/mod/rs-teamrocket-addon)

---

## Compatibilité et sécurité des mondes

- Aucun changement de génération du monde
- Compatible avec les mondes existants
- Builds Fabric et NeoForge maintenus depuis la même base multi-loader
- Les spots peuvent fonctionner dans plusieurs dimensions lorsque les règles de famille ou les définitions custom correspondent
- La dimension de Cobblemon Raid Dens peut être autorisée ou désactivée via configuration
- Toute dimension peut être exclue par ID exact ou wildcard `namespace:*` avec `blacklisted_dimensions`
- Les recherches Flying naturelles ne créent pas de spots dans les dimensions constituées uniquement d'air; aucune dépendance CobbleSafari n'est requise
- Les spots custom via datapack sont pilotés par les données et ne nécessitent pas de code Java supplémentaire

---

## Notes de documentation v5.1

Cette documentation v5.1 reflète le code source et les changelogs actuels, notamment :

- chance shiny Pokémon par défaut de 1 % et migration unique de l'ancien réglage shiny à 5 %
- création des Pokémon partagée entre Fabric et NeoForge via l'API de propriétés Cobblemon
- support des espèces d'addons avec namespace et de la syntaxe de propriétés/formes Cobblemon
- prise en charge des fakemon enregistrés par les addons Cobblemon via leur identifiant d'espèce namespacé
- revalidation des pools après le rechargement des espèces Cobblemon, y compris celles fournies par des addons/datapacks
- conservation des pools v4.x, des alias historiques et déduplication des avertissements d'entrées invalides
- les entrées de pool mal formées sont ignorées individuellement avec le fichier et l'index fautifs, les autres entrées valides restent disponibles
- niveau et résultat shiny de Rustling appliqués de façon autoritaire, sans utilisation de la limite de spawn naturel
- support de `visual_family` pour les spots custom
- fallback historique `grass` si `visual_family` est absent ou invalide
- meilleure synchronisation des spots après connexion, respawn et changement de dimension
- sauvegarde `.invalid.bak` des fichiers JSON invalides
- correction du compteur Total Spots avec plusieurs récompenses
- correction de la documentation custom spot concernant le champ de chance shiny supporté

Pour l'historique commun aux versions Fabric et NeoForge, voir le [changelog Rustling Spots](../CHANGELOG.md).

---

## Résumé

**Rustling Spots** apporte à Cobblemon des événements temporaires d'exploration inspirés de la Génération 5.

Les joueurs découvrent des spots visibles dans le monde et interagissent avec eux pour déclencher des rencontres Pokémon ou des récompenses thématiques. Avec **12 familles intégrées**, une configuration JSON, des outils admin, des statistiques joueur, des spots shiny et vides, ainsi qu'un système datapack complet pour les définitions custom, le mod ajoute une vraie boucle d'exploration configurable sans modifier la génération du monde.
