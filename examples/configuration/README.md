# Configuration examples

These are snippets for copying into an existing installation. Merge the `blacklisted_dimensions` property into `config/rustlingspots/rustlingspots-server.json`; do not replace the rest of the generated server configuration with this partial example.

Copy a family rule to `config/rustlingspots/biome_tags/<family>.json`. Version 2 uses exact biome IDs or tags prefixed with `#`. With `replace: true`, an empty `values` list disables the family in every biome. With `replace: false`, values are added to the built-in biome list.
