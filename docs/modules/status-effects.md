# Status Effects

`fqsl-status-effects` tells you why a status effect was removed, and lets your effects decide which removals they accept.

Fabric API has events for effects being added and removed, but they don't say what removed the effect. Milk, a totem, `/effect clear` and an effect running out all look the same, so you can't make an effect that milk doesn't cure, or react only when an effect wears off.

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl-status-effects:1.1.0+26.4")
}
```

## Minimal example

An effect that milk and honey can't remove:

```java
public class StubbornEffect extends MobEffect {
	public StubbornEffect() {
		super(MobEffectCategory.BENEFICIAL, 0x7A5230);
	}

	@Override
	public boolean shouldRemove(LivingEntity entity, MobEffectInstance effect, EffectRemovalReason reason) {
		return reason != EffectRemovalReason.CONSUMED_ITEM;
	}
}
```

Drinking milk now removes every other effect and leaves this one. Commands, totems and other mods' code still remove it.

## Concepts

### Removal reasons

An `EffectRemovalReason` is an id that says what removed an effect. FQSL sets one for each way vanilla removes effects:

| Reason | When |
|---|---|
| `EXPIRED` | The effect ran out. |
| `CONSUMED_ITEM` | An item was eaten or drunk, like milk or a honey bottle. |
| `USED_TOTEM` | A totem of undying saved the entity. |
| `COMMAND_ONE` | `/effect clear <targets> <effect>`. |
| `COMMAND_ALL` | `/effect clear <targets>`. |
| `GENERIC` | Anything else, including code that calls `removeEffect` or `removeAllEffects` directly. |

Ids of the built-in reasons use the `minecraft` namespace. Make your own reasons with your namespace:

```java
EffectRemovalReason magic = new EffectRemovalReason(Identifier.fromNamespaceAndPath("example", "magic"));
```

### Removing with a reason

`EffectRemoval.removeEffect` and `removeAllEffects` work like the vanilla methods and set the reason while they run:

```java
EffectRemoval.removeEffect(pig, MobEffects.SPEED, magic);
EffectRemoval.removeAllEffects(pig, magic);
```

### Reading the reason

`EffectRemoval.currentReason()` returns the reason of the removal that's running. Call it from Fabric API's `ServerMobEffectEvents` listeners:

```java
ServerMobEffectEvents.AFTER_REMOVE.register((effect, entity, context) -> {
	EffectRemovalReason reason = EffectRemoval.currentReason();
	REMOVALS.computeIfAbsent(entity.getUUID(), uuid -> new ConcurrentHashMap<>()).put(effect.getEffect(), reason);
});
```

Outside a removal it returns `GENERIC`.

### Refusing a removal

Every `MobEffect` has `shouldRemove(entity, effect, reason)`, which returns `true` unless you override it. FQSL runs it from Fabric API's `ServerMobEffectEvents.ALLOW_EARLY_REMOVE`, so returning `false` keeps the effect in the same cases a Fabric listener could. To decide for effects you don't own, register an `ALLOW_EARLY_REMOVE` listener and read `currentReason()` there.

## Gotchas

- Everything here runs on the server only, like Fabric API's effect events.
- Effects can't refuse to expire. `EXPIRED` shows up in `BEFORE_REMOVE` and `AFTER_REMOVE`, but `ALLOW_EARLY_REMOVE` and `shouldRemove` aren't called for it.
- A totem first clears effects and then gives its own, so a `shouldRemove` that refuses `USED_TOTEM` keeps your effect alongside regeneration, absorption and fire resistance.
- Fabric API's `BEFORE_REMOVE` runs for every effect when all of them are cleared, including the ones `shouldRemove` then keeps. `AFTER_REMOVE` only runs for the effects that were actually removed.
- The reason is per thread. Removals on another thread see `GENERIC`.

## Differences from QSL

- Package `com.digi.fqsl.effect.api` instead of `org.quiltmc.qsl.entity.effect.api`.
- `StatusEffectRemovalReason` is now `EffectRemovalReason`, a record. `removesEffect` is gone; put that logic in `shouldRemove`.
- `DRANK_MILK` is now `CONSUMED_ITEM`, which covers any item that removes effects. `GENERIC_ONE` and `GENERIC_ALL` are one `GENERIC`. `UPGRADE_REAPPLYING` is gone, since upgrading an effect doesn't remove it. `USED_TOTEM` is new.
- `entity.removeStatusEffect(effect, reason)` and `clearStatusEffects(reason)` are now `EffectRemoval.removeEffect(entity, effect, reason)` and `removeAllEffects(entity, reason)`.
- `StatusEffectEvents.ON_APPLIED` and `ON_REMOVED` are Fabric API's `ServerMobEffectEvents.AFTER_ADD` and `AFTER_REMOVE`; read the reason with `EffectRemoval.currentReason()`.
- `StatusEffectEvents.SHOULD_REMOVE` is Fabric API's `ServerMobEffectEvents.ALLOW_EARLY_REMOVE`.
- `onRemoved(entity, attributes, effect, reason)` is gone. Override Fabric API's `FabricMobEffect.onEffectRemoved` and read the reason there.
- `StatusEffectUtils.createEffect` is gone. Subclass `MobEffect`.
