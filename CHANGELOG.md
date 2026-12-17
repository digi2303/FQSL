# Changelog

## 1.0.0+26.4

First release, for Minecraft 26.4. It brings these QSL features to Fabric, each as its own module:

- Block Entities: `SyncedBlockEntity.sync()`.
- Client Tags: client only and fallback tags for ordinary tag checks.
- Command Extensions: server side command arguments and enum arguments.
- Content Registries: data driven flammability, sculk frequencies and enchanting boosters.
- Crash Reports: crash report detail events.
- Data Callbacks: data pack listeners, codec maps and predicates.
- Data Fixers: data fixers for mods, and simple rename fixes.
- Entity Spawn Data: extra spawn data for entities.
- Entrypoint Events: event listeners listed in `fabric.mod.json`.
- Item Extensions: projectile events, modded bows and crossbows that work like vanilla ones, recipe remainders and custom item settings.
- Multipart Entities: entities with several hitboxes.
- Recipe API: recipe loading events and static recipes.
- Registry Entry Attachments: data driven values attached to registry entries.
- Resource Loader: in-memory packs, pack registration events and client reload events.
- Status Effects: effect removal reasons and effects that refuse removals.
- Surface Rules: material rule additions.

See [Migrating from QSL](docs/migrating-from-qsl.md) for what changed from QSL.
