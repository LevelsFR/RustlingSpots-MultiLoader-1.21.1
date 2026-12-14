# Rustling Spots Addon API

This guide targets Rustling Spots 6.1, Minecraft 1.21.1 and Java 21. The API is shared by Fabric and NeoForge and must be called from the logical server.

## Create and manage spots

Define a custom spot in a datapack, then create it at the desired spot block position. The position must be air, or source water for an `underwater` visual family; its chunk must already be loaded, and the ground block (or underwater water block) must match the definition. Creation also respects Rustling Spots' enabled setting, compatibility checks, global spot limit and configured minimum spacing. It never requests a chunk load.

```java
ResourceLocation definitionId = ResourceLocation.fromNamespaceAndPath("exampleaddon", "festival");
ResourceLocation sourceId = ResourceLocation.fromNamespaceAndPath("exampleaddon", "spring_festival");

Optional<RustlingSpot> created = RustlingSpotAddonApi.createSpot(
        serverLevel,
        spotPosition,
        definitionId,
        20 * 60, // 60 seconds
        sourceId
);

Optional<RustlingSpot> current = RustlingSpotAddonApi.getSpot(serverLevel, spotId);
Collection<RustlingSpot> inDimension = RustlingSpotAddonApi.getSpots(serverLevel);
boolean removed = RustlingSpotAddonApi.removeSpot(serverLevel, spotId);
```

`createSpot` returns an empty `Optional` if a definition is missing, the call is off the server thread, the location is invalid or unloaded, another spot is too close, or the global limit is reached. `lifetimeTicks` must be positive. Pass `null` for `sourceId` when the spot does not belong to a particular addon event. A created spot uses the selected definition's Pokémon pool, loot pool, shiny rules, visuals, particles and sounds.

All creation paths, including external addons, obey the server's `blacklisted_dimensions` setting. An exact ID such as `cobblesafari:dungeon_paris` or a namespace wildcard such as `cobblesafari:*` rejects creation; a blacklist match overrides the Raid Dens allow option. When an administrator adds a matching rule and reloads, active spots are removed through the normal lifecycle callbacks and remove packet.

Use `RustlingSpotSpawnOptions` when an event needs closer or more widely spaced spots, or when its spots should remain until their lifetime expires after players leave:

```java
RustlingSpotSpawnOptions options = new RustlingSpotSpawnOptions(
        20 * 60,
        sourceId,
        6.0D, // minimum distance between spots with this same non-null source ID
        false // do not remove early when no non-spectator players are nearby
);
Optional<RustlingSpot> created = RustlingSpotAddonApi.createSpot(
        serverLevel, spotPosition, definitionId, options);
```

The source-specific spacing is bounded to 0–512 blocks. Spots from other sources and natural spots still obey the configured global minimum spacing. A spot keeps the spacing requested when it was created, so a later call cannot loosen that event's spacing. With `despawnWhenNoPlayers=false`, a spot stays registered in unloaded chunks until its lifetime expires, but cannot be interacted with until its chunk is loaded again. The original `createSpot(..., lifetimeTicks, sourceId)` overload remains available and keeps its configured spacing and early-despawn defaults. A `null` source does not form a spacing group.

The definition can also be inspected before creating a spot:

```java
Optional<CustomSpotDefinition> definition = RustlingSpotAddonApi.getCustomSpotDefinition(definitionId);
```

Active spots expose `getOrigin()`, `getDefinitionId()` and `getSourceId()`. The origin is `BUILTIN_NATURAL`, `CUSTOM_NATURAL` or `EXTERNAL`; built-in spots have no custom definition ID, while external spots retain both their definition and optional source ID. `getSpotId()` remains available with its existing meaning. Interaction events also provide `origin()`, `definitionId()` and `sourceId()` without changing the existing event record components.

`spot.getLifetimeTicks()` returns the lifetime override; zero means the normal server-configured lifetime. Before attempting creation, an addon can query the shared dimension rules:

```java
boolean allowed = RustlingSpotAddonApi.isDimensionAllowed(serverLevel);
```

This checks the configured dimension blacklist and Cobblemon Raid Dens policy. It does not replace the position, loaded-chunk, spacing, enabled-setting or global-limit checks performed by `createSpot`.

## Lifecycle callbacks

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

Callbacks observe all Rustling Spots in the server, so filter by origin, definition ID or source ID when an addon only owns a subset. They run on the server thread in registration order. Listener failures are logged and isolated. Each successful creation emits one `CREATED`; each claimed interaction emits one `INTERACTED`; expiration emits `EXPIRED` followed by one `REMOVED`; every other successful removal emits one `REMOVED`. The spot is already absent from active state during removal callbacks. Removal reasons distinguish `INTERACTION`, `EXPIRED`, `ADDON`, `ADMINISTRATIVE`, `CONFIGURATION` and the existing automatic `CLEANUP` case. Addon code can select `ADMINISTRATIVE` through the three-argument `removeSpot` overload; the existing overload continues to report `ADDON`. Disabling spots or applying a dimension blacklist removes spots with `CONFIGURATION`. Chunk unload itself emits no event: spots whose no-player policy allows retention stay registered and cannot be interacted with until loaded again, while other spots can be removed with `CLEANUP`. Server stop clears session spots without emitting removal callbacks. Addon callback registrations remain process-wide, so register them once during mod initialization. `unregisterLifecycleCallback` removes a registered listener.

The v6.0 interaction hook remains source-compatible:

```java
RustlingSpotAddonApi.registerInteractionCallback(event -> {
    // PASS keeps the normal Rustling Spots Pokémon and loot resolution.
    return RustlingSpotInteractionResult.PASS;
});
```

An addon can make its own external-spot interception decision from the event, without a Rustling Spots dependency on that addon:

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

Interaction callbacks still run after the interaction is validated and before normal reward resolution. The first non-`PASS` result wins: `PASS` continues normal rewards, `HANDLED` consumes the spot without Rustling Spots rewards, and `CONSUME_AS_EMPTY` consumes it through the normal empty-result path. A spot is claimed and removed exactly once even when a callback throws or re-enters the API. Spectators are ignored. `unregisterInteractionCallback` removes a listener.

### Reward chances and player-specific weights

Definitions may include `reward_chances` with optional `pokemon` and `loot` values from `0.0` to `1.0`. Missing values keep the existing server-configured Pokémon chance and full loot fallback chance. An addon can adjust individual Pokémon and item pool weights for a player:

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
// Later, during addon shutdown:
RustlingSpotAddonApi.unregisterRewardWeightModifier(modifier);
```

The event identifies the player, spot, reward type (`POKEMON` or `ITEM`), configured reward ID, original weight and current weight. Modifiers run in registration order; each receives the current result from earlier modifiers. Results are clamped to `0..1,000,000`. A modifier that returns zero excludes the entry immediately, so later modifiers are skipped for it. Callback exceptions leave the current weight unchanged. Keep lifecycle and reward registrations at mod initialization; world and interaction state is isolated per server session, while addon registrations remain process-wide.

## Datapack definitions

The optional `spawn_mode` field accepts `natural` or `external_only`. Omitted fields default to `natural`, so existing datapacks continue to participate in natural selection. External-only definitions are excluded from both natural selection and the admin spawn command; only an addon can create them through the API.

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

`visual_family` selects one of the existing spot renderers. `particles` uses the existing weighted particle path. `ambient_sound` is an optional registered sound-event ID available on both client and server; if it is absent or unavailable, the selected visual family's existing sound is used. Addons that introduce a new sound must register the sound event and ship its client sound assets.

`render_shadow` is optional and defaults to `true`, preserving existing datapacks and built-in rendering. Set it to `false` to omit the normal Rustling Spots ground shadow for this definition; client shadow-opacity settings still control definitions that keep it enabled.

### Client-only particle rendering

Register a renderer from the addon's client initializer. Registration is keyed by the custom definition ID and applies only to spots using that definition:

```java
ResourceLocation definitionId = ResourceLocation.fromNamespaceAndPath("exampleaddon", "festival");
RustlingSpotClientApi.registerParticleRenderer(definitionId, (spot, level, random) -> {
    if (spot.origin() != RustlingSpotOrigin.EXTERNAL) {
        return false; // keep the standard Rustling Spots burst
    }
    for (int i = 0; i < 8; i++) {
        double x = spot.position().getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.8D;
        double y = spot.position().getY() + 0.2D + random.nextDouble() * 0.5D;
        double z = spot.position().getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.8D;
        level.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0D, 0.02D, 0.0D);
    }
    return true; // replace the standard burst for this spot
});
```

The immutable client view includes the spot UUID, position, visual family, custom definition ID, origin, source ID, shiny state, configured particles, approach sound and shadow setting. Return `false` to use the standard burst or `true` after handling it. A renderer exception is logged and falls back to the standard burst. Other definitions and visual families keep their existing particles. Keep this registration out of common/server initialization; the client API references client classes. Use `unregisterParticleRenderer(definitionId)` when the addon no longer owns that definition.

Spot identity and shadow metadata are carried by the existing spawn and snapshot payloads. Use matching Rustling Spots 6.1 development builds on the server and clients while testing this packet revision.

`reward_origin_translation_key` is an optional string that overrides the origin in Pokémon and loot reward messages, for both single and multiple rewards. An omitted or blank field keeps the visual family's existing origin. Read the key through `CustomSpotDefinition.rewardOriginTranslationKey()` or `RustlingSpot.getRewardOriginTranslationKey()`. Keep the translated name in its natural casing for sentence-internal use; clients capitalize its first grapheme when the localized message starts a sentence with it.

Supply the key in the addon's client language files or in a resource pack, for example in `assets/exampleaddon/lang/en_us.json`. The value is the origin's name, including an article where appropriate. Existing templates can place it at the start or in the middle of a sentence.

```json
{
  "message.exampleaddon.reward_origin.festival": "the festival spot"
}
```

See [the external-only example datapack](../example_datapacks/external_only_spot_pack) and the [custom definition guide](./custom-spot-definitions-guide-en.md).

## OS Cobblemon Library

OSCL 1.7.1 is the current documented API line for both loaders. It supports Cobblemon `1.8.2` through `<1.8.5`, so requiring it would raise Rustling Spots' Cobblemon 1.8.0 minimum and exclude 1.8.0/1.8.1.

The new `SpawnModifiers` API changes weights for Cobblemon spawn details that already passed native eligibility checks. Rustling Spots encounters are created separately after a player interacts with a spot; they do not pass through Cobblemon's natural spawn-detail selection. Applying a spawn modifier would not improve this flow and could change encounter balance.

OSCL's `PokemonCreation` and `PokemonSpeciesResolver` overlap with parts of Rustling Spots' `PokemonSpawnResolver`. Rustling Spots also validates configured species and forms, preserves addon namespaces, disables the normal spawn cap, and positions and rotates the entity at the spot. Replacing that path would either lose those behaviors or need loader/version-specific fallback paths for Cobblemon 1.8.0/1.8.1. That extra dependency and branching do not provide enough benefit for v6.1, so no OSCL dependency is added and Cobblemon 1.8.0 compatibility is preserved.

For addons that choose to use OSCL independently, the Curse Maven files are `curse.maven:os-cobblemon-library-1698981:9803831` (Fabric) and `curse.maven:os-cobblemon-library-1698981:9803832` (NeoForge).

Reference: [OSCL API documentation](https://levelsfr.github.io/OS-Cobblemon-Library/)
