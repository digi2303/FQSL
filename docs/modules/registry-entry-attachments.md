# Registry Entry Attachments

`fqsl-registry-entry-attachments` lets you attach a value to blocks, items or any other entry of a static registry, set it from code, and let data packs or resource packs change it. Think of it as a data driven `Map<Block, V>` that also understands tags.

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl-registry-entry-attachments:1.0.0+26.4")
}
```

## Minimal example

```java
public static final RegistryEntryAttachment<Block, Integer> WEIGHT = RegistryEntryAttachment
		.intRangeBuilder(BuiltInRegistries.BLOCK, Identifier.fromNamespaceAndPath("example", "weight"), 0, 100)
		.defaultValue(10)
		.build();

@Override
public void onInitialize() {
	WEIGHT.put(Blocks.STONE, 50);
}
```

`WEIGHT.get(Blocks.STONE)` returns `Optional[50]`, and every other block returns the default, `Optional[10]`. A data pack can change any of them with `data/example/attachments/minecraft/block/weight.json`:

```json
{
	"values": {
		"minecraft:dirt": 7,
		"#minecraft:logs": 4
	}
}
```

## Concepts

An attachment belongs to one registry and has an id, a codec for its values and a side.

`get(entry)` looks for a value in this order and returns the first it finds:

1. A data value set for the entry itself.
2. A data value set for a tag the entry is in. When several tags match, the one loaded last wins.
3. A code value for the entry, from `put(entry, value)`.
4. A code value for a tag, from `put(tag, value)`.
5. The default value, if the attachment has one.

Data values always win over code values, so packs can override what mods set.

The side decides where data values come from:

| Side | Loaded from | Synced to clients |
|---|---|---|
| `COMMON` | `data/` in data packs | Yes |
| `SERVER` | `data/` in data packs | No |
| `CLIENT` | `assets/` in resource packs | No |

`COMMON` is the default. Values reload on `/reload` (data) or F3+T (resources). Players joining a server that has FQSL get the server's `COMMON` values; on a server without FQSL they only see code values and defaults.

## More examples

### Values with your own type

Any `Codec` works. Pass a `StreamCodec` too if the default, which encodes through the codec as NBT, isn't compact enough:

```java
public record Glow(int level, boolean pulsing) {
	public static final Codec<Glow> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.fieldOf("level").forGetter(Glow::level),
			Codec.BOOL.optionalFieldOf("pulsing", false).forGetter(Glow::pulsing)
	).apply(instance, Glow::new));
}

public static final RegistryEntryAttachment<Block, Glow> GLOW = RegistryEntryAttachment
		.builder(BuiltInRegistries.BLOCK, Identifier.fromNamespaceAndPath("example", "glow"), Glow.CODEC)
		.build();
```

### Client only values

```java
public static final RegistryEntryAttachment<Item, Float> SHINE = RegistryEntryAttachment
		.floatRangeBuilder(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath("example", "shine"), 0, 1)
		.side(RegistryEntryAttachment.Side.CLIENT)
		.build();
```

Resource packs set it in `assets/example/attachments/minecraft/item/shine.json`.

### Defaults that depend on the entry

`defaultValue` also takes a `DefaultValueProvider`, a function from the entry to its default. Returning `null` means the entry has no value.

### Listing values

`entries()` streams every entry that has a data or code value. Entries that only have a default aren't included.

## Data formats

The file for attachment `<namespace>:<path>` on registry `<registry namespace>:<registry path>` is:

```
data/<namespace>/attachments/<registry namespace>/<registry path>/<path>.json
```

For `CLIENT` attachments, replace `data` with `assets`. See [Data formats](../data-formats.md#registry-entry-attachments) for every field.

## Gotchas

- Build your attachments while your mod initializes, for example in static fields of a class your initializer touches. Values for an attachment created after the first load only appear on the next reload.
- Attachments only work on static registries, the ones in `BuiltInRegistries`. Biomes, damage types and other registries that data packs define get new objects for every world, so `build()` throws `IllegalArgumentException` for them.
- An id that isn't in the registry logs a warning with the file and pack name. If the entry comes from a mod that might not be installed, use the array form and set `"required": false`.
- An invalid value or a broken file logs an error and is skipped. The rest of the file, and other packs, still load.
- `put` replaces earlier code values for the same entry or tag.

## Differences from QSL

- Package `com.digi.fqsl.attachment.api` instead of `org.quiltmc.qsl.registry.attachment.api`.
- Builders and `get(registry, id)` don't take a `Class<V>`.
- `Side.BOTH` is called `Side.COMMON`.
- `remove`, the value added and value removed events, `keySet`, `tagKeySet` and the iterators are gone. Use `entries()` to list values.
- The `long`, `double` and dispatched builders are gone. Use `builder` with `Codec.LONG`, `Codec.DOUBLE` or your own dispatch codec.
- Values are synced with Fabric networking, only to clients that have FQSL.
- The file format and paths are unchanged, so existing data packs keep working.
