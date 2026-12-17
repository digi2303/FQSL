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

`get(entry)` returns nothing for an entry the attachment filters out (see [Filtering entries](#filtering-entries)). For any other entry it looks for a value in this order and returns the first it finds:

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

`entries()` streams every entry that has a data or code value. Entries that only have a default aren't included, and neither are filtered entries.

### Filtering entries

Some entries should never get a value. A validator keeps them out from code:

```java
public static final RegistryEntryAttachment<Block, Integer> STRIP_TIME = RegistryEntryAttachment
		.intBuilder(BuiltInRegistries.BLOCK, Identifier.fromNamespaceAndPath("example", "strip_time"))
		.validator(block -> block.defaultBlockState().hasProperty(BlockStateProperties.AXIS))
		.defaultValue(20)
		.build();
```

`STRIP_TIME.get(Blocks.OAK_LOG)` returns `Optional[20]`, and `STRIP_TIME.get(Blocks.STONE)` returns `Optional.empty`: stone has no `axis` property, so it doesn't get the default either. `put` throws `IllegalArgumentException` for an entry the validator rejects, and a pack value for one is skipped with a warning.

Packs filter entries with the attachment's filter tag. For `example:weight` on blocks, that's the block tag `example:filter/weight`, in `data/example/tags/block/filter/weight.json`:

```json
{
	"values": [
		"minecraft:gravel"
	]
}
```

Gravel then has no weight: data values, code values, tag values and the default are all ignored for it. `filterTag()` returns the tag's key.

A filtered entry is ignored entirely:

- A data value set for the entry itself is dropped, with one warning naming the attachment, the entry and the reason.
- A tag value skips it without a warning, so `#minecraft:logs` can set every log but the filtered ones.
- A code value stays stored, so it comes back if a later reload takes the entry out of the filter tag.

Filtering follows tag reloads: `/reload` with a different filter tag changes the result of `get` right away. Clients use the server's tags, so `COMMON` attachments filter the same on both sides, and the server doesn't send values for entries it filters. `CLIENT` attachments use the same filter tag, which comes from the server's data packs, so on a server without your mod they filter nothing. To filter them there too, mark the filter tag with `ClientTagKeys.clientFallback` from [Client Tags](client-tags.md), and the client reads it from your mod's own tag files when the server has none.

Entry filters are based on [QSL pull request #260](https://github.com/QuiltMC/quilt-standard-libraries/pull/260) by OroArmor, which was never merged.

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
- Validators run often, at least once per entry after each reload. Keep them fast, and only read the entry itself, not world state.
- The filter tag is a regular tag in the attachment's registry, so `#example:filter/weight` works anywhere a block tag does. Don't put it in other tags by accident.

## Differences from QSL

- Package `com.digi.fqsl.attachment.api` instead of `org.quiltmc.qsl.registry.attachment.api`.
- Builders and `get(registry, id)` don't take a `Class<V>`.
- `Side.BOTH` is called `Side.COMMON`.
- `remove`, the value added and value removed events, `keySet`, `tagKeySet` and the iterators are gone. Use `entries()` to list values.
- The `long`, `double` and dispatched builders are gone. Use `builder` with `Codec.LONG`, `Codec.DOUBLE` or your own dispatch codec.
- Values are synced with Fabric networking, only to clients that have FQSL.
- Validators and filter tags are new. They come from an unmerged QSL pull request, so QSL never had them.
- The file format and paths are unchanged, so existing data packs keep working.
