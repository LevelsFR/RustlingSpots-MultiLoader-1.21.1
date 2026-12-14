# API Addon de Rustling Spots

Ce guide cible Rustling Spots 6.1, Minecraft 1.21.1 et Java 21. L'API est commune à Fabric et NeoForge et doit être appelée côté serveur logique.

## Créer et gérer des spots

Définissez un spot personnalisé dans un datapack, puis créez-le à la position de bloc souhaitée. La position doit contenir de l'air, ou une source d'eau pour une famille visuelle `underwater`; son chunk doit déjà être chargé et le bloc de sol (ou le bloc d'eau sous-marin) doit correspondre à la définition. La création respecte aussi le réglage d'activation de Rustling Spots, les contrôles de compatibilité, la limite globale et la distance minimale configurée. Elle ne demande jamais le chargement d'un chunk.

```java
ResourceLocation definitionId = ResourceLocation.fromNamespaceAndPath("exampleaddon", "festival");
ResourceLocation sourceId = ResourceLocation.fromNamespaceAndPath("exampleaddon", "spring_festival");

Optional<RustlingSpot> created = RustlingSpotAddonApi.createSpot(
        serverLevel,
        spotPosition,
        definitionId,
        20 * 60, // 60 secondes
        sourceId
);

Optional<RustlingSpot> current = RustlingSpotAddonApi.getSpot(serverLevel, spotId);
Collection<RustlingSpot> inDimension = RustlingSpotAddonApi.getSpots(serverLevel);
boolean removed = RustlingSpotAddonApi.removeSpot(serverLevel, spotId);
```

`createSpot` renvoie un `Optional` vide si la définition est absente, si l'appel ne vient pas du thread serveur, si la position est invalide ou non chargée, si un autre spot est trop proche ou si la limite globale est atteinte. `lifetimeTicks` doit être positif. Passez `null` pour `sourceId` si le spot n'appartient pas à un événement d'addon particulier. Un spot créé utilise les pools Pokémon et loot, les règles shiny, les visuels, les particules et les sons de sa définition.

Tous les chemins de création, y compris ceux des addons, respectent `blacklisted_dimensions` dans la configuration serveur. Un ID exact comme `cobblesafari:dungeon_paris` ou un wildcard comme `cobblesafari:*` bloque la création; cette exclusion est prioritaire sur l'option d'autorisation Raid Dens. Après un rechargement qui ajoute une règle correspondante, les spots actifs sont supprimés via les callbacks et le paquet de suppression habituels.

Utilisez `RustlingSpotSpawnOptions` pour espacer les spots d'un même événement ou les conserver jusqu'à leur expiration lorsque les joueurs sont partis :

```java
RustlingSpotSpawnOptions options = new RustlingSpotSpawnOptions(
        20 * 60,
        sourceId,
        6.0D, // distance minimale entre spots ayant le même sourceId non nul
        false // ne pas supprimer le spot en l'absence de joueur non spectateur
);
Optional<RustlingSpot> created = RustlingSpotAddonApi.createSpot(
        serverLevel, spotPosition, definitionId, options);
```

La distance par source est bornée entre 0 et 512 blocs. Les spots d'autres sources et les spots naturels restent soumis à la distance minimale globale configurée. Le spot conserve la distance demandée lors de sa création; un appel ultérieur ne peut donc pas relâcher celle de l'événement. Avec `despawnWhenNoPlayers=false`, un spot reste enregistré dans un chunk déchargé jusqu'à son expiration, mais ne peut pas être consommé avant le rechargement de son chunk. L'ancien overload `createSpot(..., lifetimeTicks, sourceId)` conserve ses valeurs de distance et suppression anticipée. Une source `null` ne forme pas un groupe d'espacement.

La définition peut être inspectée avant la création :

```java
Optional<CustomSpotDefinition> definition = RustlingSpotAddonApi.getCustomSpotDefinition(definitionId);
```

Les spots actifs exposent `getOrigin()`, `getDefinitionId()` et `getSourceId()`. L'origine vaut `BUILTIN_NATURAL`, `CUSTOM_NATURAL` ou `EXTERNAL`; un spot natif n'a pas d'identifiant de définition personnalisée, tandis qu'un spot externe garde sa définition et sa source facultative. `getSpotId()` reste disponible avec son sens existant. Les événements d'interaction fournissent aussi `origin()`, `definitionId()` et `sourceId()` sans changer les composants publics de l'événement.

`spot.getLifetimeTicks()` renvoie la durée personnalisée; zéro signifie que la durée normale configurée sur le serveur s'applique. Avant de tenter une création, un addon peut consulter la règle dimensionnelle partagée :

```java
boolean allowed = RustlingSpotAddonApi.isDimensionAllowed(serverLevel);
```

Cette méthode vérifie la blacklist configurée et la règle Cobblemon Raid Dens. Elle ne remplace pas les validations de position, de chunk chargé, d'espacement, d'activation et de limite globale effectuées par `createSpot`.

## Événements de cycle de vie

```java
RustlingSpotAddonApi.registerLifecycleCallback(event -> {
    if (event.spot().getSourceId().filter(sourceId::equals).isEmpty()) {
        return;
    }

    switch (event.type()) {
        case CREATED -> onCreated(event.spot());
        case INTERACTED -> onInteracted(event.player().orElseThrow(), event.spot());
        case EXPIRED -> onExpired(event.spot());
        case REMOVED -> onRemoved(event.spot(), event.removalReason());
    }
});
```

Les callbacks observent tous les spots Rustling Spots du serveur : filtrez par origine, ID de définition ou `sourceId`. Ils s'exécutent sur le thread serveur, dans l'ordre d'inscription. Les erreurs des listeners sont journalisées et isolées. Chaque création réussie émet un seul `CREATED`; chaque interaction revendiquée émet un seul `INTERACTED`; une expiration émet `EXPIRED` puis un seul `REMOVED`; toute autre suppression réussie émet un seul `REMOVED`. Le spot est déjà absent de l'état actif pendant le callback de suppression. Les causes distinguent `INTERACTION`, `EXPIRED`, `ADDON`, `ADMINISTRATIVE`, `CONFIGURATION` et le cas automatique historique `CLEANUP`. Un addon peut sélectionner `ADMINISTRATIVE` avec le overload `removeSpot` à trois paramètres; l'overload existant continue d'utiliser `ADDON`. Désactiver Rustling Spots ou appliquer une blacklist supprime les spots avec la cause `CONFIGURATION`. Le déchargement d'un chunk ne produit pas d'événement à lui seul : les spots conservés par leur règle d'absence de joueur restent enregistrés et ne peuvent pas être consommés avant le rechargement; les autres peuvent être supprimés avec la cause `CLEANUP`. L'arrêt du serveur vide les spots de session sans callback de suppression. Les inscriptions des addons restent actives pendant le processus : enregistrez-les une fois à l'initialisation du mod. `unregisterLifecycleCallback` retire un listener.

Le hook d'interaction de la v6.0 reste compatible à la compilation :

```java
RustlingSpotAddonApi.registerInteractionCallback(event -> {
    // PASS conserve la résolution normale des Pokémon et du loot.
    return RustlingSpotInteractionResult.PASS;
});
```

Un addon peut décider lui-même s'il intercepte les spots externes, sans dépendance de Rustling Spots vers cet addon :

```java
RustlingSpotAddonApi.registerInteractionCallback(event -> {
    if (event.origin() == RustlingSpotOrigin.EXTERNAL && !settings.interceptExternalSpots()) {
        return RustlingSpotInteractionResult.PASS;
    }
    return tryStartAddonEncounter(event)
            ? RustlingSpotInteractionResult.HANDLED
            : RustlingSpotInteractionResult.PASS;
});
```

Les callbacks d'interaction s'exécutent après validation et avant la résolution normale des récompenses. Le premier résultat différent de `PASS` est appliqué : `PASS` conserve les récompenses normales, `HANDLED` consomme le spot sans récompense Rustling Spots et `CONSUME_AS_EMPTY` passe par le traitement normal d'un résultat vide. Le spot est revendiqué et supprimé une seule fois même si un callback échoue ou réentre dans l'API. Les spectateurs sont ignorés. `unregisterInteractionCallback` retire un listener.

### Chances et poids des récompenses

Une définition peut fournir `reward_chances` avec `pokemon` et/ou `loot` entre `0.0` et `1.0`. Une valeur absente conserve la chance Pokémon configurée sur le serveur ou le fallback loot complet actuel. Un addon peut ajuster le poids de chaque entrée Pokémon ou item selon le joueur :

```java
RustlingSpotRewardWeightModifier modifier = event -> {
    if (event.type() == RustlingSpotRewardWeightEvent.Type.ITEM
            && event.rewardId().equals("minecraft:glow_berries")
            && event.spot().getSourceId().filter(sourceId::equals).isPresent()
            && event.player().isCreative()) {
        return event.currentWeight() * 2;
    }
    return event.currentWeight();
};
RustlingSpotAddonApi.registerRewardWeightModifier(modifier);
// Plus tard, à l'arrêt de l'addon :
RustlingSpotAddonApi.unregisterRewardWeightModifier(modifier);
```

L'événement fournit le joueur, le spot, le type (`POKEMON` ou `ITEM`), l'identifiant de récompense configuré, le poids initial et le poids courant. Les modificateurs s'exécutent dans l'ordre d'inscription; chacun reçoit le résultat précédent. Les valeurs sont bornées entre `0` et `1 000 000`. Un poids nul exclut immédiatement l'entrée et les modificateurs suivants ne sont pas appelés pour celle-ci. Une exception conserve le poids courant. L'état du monde et des interactions est isolé par session serveur; les inscriptions des addons restent actives dans le processus.

## Définitions datapack

Le champ optionnel `spawn_mode` accepte `natural` ou `external_only`. En son absence, la valeur est `natural` : les datapacks existants continuent donc de participer à la sélection naturelle. Les définitions `external_only` sont exclues de la sélection naturelle et de la commande admin; seul un addon peut les créer via l'API.

```json
{
  "format_version": 1,
  "id": "exampleaddon:festival",
  "display_name": "Festival Rustle",
  "spawn_mode": "external_only",
  "visual_family": "leaves",
  "render_shadow": false,
  "reward_origin_translation_key": "message.exampleaddon.reward_origin.festival",
  "ambient_sound": "minecraft:block.amethyst_block.chime",
  "priority": 0,
  "weight": 1,
  "dimensions": ["minecraft:overworld"],
  "biomes": ["#minecraft:is_forest"],
  "blocks": ["#minecraft:leaves"],
  "pokemon_family": "grass",
  "loot_family": "grass",
  "reward_chances": { "pokemon": 0.65, "loot": 0.25 },
  "particles": [{"type": "minecraft:happy_villager", "weight": 1}]
}
```

`visual_family` sélectionne un renderer existant. `particles` réutilise le système existant de particules pondérées. `ambient_sound` est un identifiant facultatif d'événement sonore enregistré et disponible côté client et serveur; s'il est absent ou indisponible, le son existant de la famille visuelle est utilisé. Un addon qui ajoute un son doit enregistrer son événement et fournir ses ressources sonores côté client.

`render_shadow` est facultatif et vaut `true` par défaut, ce qui conserve le rendu des anciens datapacks et des familles natives. Passez-le à `false` pour supprimer l'ombre au sol normale de cette définition; les réglages client d'opacité s'appliquent aux définitions qui la conservent.

### Rendu de particules côté client

Inscrivez un renderer depuis l'initialiseur client de l'addon. Il est associé à l'identifiant de définition personnalisée et ne remplace les particules que pour cette définition :

```java
ResourceLocation definitionId = ResourceLocation.fromNamespaceAndPath("exampleaddon", "festival");
RustlingSpotClientApi.registerParticleRenderer(definitionId, (spot, level, random) -> {
    if (spot.origin() != RustlingSpotOrigin.EXTERNAL) {
        return false; // conserver le burst Rustling Spots normal
    }
    for (int i = 0; i < 8; i++) {
        double x = spot.position().getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.8D;
        double y = spot.position().getY() + 0.2D + random.nextDouble() * 0.5D;
        double z = spot.position().getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.8D;
        level.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0D, 0.02D, 0.0D);
    }
    return true; // remplace le burst normal de ce spot
});
```

La vue client immuable fournit l'UUID, la position, la famille visuelle, l'identifiant de définition, l'origine, la source, l'état shiny, les particules configurées, le son d'approche et l'option d'ombre. Retournez `false` pour conserver le burst normal ou `true` après avoir traité le rendu. Une erreur du renderer est journalisée et rétablit le burst standard. Les autres définitions et familles gardent leurs particules. N'appelez pas cette API depuis l'initialisation commune/serveur : elle référence des classes client. `unregisterParticleRenderer(definitionId)` retire l'inscription.

L'identité du spot et l'option d'ombre transitent par les paquets de création et de snapshot existants. Utilisez des builds de développement Rustling Spots 6.1 correspondants sur le serveur et les clients pendant ces essais.

`reward_origin_translation_key` est une chaîne facultative qui remplace l'origine dans les messages de récompense Pokémon et butin, pour une ou plusieurs récompenses. Si le champ est absent ou vide, les messages utilisent la famille visuelle comme auparavant. La clé est accessible via `CustomSpotDefinition.rewardOriginTranslationKey()` et `RustlingSpot.getRewardOriginTranslationKey()`. Gardez la casse naturelle du nom au milieu d'une phrase; le client met une majuscule à son initiale lorsque le message traduit débute par ce nom.

Fournissez cette clé dans les fichiers de langue client de l'addon ou d'un pack de ressources, par exemple dans `assets/exampleaddon/lang/fr_fr.json`. La valeur est le nom de l'origine avec son article si nécessaire. Les phrases existantes peuvent la placer en début ou au milieu de phrase.

```json
{
  "message.exampleaddon.reward_origin.festival": "le spot du festival"
}
```

Voir le [datapack d'exemple external-only](../example_datapacks/external_only_spot_pack) et le [guide des définitions personnalisées](./custom-spot-definitions-guide.md).

## OS Cobblemon Library

OSCL 1.7.1 est la version de l'API actuellement documentée pour les deux loaders. Elle prend en charge Cobblemon `1.8.2` à `<1.8.5`; l'exiger relèverait le minimum Cobblemon de Rustling Spots 1.8.0 et exclurait les versions 1.8.0 et 1.8.1.

La nouvelle API `SpawnModifiers` modifie le poids de sélection des détails de spawn Cobblemon déjà éligibles selon les règles natives. Les rencontres Rustling Spots sont créées séparément après l'interaction avec un spot; elles ne passent pas par la sélection naturelle des détails Cobblemon. Un spawn modifier n'améliorerait pas ce flux et pourrait modifier l'équilibrage des rencontres.

`PokemonCreation` et `PokemonSpeciesResolver` d'OSCL recouvrent certaines parties de `PokemonSpawnResolver`. Rustling Spots valide aussi les espèces et formes configurées, préserve les namespaces des addons, désactive le spawn cap normal et place/oriente l'entité sur le spot. Remplacer ce chemin ferait perdre ces comportements ou demanderait des branches de fallback par loader/version pour Cobblemon 1.8.0/1.8.1. Cette dépendance et cette complexité supplémentaires n'apportent pas assez de bénéfices en v6.1 : aucune dépendance OSCL n'est ajoutée et la compatibilité Cobblemon 1.8.0 est préservée.

Les addons qui choisissent d'utiliser OSCL indépendamment peuvent consommer ces fichiers Curse Maven : `curse.maven:os-cobblemon-library-1698981:9803831` (Fabric) et `curse.maven:os-cobblemon-library-1698981:9803832` (NeoForge).

Référence : [documentation API OSCL](https://levelsfr.github.io/OS-Cobblemon-Library/)
