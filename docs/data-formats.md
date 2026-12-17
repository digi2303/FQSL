# Data formats

Every JSON format FQSL reads from data packs and resource packs, with a full example of each.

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

### Content registry filter tags

Blocks or game events in these tags get no value from this module, and keep their vanilla behavior. They use the [filter tag](#filter-tags) format.

| Attachment | Tag file |
|---|---|
| Flammable | `data/fqsl/tags/block/filter/flammable.json` |
| Enchanting booster | `data/fqsl/tags/block/filter/enchanting_booster.json` |
| Sculk frequency | `data/fqsl/tags/game_event/filter/sculk_frequency.json` |

## Data callbacks

Path: `data/<namespace>/<source namespace>/<source path>/<path>.json`, where the source is the id a mod passed to `DynamicEventCallbackSource.create`. Module: [Data Callbacks](modules/data-callbacks.md).

| Field | Type | Default | Meaning |
|---|---|---|---|
| `type` | id | required | The listener type, registered by the mod that owns the event. |
| `phase` | id | `fabric:default` | The event phase the listener runs in. |

The other fields depend on the type. Built-in predicates, for fields a listener type reads as a predicate:

| Type | Fields | Matches |
|---|---|---|
| `fqsl:always` | none | Everything |
| `fqsl:never` | none | Nothing |
| `fqsl:and` | `values`: list of predicates | When every predicate matches |
| `fqsl:or` | `values`: list of predicates | When any predicate matches |
| `fqsl:not` | `value`: predicate | When the predicate doesn't match |

```json
{
	"type": "example:log",
	"message": "not dirt",
	"condition": {
		"type": "fqsl:or",
		"values": [
			{"type": "fqsl:never"},
			{"type": "fqsl:not", "value": {"type": "example:is_item", "item": "minecraft:dirt"}}
		]
	}
}
```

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

### Filter tags

Path: `data/<namespace>/tags/<registry path>/filter/<attachment path>.json`, a regular tag file in the attachment's registry. The tag for attachment `example:weight` on blocks is `example:filter/weight`. Entries in it get no value from the attachment.

```json
{
	"values": [
		"minecraft:gravel",
		"#minecraft:sand"
	]
}
```

## Surface rules

Path: `data/<namespace>/fqsl/material_rule_addition/<path>.json`. Module: [Surface Rules](modules/surface-rules.md).

| Field | Type | Default | Meaning |
|---|---|---|---|
| `settings` | id, list of ids, or tag | required | The noise settings, from `worldgen/noise_settings`, whose dimensions get the rule. |
| `rule` | material rule, or id | required | The rule to add, written inline or as the id of a file in `worldgen/material_rule`. |
| `append` | boolean | `false` | Put the rule after the original rule instead of before every other rule. |

```json
{
	"settings": ["minecraft:overworld", "minecraft:large_biomes"],
	"rule": "example:red_sand_peaks"
}
```
