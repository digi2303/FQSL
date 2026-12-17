# Data Callbacks

`fqsl-data-callbacks` lets data packs add listeners to your events. You define listener types with codecs, and data packs write JSON files that use them.

Fabric events only take listeners from code. If you want pack makers to change what your mod does, say, log a message or give an item when something happens, you'd have to write a data loader, a codec for each kind of action, and the code that swaps listeners on `/reload`.

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl-data-callbacks:1.0.0+26.4")
}
```

## Minimal example

A listener interface that extends `CodecAware`:

```java
@FunctionalInterface
public interface StackModifier extends CodecAware {
	void modify(ItemStack stack, List<String> log);

	// Listeners only registered in code don't need a codec.
	@Override
	default Identifier codecId() {
		throw new UnsupportedOperationException("Not loaded from data");
	}
}
```

A listener type that data packs can use:

```java
public record LogModifier(String message, CodecAwarePredicate<ItemStack> condition) implements StackModifier {
	public static final Identifier CODEC_ID = Identifier.fromNamespaceAndPath("example", "log");
	public static final MapCodec<LogModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Codec.STRING.fieldOf("message").forGetter(LogModifier::message),
			ExampleCallbacks.STACK_PREDICATES.codec().optionalFieldOf("condition", new AlwaysPredicate<>()).forGetter(LogModifier::condition)
	).apply(instance, LogModifier::new));

	@Override
	public void modify(ItemStack stack, List<String> log) {
		if (this.condition.test(stack)) {
			log.add(this.message);
		}
	}

	@Override
	public Identifier codecId() {
		return CODEC_ID;
	}
}
```

The event, the codec map and the source:

```java
public static final Identifier LATE = Identifier.fromNamespaceAndPath("example", "late");
public static final Event<StackModifier> MODIFY_STACK = EventFactory.createWithPhases(StackModifier.class, listeners -> (stack, log) -> {
	for (StackModifier listener : listeners) {
		listener.modify(stack, log);
	}
}, Event.DEFAULT_PHASE, LATE);
public static final CodecMap<StackModifier> STACK_MODIFIERS = new CodecMap<>();

@Override
public void onInitialize() {
	STACK_MODIFIERS.register(LogModifier.CODEC_ID, LogModifier.CODEC);

	source = DynamicEventCallbackSource.create(Identifier.fromNamespaceAndPath("example", "stack_modifiers"), STACK_MODIFIERS, MODIFY_STACK, listeners -> (stack, log) -> {
		for (StackModifier listener : listeners.get()) {
			listener.modify(stack, log);
		}
	});
}
```

A data pack listener, in `data/example/example/stack_modifiers/a_first.json`:

```json
{"type": "example:log", "message": "first"}
```

Calling `MODIFY_STACK` now logs "first". Change or remove the file and `/reload`, and the listener changes with it.

## Concepts

### Codec maps

A `CodecMap<T>` maps ids to the codecs of the types that implement `T`. Its `codec()` reads and writes an object whose `type` field names the codec, and each value says which codec it uses with `codecId()`. Registering an id twice throws.

### Sources

`DynamicEventCallbackSource.create(id, codecs, event, combiner)` loads every JSON file under `data/<namespace>/<id namespace>/<id path>/` with the codec map, on every data pack load and reload. Each file is one listener, and its id is the file's namespace and path: `data/example/example/stack_modifiers/a_first.json` is `example:a_first`.

The combiner turns a supplier of the current listeners into one listener that calls them all. FQSL registers it on your event once per phase, and swaps the list behind it on reload.

You can also register listeners in code:

```java
source.register(Identifier.fromNamespaceAndPath("example", "b_code"), (stack, log) -> log.add("code"));
```

### Order and phases

Within a phase, listeners run in the order of their ids. A data pack listener replaces a code listener with the same id.

A file picks a phase with `phase`, which must be one your event orders:

```json
{"type": "example:log", "message": "late", "phase": "example:late"}
```

### Predicates

`CodecAwarePredicate<T>` is a `Predicate<T>` that data packs can write. `CodecAwarePredicate.createCodecMap()` makes a codec map with the built-in predicates, and you register your own types on it:

```java
public static final CodecMap<CodecAwarePredicate<ItemStack>> STACK_PREDICATES = CodecAwarePredicate.createCodecMap();
```

```java
STACK_PREDICATES.register(IsItemPredicate.CODEC_ID, IsItemPredicate.CODEC);
```

See [Data formats](../data-formats.md#data-callbacks) for the built-in predicates.

## Data formats

A listener file is the listener's own fields, plus `type` and an optional `phase`:

```json
{
	"type": "example:log",
	"message": "diamond",
	"condition": {
		"type": "fqsl:and",
		"values": [
			{"type": "example:is_item", "item": "minecraft:diamond"},
			{"type": "fqsl:not", "value": {"type": "fqsl:never"}}
		]
	}
}
```

| Field | Required | Description |
|---|---|---|
| `type` | Yes | The id of a codec in the source's codec map. |
| `phase` | No | The event phase to run in. Defaults to `fabric:default`. |

## Gotchas

- Listeners from data only exist where data packs are loaded: on servers, including the one inside singleplayer. A client connected to another server has only the listeners registered in code.
- A file that doesn't parse is skipped, and the error is logged with the file's id and pack.
- Listener codecs can read registry entries, like items, because files are parsed with the server's registries.
- Create sources while your mod initializes, before the first data pack load.

## Differences from QSL

- Package `com.digi.fqsl.datacallback.api` instead of `org.quiltmc.qsl.data.callback.api`.
- `CodecAware.getCodecId()` is now `codecId()`, and it's required.
- `CodecMap` takes `MapCodec`s, and `createDelegatingCodec(descriptor)` is now `codec()`. `lookup` is now `get`.
- `new DynamicEventCallbackSource(...)` is now `DynamicEventCallbackSource.create(...)`, which loads files on reload by itself. `update(resourceManager)` is gone. The listener class argument is gone, and the combiner gets a `Supplier<List<T>>` instead of `Supplier<T[]>`.
- Built-in predicates use the `fqsl` namespace, and `PredicateCodecMap` is now `CodecAwarePredicate.createCodecMap()`.
- The `quilt:nothing` operation is gone. To turn off a listener, give a data pack listener its id that does nothing, such as one whose condition is `fqsl:never`.
- `CodecHelpers.listOrValue` is gone. Use vanilla's `ExtraCodecs.compactListCodec`.
