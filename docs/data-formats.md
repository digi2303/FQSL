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

