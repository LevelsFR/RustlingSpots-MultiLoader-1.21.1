# Rustling Spots v6.1.2

## Fixes

- Closed biome configuration readers before migrating legacy files, fixing Windows access-denied errors while preserving backups.

# Rustling Spots v6.1.1

## Fixes

- Contextually capitalized translated spot names at sentence starts for native and addon-defined spots, while preserving in-sentence casing and existing addon APIs.

# Rustling Spots v6.1

## New

- Added a server-side `blacklisted_dimensions` setting for exact dimension IDs and `namespace:*` patterns, with a matching Cloth Config control.
- Added a generic addon lifecycle API for creating, querying and removing spots with custom definitions, lifetimes and source IDs.
- Added lifecycle events, event-specific spacing, optional early despawn, custom reward chances and per-player reward-weight modifiers.
- Added stable spot-origin, definition and source accessors, plus a shared dimension-eligibility query for addons.
- Added client-only custom particle renderer registration and the optional `render_shadow` definition field; spot identity and shadow metadata use native client synchronization.
- Added the `external_only` custom-definition mode, custom visual effects and sounds, optional reward-origin translation keys, and configuration/admin lifecycle removal reasons.

## Changes

- Versioned built-in family biome rules: `replace: true` now uses only its configured list, while `replace: false` adds to the built-in list. Existing datapacks remain natural by default.
- Legacy customized biome lists are backed up and migrated as replacements. Legacy empty lists retain their previous unrestricted behavior.
- Event-created and natural spots use one dimension policy; explicit blacklist entries take priority over the Cobblemon Raid Dens allow option.
- Weighted Pokémon, loot and spot selection use overflow-safe totals while retaining integer JSON weights.

## Fixes

- Enforced configured biome and support-block restrictions without reintroducing rejected families through hardcoded fallback classification.
- Prevented natural Flying spots from using air, cave air or void air as support, and checked candidate positions against each dimension's build limits.
- Improved pool validation so fractional or otherwise invalid entries are logged and skipped individually without replacing customized files.
- Expanded `/rustlingspots debugspawn` results to identify dimension restrictions, family biome and support failures, air support, and invalid build-height candidates.

# Rustling Spots v6.0

## New

- Added **Underwater spots** with encounters from Pokémon that can both swim and breathe underwater. Searches trigger when players submerge, with a configurable 10% default chance on regular out-of-water attempts; bubbles mark the spot instead of a ground shadow.
- Added **End spots** with a cosmic Pokémon pool, rising End-themed particles, and a ground shadow.
- Added **Geode spots** on exposed budding amethyst, with a crystal-themed Pokémon pool and rewards, more widely spread particles, and a ground shadow.
- Expanded the default encounter pools with **Tentacool, Tentacruel, Mareanie, Toxapex, Dewpider, Araquanid, Sandygast, Palossand, Noibat, Noivern, Slakoth, Vigoroth, Slaking, Greavard, and Houndstone**.

## Changes

- **Leaf spots** can now appear in open pockets above leafy branches, with a subtle drifting spore cue.
- Underground searches now prioritize **Geode spots** before Cave spots, while allowing rare surface spots as a fallback.

## Removed

- Removed **12 Pokémon and two Hisuian forms** without Cobblemon 1.8.3 textures from the default encounter pools.
