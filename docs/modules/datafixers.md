# Data Fixers

`fqsl-datafixers` upgrades saved data when your mod renames or restructures things. Without it, renaming a block turns every placed copy into air the next time a world loads, and renamed items disappear from chests and inventories.

Minecraft upgrades old worlds with DataFixerUpper: every save records the data version it was written with, and on load a chain of fixes brings it up to date. This module gives your mod its own version number and its own chain of fixes, which run on the same data, right after vanilla's.

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl-datafixers:1.0.0+26.4")
}
```

## Minimal example

Your mod renamed `example:glowstone_lamp` to `example:lamp`, the lamp's `glowing` property to `lit`, the `example:ruby` item to `example:red_gem`, and the `example:wisp` entity to `example:will_o_wisp`. You also removed the `example:marsh` biome. That's data version 1 of your mod:

```java
public static final int DATA_VERSION = 1;

@Override
public void onInitialize() {
	DataFixerBuilder builder = new DataFixerBuilder(DATA_VERSION);
	ModDataFixers.createBaseSchema(builder, List.of(OLD_WISP, WISP_ID));

	Schema version1 = builder.addSchema(1, NamespacedSchema::new);
	SimpleFixes.addBlockRenameFix(builder, "Rename glowstone_lamp to lamp", Map.of(OLD_LAMP, LAMP_ID), version1);
	SimpleFixes.addBlockPropertyRenameFix(builder, "Rename the lamp's glowing property to lit", LAMP_ID, "glowing", "lit", version1);
	SimpleFixes.addItemRenameFix(builder, "Rename glowstone_lamp and ruby items", Map.of(OLD_LAMP, LAMP_ID, OLD_GEM, GEM_ID), version1);
	SimpleFixes.addBiomeRenameFix(builder, "Replace the marsh with swamps", Map.of(OLD_BIOME, Identifier.withDefaultNamespace("swamp")), version1);
	SimpleFixes.addEntityRenameFix(builder, "Rename wisp to will_o_wisp", Map.of(OLD_WISP, WISP_ID), version1);

	ModDataFixers.registerFixer(MOD_ID, DATA_VERSION, builder.build().fixer());
}
```

Old worlds now load with lit lamps where the glowing ones were, red gems where the rubies were, will-o'-wisps where the wisps were, and swamps where the marsh was. The block's item gets its own rename, since items and blocks are separate ids.

## Concepts

### Data versions

Your mod's data version starts at 0 and goes up by one each time you add fixes. FQSL saves it next to vanilla's `DataVersion`, in a compound with one entry per mod:

```
DataVersion: 5136
fqsl:DataVersions: { "my-mod": 1 }
```

On load, FQSL runs your fixes from the saved version up to your current one. Data without an entry for your mod counts as version 0.

### Schemas

`ModDataFixers.createBaseSchema(builder)` adds schema 0, which has the same types as the current Minecraft version. Every later schema builds on it, so your fixes can use vanilla's type references like `References.BLOCK_STATE` and `References.ITEM_STACK`.

Vanilla's schemas only know vanilla entities, and data fixes skip any entity whose id the schema doesn't know. If your mod has entities, pass `createBaseSchema` every entity id it has ever used, old and new:

```java
ModDataFixers.createBaseSchema(builder, List.of(OLD_WISP, WISP_ID));
```

Every later schema inherits the list. Listing your entities also lets your item renames reach the items they hold. Adding ids to the list later is safe: schemas describe how data is read, and nothing about them is saved.

Add one schema per data version, then the fixes for that version:

```java
Schema version1 = builder.addSchema(1, NamespacedSchema::new);
// fixes for version 1
Schema version2 = builder.addSchema(2, NamespacedSchema::new);
// fixes for version 2
```

Use `NamespacedSchema::new`, the same as vanilla, so ids without a namespace are read as `minecraft:` ids.

### Simple fixes

`SimpleFixes` covers the common cases:

| Method | Fixes |
|---|---|
| `addBlockRenameFix` | Block ids and block states, in chunk palettes, structures and everywhere else vanilla's schema marks a block. |
| `addBlockPropertyRenameFix` | One property of one block. Pass the block's current id. |
| `addItemRenameFix` | Item ids, in inventories, containers and everywhere else vanilla's schema marks an item. |
| `addBiomeRenameFix` | Biome ids, in chunk biome palettes and everywhere else vanilla's schema marks a biome. |
| `addEntityRenameFix` | Entity ids, everywhere vanilla's own entity renames reach. Both ids must be in the list passed to `createBaseSchema`. |

For anything else, write a `DataFix` the way vanilla does and add it with `builder.addFixer`.

### Entity renames

`addEntityRenameFix` uses vanilla's `SimplestEntityRenameFix`, the same fix Minecraft uses for its own entity renames. It renames the entity in:

- Entity storage, including passengers, the entity a player rides, shoulder entities and thrown ender pearls.
- Spawners and trial spawners.
- Items that store an entity, like spawn eggs, and the bees in beehives.
- Structure templates.
- The `killed` and `killed_by` statistics, entity hover text in text components, and the `allowed_entities` of the `equippable` item component.

If the old or new id isn't in the schema, `addEntityRenameFix` throws an `IllegalArgumentException` naming it.

Entity renames are based on [QSL pull request #213](https://github.com/QuiltMC/quilt-standard-libraries/pull/213) by xanderstuff, which was never merged.

### What gets fixed

Your fixes run on everything vanilla upgrades with its fixer: chunks, entities, points of interest, players, level data, saved data, structure templates (including the ones in data packs), statistics, advancements, hotbars and debug screen profiles. `options.txt` isn't included.

Your fixes always see data that vanilla has already brought to the current Minecraft version. A world from an older Minecraft version first goes through all of vanilla's fixes, then through yours.

### When to register

Call `registerFixer` from your mod initializer. Once FQSL has fixed or saved any data, the list of fixers is closed, and registering throws an `IllegalStateException`.

## Gotchas

- Data with no version entry for your mod counts as version 0. That includes worlds made before your mod was installed, so every fix runs on them once. Write fixes that leave data alone when it doesn't have the old form, the way renames do.
- Never change a fix after you've released it. Add a new data version instead.
- Block states are saved either as a plain block id, for the default state, or as `{id, properties}`. `SimpleFixes` handles both. Your own block state fixes have to as well.
- Entity ids in commands, like the ones in command blocks and functions, aren't fixed, the same as for vanilla's renames. Neither are entity ids in data packs, like entity type tags, since data packs aren't upgraded.
- An entity whose id isn't in the schema is skipped by every fix, including your item renames for the items it holds. List all of your entities in `createBaseSchema`, even ones you never rename.
- Downgrading a mod doesn't undo its fixes. Data saved by a newer version of your mod keeps its higher version, and older versions leave it alone.
- Optimizing a world from the world selection screen only rewrites chunks that need vanilla fixes. Chunks that only need your fixes are fixed the next time they load.
- `FileFixerUpper`, which moves and splits whole files between Minecraft versions, isn't covered. Your fixes run on each file's data after it has been moved.

## Differences from QSL

- Package `com.digi.fqsl.datafixer.api` instead of `org.quiltmc.qsl.datafixerupper.api`.
- `QuiltDataFixes` is now `ModDataFixers`. `registerFixer`, `createBaseSchema` and `getModDataVersion` work the same way.
- `QuiltDataFixerBuilder` is gone. Use vanilla's `DataFixerBuilder` and `builder.build().fixer()`.
- `registerClientFixer` is gone. One fixer covers client data like hotbars too.
- Versions are saved in one `fqsl:DataVersions` compound instead of a `<mod id>_DataVersion` field per mod.
- Vanilla now skips chunks that are already at the current Minecraft version. FQSL still runs mod fixes on them, which is the usual case after a mod update.
- `addBlockRenameFix`, `addItemRenameFix` and `addBiomeRenameFix` take a map of renames instead of one old and one new id. `addBlockPropertyRenameFix` is new.
- `addEntityRenameFix` is new. It comes from an unmerged QSL pull request, so QSL never had it.
- QSL turned its data fixer module off for its last Minecraft versions. FQSL rebuilt it for newer ones.
