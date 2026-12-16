# Entity Spawn Data

`fqsl-entity-spawn-data` sends extra data with an entity when it appears on a client. The client reads it before the entity's first tick, so the entity never shows up with the wrong color, size or contents, even for one frame.

Vanilla only sends a fixed set of fields when an entity spawns. Synched entity data works for values that change, but it needs a serializer for every type and costs a little on every update. Spawn data is for values that are set once.

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl-entity-spawn-data:1.0.0+26.4")
}
```

## Minimal example

A balloon with a color and an item it carries:

```java
public class Balloon extends PathfinderMob implements ExtendedSpawnDataEntity {
	private int color = 0xFFFFFF;
	private ItemStack cargo = ItemStack.EMPTY;

	public Balloon(EntityType<? extends Balloon> type, Level level) {
		super(type, level);
	}

	@Override
	public void writeAdditionalSpawnData(RegistryFriendlyByteBuf buffer) {
		buffer.writeInt(this.color);
		ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, this.cargo);
	}

	@Override
	public void readAdditionalSpawnData(RegistryFriendlyByteBuf buffer) {
		this.color = buffer.readInt();
		this.cargo = ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);
	}
}
```

That's all. You don't register anything, and you don't change how the entity is spawned.

## Concepts

### When the data is written and read

The server calls `writeAdditionalSpawnData` every time it starts sending the entity to a player: when the entity spawns near them, when they walk into range, and when they join or change dimensions. The data goes in the same bundle as vanilla's spawn packet.

The client calls `readAdditionalSpawnData` while handling that bundle, right after the entity is added to the level and before it ticks or renders.

### The buffer

The buffer is a `RegistryFriendlyByteBuf`, so you can write registry entries, item stacks and anything else with a vanilla `StreamCodec`:

```java
ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, this.cargo);
ByteBufCodecs.holderRegistry(Registries.BIOME).encode(buffer, this.homeBiome);
```

Read the values back in the order you wrote them.

### Saving

Spawn data is only sent to clients. Save the same values with `addAdditionalSaveData` and `readAdditionalSaveData` as usual, so the entity still has them after the world reloads.

## Gotchas

- `readAdditionalSpawnData` must read exactly what `writeAdditionalSpawnData` wrote. If it reads less, FQSL throws an `IllegalStateException` that names the entity. If it reads more, the buffer throws. Either way the client disconnects and writes a disconnection report.
- Players who don't have FQSL get the entity without the extra data. Give every field a default that makes sense on its own, like the balloon's white color.
- Spawn data is sent once per player. To change a value later, use synched entity data or your own packet.
- The data is read on the client's main thread, inside the entity's spawn bundle. Don't look up other entities from `readAdditionalSpawnData`: they may not have arrived yet.

## Differences from QSL

- Package `com.digi.fqsl.spawndata.api` instead of `org.quiltmc.qsl.entity.extensions.api.networking`.
- `QuiltExtendedSpawnDataEntity` is now `ExtendedSpawnDataEntity`. The method names stayed the same, and the buffer is the Mojang-named `RegistryFriendlyByteBuf`.
- `createExtendedPacket` is gone. FQSL adds the data to every spawn bundle, whichever spawn packet the entity uses, so you never build the packet yourself.
- The data is read while the spawn bundle is handled. QSL put reading off to a later task on the main thread.
- Players without FQSL get the entity without the data, instead of a packet they can't read.
- Reading too little or too much data is an error instead of being ignored.
- QSL's `QuiltTrackedDataHandlerRegistry` isn't part of this module. Fabric API covers it with `FabricEntityDataRegistry` in `fabric-object-builder-api-v1`.
