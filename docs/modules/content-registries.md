# Content Registries

`fqsl-content-registries` lets data packs decide how well blocks burn, what frequency a game event has for sculk sensors, and how much a block next to an enchanting table counts. Fabric API can set the first two from code; this module makes all three data driven, and data pack values win over code.

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl-content-registries:1.0.0+26.4")
}
```

## Minimal example

Make stone burn like planks with `data/fqsl/attachments/minecraft/block/flammable.json`:

```json
{
	"values": {
		"minecraft:stone": {
			"ignite_odds": 5,
			"burn_odds": 20
		}
	}
}
```

Or from code:

```java
BlockContentRegistries.FLAMMABLE.put(Blocks.CLAY, new FlammableBlockEntry(15, 100));
```

## Concepts

The module has three attachments, all built on [Registry Entry Attachments](registry-entry-attachments.md). Every one of them is `COMMON`, so the server's values reach clients that have FQSL.

| Attachment | Registry | Value | Replaces |
|---|---|---|---|
| `BlockContentRegistries.FLAMMABLE` (`fqsl:flammable`) | block | `FlammableBlockEntry` | The odds `FireBlock` reads for the block |
| `BlockContentRegistries.ENCHANTING_BOOSTER` (`fqsl:enchanting_booster`) | block | float, 0 to 15 | How much the block counts as an enchanting table bookshelf |
| `GameEventContentRegistries.SCULK_FREQUENCY` (`fqsl:sculk_frequency`) | game event | int, 1 to 15 | The frequency sculk sensors give the event |

When an entry has no value, the game behaves as if this module weren't installed. Values set through Fabric's `FlammableBlockRegistry` and `VibrationFrequencyRegistry` keep working, and an attachment value for the same entry overrides them.

### Flammability

`FlammableBlockEntry` holds the two odds `FireBlock` uses:

- `igniteOdds`: how likely fire is to spread onto an air block next to this block. 0 means fire never spreads to it.
- `burnOdds`: how likely the block is to burn away. 0 means it never burns away.

Vanilla planks use 5 and 20, leaves 30 and 60. Waterlogged blocks never burn, whatever their value.

### Enchanting boosters

An enchanting table counts the blocks in `#minecraft:enchantment_power_provider` around it, at most 15. With this module, each of those blocks adds its `ENCHANTING_BOOSTER` value instead of 1. Blocks without a value still add 1, the total is rounded down, and vanilla's cap of 15 still applies.

A booster value alone doesn't make a block count. It also has to be in `#minecraft:enchantment_power_provider`, and the block between it and the table has to be in `#minecraft:enchantment_power_transmitter`, as for bookshelves.

### Sculk frequencies

Sculk sensors output a frequency from 1 to 15 for each game event they hear, and calibrated sculk sensors filter on it. `SCULK_FREQUENCY` sets that frequency. Sensors only hear events in `#minecraft:vibrations`, so a new event needs both a frequency and that tag.

## More examples

### A block that counts as two bookshelves

`data/fqsl/attachments/minecraft/block/enchanting_booster.json`:

```json
{
	"values": {
		"minecraft:diamond_block": 7.5
	}
}
```

`data/minecraft/tags/block/enchantment_power_provider.json`:

```json
{
	"values": [
		"minecraft:diamond_block"
	]
}
```

Two diamond blocks around a table now count as 15 bookshelves, which is the maximum.

### Changing a sculk frequency

`data/fqsl/attachments/minecraft/game_event/sculk_frequency.json`:

```json
{
	"values": {
		"minecraft:eat": 3
	}
}
```

### Keeping a block vanilla

Each attachment has a filter tag. A block in it gets no value from this module, so the game behaves as if this module weren't installed for that block. Keep cobblestone from burning, whatever other packs set, with `data/fqsl/tags/block/filter/flammable.json`:

```json
{
	"values": [
		"minecraft:cobblestone"
	]
}
```

| Attachment | Filter tag |
|---|---|
| `FLAMMABLE` | block tag `fqsl:filter/flammable` |
| `ENCHANTING_BOOSTER` | block tag `fqsl:filter/enchanting_booster` |
| `SCULK_FREQUENCY` | game event tag `fqsl:filter/sculk_frequency` |

See [Filtering entries](registry-entry-attachments.md#filtering-entries) for how filters work.

### Reading values

The attachments are regular registry entry attachments, so you can read them anywhere:

```java
Optional<FlammableBlockEntry> entry = BlockContentRegistries.FLAMMABLE.get(Blocks.STONE);
```

`get` only returns values set through this module. It doesn't see vanilla's own flammability or frequencies, or values set through Fabric API.

## Data formats

See [Data formats](../data-formats.md#content-registries) for each file.

## Gotchas

- Setting both odds to 0 makes a vanilla flammable block fireproof, because attachment values replace the vanilla ones instead of adding to them.
- Booster values are added before rounding: three blocks worth 0.5 count as 1, not 0.
- Values outside the ranges above make the file entry invalid. It's logged and skipped.
- These values come from data packs, so a block that burns in one world may not burn in another.

## Differences from QSL

- Package `com.digi.fqsl.content.api` instead of `org.quiltmc.qsl.block.content.registry.api`, and the attachment namespace is `fqsl` instead of `quilt`.
- The flammable fields follow Mojang's names: QSL's `burn` is now `ignite_odds`, and QSL's `spread` is now `burn_odds`. The record components are `igniteOdds` and `burnOdds`.
- `ENCHANTING_BOOSTERS` (`quilt:enchanting_boosters`) is now `ENCHANTING_BOOSTER` (`fqsl:enchanting_booster`) and takes a plain number. The `EnchantingBooster` interface and booster types are gone.
- `SCULK_FREQUENCY` is new. QSL had no data driven sculk frequencies.
- The filter tags are new. They come from an unmerged QSL pull request, so QSL never had them.
- The compostable and fuel attachments are gone: in newer versions of Minecraft, items have `minecraft:compostable` and `minecraft:cooking_fuel` components, which you can set from code with Fabric's `DefaultItemComponentEvents`.
- The flattenable, strippable, oxidizable and waxable attachments are gone. In newer versions of Minecraft, shovels, axes, hoes and honeycomb change blocks through the data driven `minecraft:block_transformer` registry, which Fabric's `BlockTransformerEvents` can modify from code. Oxidation stages are set with Fabric's `OxidizableBlocksRegistry`.
