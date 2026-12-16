# Surface Rules

`fqsl-surface-rules` lets several mods and data packs add material rules to the same dimension. Material rules decide which block every solid position of a noise generated world becomes: grass and sand on the surface, stone and deepslate underground, ore veins, bedrock. A data pack can replace a rule file such as `minecraft:overworld`, but two packs that both replace it can't both win. With this module, each one adds its rules and the original rule stays in place.

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl-surface-rules:1.0.0+26.4")
}
```

## Minimal example

Cover Overworld mountains above y 120 with red sand:

```java
public static final MaterialRule RED_SAND_PEAKS = MaterialRules.ifTrue(
		MaterialRules.abovePreliminarySurface(),
		MaterialRules.ifTrue(
				MaterialRules.stoneDepthCheck(0, false, CaveSurface.FLOOR),
				MaterialRules.ifTrue(MaterialRules.yBlockCheck(VerticalAnchor.absolute(120), 0), MaterialRules.state(Blocks.RED_SAND.defaultBlockState()))
		)
);

@Override
public void onInitialize() {
	SurfaceRuleEvents.MODIFY_OVERWORLD.register(context -> {
		if (context.hasSurface()) {
			context.materialRules().addFirst(RED_SAND_PEAKS);
		}
	});
}
```

## Concepts

### The rule list

Every event gets a context whose `materialRules()` is a mutable list. It starts with one element, the dimension's original rule. When the listeners are done, FQSL wraps the list in a `minecraft:sequence` rule: for each position, the rules are tried in order and the first one that gives a block wins.

So `addFirst` puts your rule in front of the original, which is what you want almost every time. `add` puts it after, where it only matters for positions the original rule leaves empty, and vanilla's rules leave none.

A rule placed first wins over everything, including stone, ore veins and bedrock. Wrap it in conditions that limit it to the positions you mean, as the example does with `above_preliminary_surface` and `stone_depth`.

### Which event fires

The event depends on the dimension's noise settings:

| Noise settings | Event | `hasSurface` | `hasBedrockRoof` | `hasBedrockFloor` |
|---|---|---|---|---|
| `minecraft:overworld`, `minecraft:large_biomes`, `minecraft:amplified` | `MODIFY_OVERWORLD` | true | false | true |
| `minecraft:caves` | `MODIFY_OVERWORLD` | false | true | true |
| `minecraft:floating_islands` | `MODIFY_OVERWORLD` | false | false | false |
| `minecraft:nether` | `MODIFY_NETHER` | | | |
| `minecraft:end` | `MODIFY_THE_END` | | | |
| Anything else | `MODIFY_GENERIC` | | | |

Only one event fires for a dimension. Use `context.settings()` to tell dimensions apart inside `MODIFY_GENERIC`, for example `context.settings().is(MY_SETTINGS)`.

### When listeners run

Listeners run once for each noise generated dimension when the server loads it: when a dedicated server starts, or when you open a singleplayer world. They don't run again on `/reload`, because Minecraft doesn't reload world generation settings either. Flat and debug worlds don't use material rules, so nothing fires for them.

Since a listener can run several times in one game session, it should only change the list.

### Phases

Each event has two phases, Fabric's default phase and `SurfaceRuleEvents.REMOVE_PHASE`, which runs after it. Register in the remove phase when you take rules out of the list, so you see the rules other mods added first:

```java
SurfaceRuleEvents.MODIFY_OVERWORLD.register(SurfaceRuleEvents.REMOVE_PHASE, context -> context.materialRules().remove(REMOVED_RULE));
```

## More examples

### Rules that depend on biomes

`context.registries()` holds the world's registries, so you can build conditions that need them:

```java
SurfaceRuleEvents.MODIFY_OVERWORLD.register(context -> {
	HolderGetter<Biome> biomes = context.registries().lookupOrThrow(Registries.BIOME);

	context.materialRules().addFirst(MaterialRules.ifTrue(
			MaterialRules.isBiome(biomes, Biomes.DESERT),
			MaterialRules.ifTrue(MaterialRules.stoneDepthCheck(0, false, CaveSurface.FLOOR), MaterialRules.state(Blocks.RED_SAND.defaultBlockState()))
	));
});
```

### Adding a rule from a data pack

Data packs add rules through the `fqsl:material_rule_addition` registry. This file puts a layer of tinted glass at y 20 in the Nether, `data/example/fqsl/material_rule_addition/tinted_glass_band.json`:

```json
{
	"settings": "minecraft:nether",
	"rule": {
		"type": "minecraft:condition",
		"if_true": {
			"type": "minecraft:y_above",
			"anchor": { "absolute": 20 },
			"surface_depth_multiplier": 0,
			"add_stone_depth": false
		},
		"then_run": {
			"type": "minecraft:condition",
			"if_true": {
				"type": "minecraft:not",
				"invert": {
					"type": "minecraft:y_above",
					"anchor": { "absolute": 21 },
					"surface_depth_multiplier": 0,
					"add_stone_depth": false
				}
			},
			"then_run": {
				"type": "minecraft:block",
				"result_state": "minecraft:tinted_glass"
			}
		}
	}
}
```

`rule` can also be the id of a rule in `worldgen/material_rule`, so you can keep the rule in its own file and reuse it.

## Data formats

See [Data formats](../data-formats.md#surface-rules) for every field.

## Gotchas

- Order between code and data: the code listeners run first. Then the data pack additions go in, sorted by their id: additions without `append` go in front of everything, additions with `append` go at the end. Data packs can override what mods add.
- Code listeners don't see data pack additions in `materialRules()`, so the remove phase can't take them out.
- The registry entries for noise settings aren't changed. Code that reads `NoiseGeneratorSettings.materialRule()` gets the original rule.
- A dimension that writes its noise settings inline in the dimension file, instead of naming them by id, fires `MODIFY_GENERIC`, and data pack additions never apply to it.
- Rules change new chunks only. Chunks that were already generated keep their blocks.

## Differences from QSL

- Package `com.digi.fqsl.surface.api` instead of `org.quiltmc.qsl.worldgen.surface_rule.api`.
- Minecraft now calls surface rules material rules: lists hold `MaterialRule` from `net.minecraft.world.level.levelgen.material.rule` instead of `SurfaceRules.MaterialRule`, and you build them with `MaterialRules`.
- The callback interfaces are `OverworldModifier`, `NetherModifier`, `TheEndModifier` and `GenericModifier`, and the generic method is `modifyGenericRules`.
- `identifier()` is replaced by `settings()`, which returns the noise settings holder. `resourceManager()` is replaced by `registries()`.
- `MODIFY_GENERIC` has the remove phase too.
- Rules are added when a dimension loads instead of while registries load, and the noise settings registry is left unchanged.
- The `MODIFY_*_DATA` sources, `MODIFY_*_CODECS` and `AddMaterialRuleCallback` are replaced by the `fqsl:material_rule_addition` registry. An addition names the noise settings it applies to with `settings`, which takes an id, a list or a tag.
