# Block Entities

`fqsl-block-entities` sends a block entity's data to the players who can see it with one call: `sync()`.

Vanilla only sends block entity data when a chunk loads, or when something calls `level.sendBlockUpdated` with the block's state. Change a counter, a sign's text or a pedestal's item on the server, and clients keep showing the old value until they reload the chunk.

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl-block-entities:1.0.0+26.4")
}
```

## Minimal example

A counter that clients see go up:

```java
public class CounterBlockEntity extends BlockEntity implements SyncedBlockEntity {
	private int count;

	public CounterBlockEntity(BlockPos pos, BlockState state) {
		super(ExampleBlockEntities.COUNTER_TYPE, pos, state);
	}

	public void increment() {
		this.count++;
		this.setChanged();
		this.sync();
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("count", this.count);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.count = input.getIntOr("count", 0);
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
		return this.saveCustomOnly(registries);
	}
}
```

`setChanged()` makes sure the count is saved. `sync()` makes sure players see it.

## Concepts

### What sync sends

`sync()` asks vanilla to send the block at the end of the tick, the same way it does when the block changes. Every player who has the chunk loaded gets the block's state and then the block entity's update packet.

Calling `sync()` several times in one tick sends the block once. Because the data goes out with the block, a block entity placed and changed in the same tick reaches clients complete.

### What clients get

Clients get whatever `getUpdatePacket()` returns. `ClientboundBlockEntityDataPacket.create(this)` sends the tag from `getUpdateTag`, and on the client vanilla loads it with `loadAdditional`, just like a save.

`saveCustomOnly(registries)` sends everything you save. If some of it is only for the server, build a smaller tag in `getUpdateTag` instead. The same tag goes out when a player loads the chunk.

## Gotchas

- `sync()` throws if the block entity doesn't override `getUpdatePacket()`. Vanilla would quietly send nothing, which is how most "my block doesn't update" bugs start.
- `sync()` throws on the client and before the block entity is in a level. Change the data on the server and sync it from there.
- Syncing doesn't save. Call `setChanged()` too when the data should be saved.
- `sync()` checks `getUpdatePacket()` once per block entity type, the first time that type syncs. A block entity that returns `null` only some of the time isn't caught after that.

## Differences from QSL

- Package `com.digi.fqsl.blockentity.api` instead of `org.quiltmc.qsl.block.entity.api`.
- `QuiltBlockEntity` is now `SyncedBlockEntity`, with the same `sync()` method.
- `sync()` now throws when there's nothing to send, instead of sending nothing.
- `QuiltBlockEntityType.addSupportedBlock` is gone. Fabric API has `addValidBlock` on every `BlockEntityType`.
- `QuiltBlockEntityTypeBuilder` is gone. Use vanilla's `BlockEntityType` constructor or Fabric's `FabricBlockEntityTypeBuilder`.
