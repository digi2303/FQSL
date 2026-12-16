# Data formats

Every JSON format FQSL reads from data packs and resource packs, with a full example of each.

## Registry entry attachments

Path: `data/<namespace>/attachments/<registry namespace>/<registry path>/<attachment path>.json`, or `assets/...` for client attachments. Module: [Registry Entry Attachments](modules/registry-entry-attachments.md).

```json
{
	"replace": false,
	"values": {
		"minecraft:dirt": 7,
		"#minecraft:logs": 4
	}
}
```

| Field | Type | Default | Meaning |
|---|---|---|---|
| `replace` | boolean | `false` | Drop the values that lower priority packs set for this attachment. |
| `values` | object or array | required | The values. |

As an object, each key is an entry id, or a tag id starting with `#`, and each value is the attachment's value.

As an array, each element is an object:

| Field | Type | Default | Meaning |
|---|---|---|---|
| `id` | string | required | Entry id, or tag id starting with `#`. |
| `value` | any | required | The attachment's value. |
| `required` | boolean | `true` | When `false`, an id that isn't in the registry is skipped without a warning. |

```json
{
	"values": [
		{ "id": "minecraft:oak_log", "value": 9 },
		{ "id": "othermod:heavy_block", "value": 99, "required": false }
	]
}
```

## Content registries

These are registry entry attachments, so they use the format above. Module: [Content Registries](modules/content-registries.md).

### Flammable

Path: `data/fqsl/attachments/minecraft/block/flammable.json`. Each value is an object:

| Field | Type | Default | Meaning |
|---|---|---|---|
| `ignite_odds` | int, 0 or more | required | How likely fire spreads onto air next to the block. |
| `burn_odds` | int, 0 or more | required | How likely the block burns away. |

```json
{
	"values": {
		"minecraft:stone": { "ignite_odds": 5, "burn_odds": 20 }
	}
}
```

### Enchanting booster

Path: `data/fqsl/attachments/minecraft/block/enchanting_booster.json`. Each value is a number from 0 to 15, the number of bookshelves the block counts as.

```json
{
	"values": {
		"minecraft:diamond_block": 7.5
	}
}
```

### Sculk frequency

Path: `data/fqsl/attachments/minecraft/game_event/sculk_frequency.json`. Each value is an integer from 1 to 15.

```json
{
	"values": {
		"minecraft:eat": 3
	}
}
```
