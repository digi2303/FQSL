# FQSL documentation

FQSL is a set of small Fabric libraries carried over from the Quilt Standard Libraries. Each module is its own mod and its own Maven artifact, and each one only fills a gap that Fabric API leaves open.

New here? Read [Getting started](getting-started.md) first.

## Modules

| Module | What it does |
|---|---|
| [Registry Entry Attachments](modules/registry-entry-attachments.md) | Attach data pack driven values to blocks, items and other registry entries. |
| [Recipe API](modules/recipe-api.md) | Add, replace and remove recipes from code while data packs load. |
| [Content Registries](modules/content-registries.md) | Data driven flammability, sculk sensor frequencies and enchanting table boosters. |
| [Surface Rules](modules/surface-rules.md) | Add material rules to a dimension without replacing what other mods and data packs added. |
| [Multipart Entities](modules/multipart-entities.md) | Entities with several hitboxes, like the ender dragon. |
| [Entity Spawn Data](modules/entity-spawn-data.md) | Send extra data with an entity, ready on the client before its first tick. |
| [Command Extensions](modules/command-extensions.md) | Command arguments only the server needs to understand, so players without your mod can use your commands. |
| [Data Fixers](modules/datafixers.md) | Upgrade saved worlds when your mod renames blocks, items or biomes. |
| [Item Extensions](modules/item-extensions.md) | Projectile events, modded bows and crossbows that work like vanilla ones, recipe remainders for every workstation, and custom item settings. |
| [Block Entities](modules/block-entities.md) | Send a block entity's data to the players who can see it with one call. |
| [Resource Loader](modules/resource-loader.md) | Add resource packs and data packs from code, built in memory, and run code around client resource reloads. |
| [Status Effects](modules/status-effects.md) | Know why a status effect was removed, and make effects that milk, totems or commands can't remove. |
| [Crash Reports](modules/crash-reports.md) | Add your own details to crash reports. |
| [Entrypoint Events](modules/entrypoint-events.md) | Register Fabric event listeners from fabric.mod.json, without code that registers them. |
| [Data Callbacks](modules/data-callbacks.md) | Event listeners and predicates defined in data packs, with codecs for your own listener types. |
| [Client Tags](modules/client-tags.md) | Tags that the client reads from its own tag files, so ordinary tag checks work on servers without your mod. |

## More pages

- [Migrating from QSL](migrating-from-qsl.md)
- [Compatibility](compatibility.md)
- [Data formats](data-formats.md)
