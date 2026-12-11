<div align="center">
  <img src="./common/src/main/resources/assets/rustlingspots/icon.png" alt="Rustling Spots" width="160">

# Rustling Spots

### Bring Gen 5 rustling encounters into Cobblemon

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62B47A?style=for-the-badge)](https://www.minecraft.net/)
[![Fabric](https://img.shields.io/badge/Fabric-Supported-DBD0B4?style=for-the-badge)](https://fabricmc.net/)
[![NeoForge](https://img.shields.io/badge/NeoForge-Supported-EF6C35?style=for-the-badge)](https://neoforged.net/)
[![License](https://img.shields.io/badge/License-MPL--2.0-4A90E2?style=for-the-badge)](./LICENSE)

[CurseForge](https://www.curseforge.com/minecraft/mc-mods/rustling-spots) · [Modrinth](https://modrinth.com/mod/cobblemon-rustling-spots) · [Documentation](./docs/rustling-spots-wiki.md)

</div>

---

## About

**Rustling Spots** is a Cobblemon exploration mod inspired by the rustling grass system from **Pokémon Black & White**.

Temporary spots appear dynamically around players while they explore. Each spot is represented directly in the world through visual effects and can trigger a **Cobblemon encounter**, **themed loot**, a **shiny reward**, or an optional **empty result** depending on the active configuration.

Rustling Spots does **not** modify world generation, making it safe to add to existing worlds.

## Features

- Dynamic temporary encounters during exploration
- Cobblemon-focused Pokémon encounters and themed rewards
- **12 built-in spot families** with separate surfaces, visuals and pools
- Fully configurable server, client, family, Pokémon and sound settings
- Configurable shiny spots and global shiny announcements
- Optional empty spots and multiple reward rolls
- Per-player message preferences
- Player and server spot limits designed for multiplayer environments
- Admin spawning, reload, statistics and scan/debug commands
- Datapack-driven **custom spot definitions**
- Addon API for creating, querying and removing spots with lifecycle callbacks
- Event-specific spacing and no-player despawn options for addon-created spots
- Datapack reward chance overrides and player-specific addon reward weight modifiers
- **External-only** definitions that addons can trigger without natural spawning
- Custom biome, block and dimension rules
- Custom Pokémon and loot families
- Weighted custom particles, sounds and spot selection
- Active spot resynchronization after login, respawn and dimension changes
- Invalid JSON configuration backup before defaults are regenerated
- No worldgen changes

## Built-in Spot Families

| Family | Typical Surface | Theme |
| --- | --- | --- |
| **Grass** | Grass, paths and small flowers | General outdoor encounters |
| **Sand** | Sand and red sand | Desert species, fossils and dry loot |
| **Water** | Source water with open space above | Aquatic Pokémon and water rewards |
| **Underwater** | Submerged source water at any depth | More likely while diving; the default 10% outside-water search chance is configurable |
| **Snow** | Snow, snow blocks and powder snow | Ice-themed encounters and rewards |
| **Leaves** | Blocks tagged as leaves, including clear pockets in tree canopies | Forest encounters, canopy spots and a subtle spore cue |
| **Cave** | Stone and deepslate cave surfaces | Underground encounters and mining loot |
| **Geode** | Exposed budding amethyst inside underground geodes | Crystal-themed encounters, amethyst chimes and vanilla particle sparkles |
| **Flying** | Open air beneath the sky | Flying encounters and high-altitude themes |
| **NetherFlamme** | Netherrack or source lava | Fire and Nether-themed rewards |
| **SoulFlame** | Soul sand and soul soil | Dark, spectral and soul-themed encounters |
| **End** | End Stone, End Stone Bricks and Purpur in the End | Cosmic encounters, rising vanilla portal particles and End Rod sparkles |

Each family can be independently enabled, disabled or rebalanced through configuration.

## Installation

### Requirements

- **Minecraft 1.21.1**
- **Java 21**
- **Cobblemon 1.8.0+**
- **Fabric** or **NeoForge**

Fabric builds also use Fabric API and Architectury API as declared by the project metadata.

Download release builds from:

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/rustling-spots)
- [Modrinth](https://modrinth.com/mod/cobblemon-rustling-spots)

Install the appropriate loader build in your `mods` folder together with its required dependencies.

## Configuration

All regular Rustling Spots settings are edited in game through **Cloth Config**:

- Fabric: open Rustling Spots from **Mod Menu**, then select **Configure**.
- NeoForge: open **Mods**, select Rustling Spots, then select **Config**.
- The local world owner or a level 2 operator can change server settings; other players retain access to their client preferences.
- Saving server settings applies them immediately without restarting the server.

Cloth Config 15.x is therefore a required client dependency. Mod Menu remains the Fabric entry point for opening the screen.

The existing v4.x JSON files under `config/rustlingspots/` are retained as internal persistence and are imported automatically. Players upgrading an existing installation keep their values; Cloth Config is the normal settings workflow. Advanced Pokémon pools, loot pools, family biome rules and custom spot definitions remain data-driven content for modpack authors.

Server administrators can exclude dimensions in `config/rustlingspots/rustlingspots-server.json` with `blacklisted_dimensions`. The setting is also available in the General category as a comma-separated field. It accepts exact dimension IDs and namespace wildcards; for example, `cobblesafari:*` blocks every dimension registered by CobbleSafari. The default is an empty list, and a blacklist match takes precedence over `allow_cobblemon_raid_den_dimensions`. Reloading removes active spots from newly excluded dimensions through normal lifecycle events and client synchronization.

Per-family biome rules live at `config/rustlingspots/biome_tags/<family>.json`. Version 2 uses `replace: true` for a closed custom allowlist, including an empty list to deny every biome, and `replace: false` to add to that family's built-in biomes. Legacy customized lists are migrated as replacements so existing exclusions remain in force. The first backup uses `.v1.bak`; if it already exists, numbered backups such as `.v1.2.bak` are used.

```json
{
  "format_version": 2,
  "replace": true,
  "unrestricted": false,
  "values": ["cobblesafari:dungeon_paris_biome"]
}
```

Malformed biome files fail closed for that family. Invalid individual entries are logged and skipped; syntactically valid optional-mod IDs and tags remain in the file even when their mods are absent. An empty legacy file is marked explicitly unrestricted during migration to preserve its previous behavior.

Pokémon and loot JSON weights must be whole positive integers. A fractional or otherwise invalid pool entry is logged and skipped while valid entries in the same file remain active. A malformed whole file loads no entries from that file but is left untouched for repair; missing pool files receive defaults only when first created. Unknown species/forms or items are skipped by the existing registries and validation paths.

## Commands

### Player

```mcfunction
/rustlingspots messages
/rustlingspots messages on
/rustlingspots messages off
/rustlingspots messages pokemon on
/rustlingspots messages loot off
/rustlingspots messages empty on
```

### Admin and Debug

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

`spawn` supports both built-in families and complete custom spot IDs. `reload` reloads configuration, family rules, loot pools, Pokémon pools and datapack spot definitions.

## Custom Spots via Datapacks

Rustling Spots includes a full data-driven system for creating custom spots without writing a Java addon.

Custom definitions can control:

- biome matching
- block and surface matching
- dimension matching
- selection priority and weight
- visual family
- custom particle sets
- Pokémon reward families
- loot reward families
- shiny behavior
- an optional per-definition reward origin translation key

Built-in Flying spots require a configured non-air support block, sky exposure and air clearance. Their natural search uses the active dimension's build limits and does not assign a spot to an empty air column.

## Documentation

English is the primary documentation language for this repository.

- [Rustling Spots Wiki, English](./docs/rustling-spots-wiki.md)
- [Rustling Spots Wiki, Français](./docs/rustling-spots-wiki-fr.md)
- [Custom Spot Definitions Guide, English](./docs/custom-spot-definitions-guide-en.md)
- [Custom Spot Definitions Guide, Français](./docs/custom-spot-definitions-guide.md)
- [Addon API Guide, English](./docs/addon-api-guide-en.md)
- [Guide de l'API Addon, Français](./docs/addon-api-guide-fr.md)

A ready-to-use example datapack is available in:

```text
example_datapacks/custom_swamp_spot_pack
```

An external-only definition example is in `example_datapacks/external_only_spot_pack`.
The matching Java integration sample is in `examples/java/RustlingSpotsAddonExample.java`.

Official example datapack downloads:

- [CurseForge - Rustling Spots Example Addon Datapack](https://www.curseforge.com/minecraft/data-packs/rustling-spots-example-addon-datapack)
- [Modrinth - Rustling Spots Addon Datapack](https://modrinth.com/datapack/rustling-spots-addon-datapack)

## Official Add-ons

### Rustling Spots: Team Rocket

**Rustling Spots: Team Rocket** is the official dedicated Team Rocket add-on for Rustling Spots, bringing Team Rocket-themed encounters into the Rustling Spots gameplay loop.

- [CurseForge - Rustling Spots: Team Rocket](https://www.curseforge.com/minecraft/mc-mods/rs-teamrocket-addon)
- [Modrinth - Rustling Spots: Team Rocket](https://modrinth.com/mod/rs-teamrocket-addon)

## Project Structure

This repository is a multi-loader project built around Architectury:

```text
.
├── common/       Shared game logic and resources
├── fabric/       Fabric loader implementation
├── neoforge/     NeoForge loader implementation
├── docs/         Project and datapack documentation
└── example_datapacks/
```

The current source tree targets **Rustling Spots 6.1**, **Minecraft 1.21.1**, **Java 21**, and **Cobblemon 1.8.0+**.

Existing v4.x pool files remain in place when upgrading. Rustling keeps its historical species aliases, validates entries again after Cobblemon has loaded or reloaded its 1.8 species registry, and skips only invalid entries without replacing customized pools.

## Building from Source

Clone the repository and run the Gradle build from the project root.

### Windows

```powershell
.\gradlew.bat build
```

### Linux / macOS

```bash
./gradlew build
```

Loader-specific artifacts are generated from the Fabric and NeoForge modules under their respective `build/libs` directories.

## Changelog

See the [Rustling Spots changelog](./CHANGELOG.md) for the unified release history across Fabric and NeoForge.

## License

Rustling Spots is distributed under the **Mozilla Public License 2.0**.

See [LICENSE](./LICENSE) for the complete license text.

---

<div align="center">

**Rustling Spots** by **OurStory × LevelsFR**

</div>

## Project guide and verified downloads

[Complete project guide](docs/PROJECT_GUIDE.md) — features, dependency metadata, commands, configuration, source map and build instructions.

- [Source repository](https://github.com/LevelsFR/RustlingSpots-MultiLoader-1.21.1/tree/master) (public).
- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/rustling-spots) — published project verified under LevelsFR.
- [Modrinth](https://modrinth.com/mod/cobblemon-rustling-spots) — approved project in the LevelsFR profile.
