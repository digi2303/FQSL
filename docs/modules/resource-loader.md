# Resource Loader

`fqsl-resource-loader` lets you add resource packs and data packs from code. You can build their files in memory, change them between reloads, and run code when the client reloads its resources.

Fabric API loads the files in your mod's `assets` and `data` folders, but those are fixed when you build the mod. Recipes made from a config file, textures generated at startup, or a copy of another mod's data need packs that exist only while the game runs.

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl-resource-loader:1.0.0+26.4")
}
```

## Minimal example

A recipe that exists only in memory:

```java
public static final InMemoryPackResources GENERATED = new InMemoryPackResources(
		new PackLocationInfo("example:generated", Component.literal("Generated recipes"), PackSource.BUILT_IN, Optional.empty()),
		PackType.SERVER_DATA);

@Override
public void onInitialize() {
	GENERATED.putText(Identifier.fromNamespaceAndPath("example", "recipe/dirt_to_diamond.json"), """
			{
				"type": "minecraft:crafting_shapeless",
				"ingredients": ["minecraft:dirt"],
				"result": {"id": "minecraft:diamond"}
			}
			""");
	PackRegistrationEvents.defaultPacks(PackType.SERVER_DATA).register(context -> context.addPack(GENERATED));
}
```

Every world now has the recipe, the same as if it were in your mod's `data` folder.

## Concepts

### In-memory packs

`InMemoryPackResources` is a pack whose files you put in from code. Each pack is either a data pack or a resource pack, which you choose with its `PackType`.

| Method | Does |
|---|---|
| `putText(id, text)`, `putJson(id, json)`, `putBytes(id, bytes)` | Adds or replaces a file. The id is the file's path in its namespace, like `example:recipe/dirt_to_diamond.json`. |
| `putRoot(path, bytes)` | Adds a file next to the namespaces, like `pack.mcmeta` or `pack.png`. |
| `remove(id)` | Removes a file. |
| `clear()` | Removes every file. |

Packs can be changed at any time. The game sees the change at the next reload: `/reload` for data packs, F3+T for resource packs.

### Registering packs

`PackRegistrationEvents.defaultPacks(type)` and `topPacks(type)` run each time the game builds its list of packs, on every load and reload. Add packs with `context.addPack`.

| Event | Where the packs go |
|---|---|
| `defaultPacks` | Above vanilla and mod files, below every other pack. Players' packs override them. |
| `topPacks` | Above every other pack. Nothing overrides them. |

Registered packs are always on and don't show up in the pack screens.

The context's `resourceManager()` reads the packs below yours, so you can build a pack from what's already loaded:

```java
PackRegistrationEvents.defaultPacks(PackType.SERVER_DATA).register(context -> {
	InMemoryPackResources copies = new InMemoryPackResources(
			new PackLocationInfo("example:copies", Component.literal("Copies"), PackSource.BUILT_IN, Optional.empty()),
			PackType.SERVER_DATA);

	try (InputStream input = context.resourceManager().open(Identifier.withDefaultNamespace("recipe/stick.json"))) {
		copies.putBytes(Identifier.fromNamespaceAndPath("example", "recipe/copied_stick.json"), input.readAllBytes());
	} catch (IOException e) {
		throw new RuntimeException(e);
	}

	context.addPack(copies);
});
```

### Client reload events

`ClientResourceReloadEvents.START` and `END` run around every client resource reload, including the first one at startup:

```java
ClientResourceReloadEvents.START.register((client, resourceManager, firstReload) -> {
	starts++;

	if (firstReload) {
		firstReloads++;
	}
});
ClientResourceReloadEvents.END.register((client, resourceManager, firstReload, error) -> {
	if (error == null) {
		ends++;
	}
});
```

`START` runs before any reload listener. `END` runs on the client thread after every listener has finished, with the error if the reload failed. For data pack reloads on the server, use Fabric API's `ServerLifecycleEvents.START_DATA_PACK_RELOAD` and `END_DATA_PACK_RELOAD`.

## Gotchas

- The registration events run on the thread that's loading, which is often not the main thread. Keep listeners quick and thread safe.
- Build files before the reload, or in the listener. A pack changed during a reload may be read half changed.
- The context's `resourceManager()` doesn't include other default or top packs.
- Default and top packs are added to every resource manager the game builds for that pack type, including the one used while creating a world.
- Clients get data pack registry entries from your packs in full, the same as from any pack they don't have.

## Differences from QSL

- Package `com.digi.fqsl.resource.api` instead of `org.quiltmc.qsl.resource.loader.api`.
- `InMemoryPack` and `MutablePack` are one class, `InMemoryPackResources`, which can always be changed.
- `GroupPack` is gone. Add each pack on its own.
- `ResourceLoader.get(type).getRegisterDefaultPackEvent()` and `getRegisterTopPackEvent()` are now `PackRegistrationEvents.defaultPacks(type)` and `topPacks(type)`. The callback gets a `PackRegistrationEvents.Context`.
- `ResourceLoaderEvents` for data pack reloads are gone. Fabric API's `ServerLifecycleEvents` have the same events.
- `ClientResourceLoaderEvents.START_PACK_RELOAD` and `END_PACK_RELOAD` are now `ClientResourceReloadEvents.START` and `END`.
- `ResourceLoader.newFileSystemPack` is gone. Vanilla's `PathPackResources` reads a pack from a folder.
- Built-in mod packs and reload listeners are in Fabric API's `ResourceLoader`.
