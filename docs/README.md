# FQSL documentation

FQSL is a set of small Fabric libraries carried over from the Quilt Standard Libraries. Each module is its own mod and its own Maven artifact, and each one only fills a gap that Fabric API leaves open.

New here? Read [Getting started](getting-started.md) first.

## Modules

| Module | What it does |
|---|---|
| [Block Entities](modules/block-entities.md) | Send a block entity's data to the players who can see it with one call. |
| [Client Tags](modules/client-tags.md) | Make tag checks on the client read your mod's own tag files, so they work on servers without your mod. |
| [Command Extensions](modules/command-extensions.md) | Add command arguments only the server needs to understand, so players without your mod can use your commands. |
| [Content Registries](modules/content-registries.md) | Set flammability, sculk sensor frequencies and enchanting table boosters from data packs. |
| [Crash Reports](modules/crash-reports.md) | Add your own details to crash reports. |
| [Data Callbacks](modules/data-callbacks.md) | Let data packs add listeners to your events, with predicates and codecs for your own listener types. |
| [Data Fixers](modules/datafixers.md) | Upgrade saved worlds when your mod renames blocks, items, entities or biomes. |
| [Entity Spawn Data](modules/entity-spawn-data.md) | Send extra data with an entity, ready on the client before its first tick. |
| [Entrypoint Events](modules/entrypoint-events.md) | Register Fabric event listeners by listing them in `fabric.mod.json`. |
| [Item Extensions](modules/item-extensions.md) | Change what bows, crossbows and tridents shoot, make modded ones work like vanilla, and add recipe remainders and custom item settings. |
| [Multipart Entities](modules/multipart-entities.md) | Give entities several hitboxes, like the ender dragon. |
| [Recipe API](modules/recipe-api.md) | Add, replace and remove recipes from code while data packs load. |
| [Registry Entry Attachments](modules/registry-entry-attachments.md) | Attach data pack driven values to blocks, items and other registry entries. |
| [Resource Loader](modules/resource-loader.md) | Add resource packs and data packs from code, built in memory, and run code around client resource reloads. |
| [Status Effects](modules/status-effects.md) | See why a status effect was removed, and make effects that milk, totems or commands can't remove. |
| [Surface Rules](modules/surface-rules.md) | Add material rules to a dimension without replacing what other mods and data packs added. |

## More pages

- [Migrating from QSL](migrating-from-qsl.md)
- [Compatibility](compatibility.md)
- [Data formats](data-formats.md)
