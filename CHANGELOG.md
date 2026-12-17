# Changelog

## 1.1.0+26.4

Three features from QSL pull requests that were never merged, for Minecraft 26.4:

- Data Fixers: entity rename fixes with `SimpleFixes.addEntityRenameFix`, and `ModDataFixers.createBaseSchema(builder, entities)` so fixes reach modded entities. Based on QSL pull request #213 by xanderstuff.
- Registry Entry Attachments: entry filters, with a validator from code and a filter tag for packs. Content Registries gets filter tags for its three attachments. Based on QSL pull request #260 by OroArmor.
- Item Extensions: modded tridents that work like vanilla ones. Player and drowned throws run `ProjectileWeaponEvents.MODIFY_PROJECTILE`, drowned throw modded tridents, clients get the thrown stack, and `ThrownTridentAppearance` and the `fqsl:trident` special model give a trident its own look. Based on QSL pull request #159 by OroArmor.

Nothing from 1.0.0+26.4 changed, so mods built against it keep working.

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
