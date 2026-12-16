# Multipart Entities

`fqsl-multipart-entities` lets an entity have several hitboxes, the way the ender dragon does. Each hitbox is a part: players can hit it, projectiles and explosions find it, and damage goes to the owner. Vanilla only does this for the dragon; this module does it for any entity that implements `MultipartEntity`.

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl-multipart-entities:1.0.0+26.4")
}
```

## Minimal example

A snake with a head in front and a tail behind its body. Hits on the head do double damage.

```java
public class SnakePart extends AbstractEntityPart<Snake> {
	private final float damageMultiplier;

	public SnakePart(Snake snake, Vec3 relativePosition, float size, float damageMultiplier) {
		super(snake, size, size);
		this.setRelativePosition(relativePosition);
		this.damageMultiplier = damageMultiplier;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		return super.hurtServer(level, source, damage * this.damageMultiplier);
	}
}

public class Snake extends PathfinderMob implements MultipartEntity {
	private final SnakePart head = new SnakePart(this, new Vec3(0.0, 0.2, 1.5), 0.6F, 2.0F);
	private final SnakePart tail = new SnakePart(this, new Vec3(0.0, 0.2, -1.5), 0.5F, 1.0F);
	private final SnakePart[] parts = {this.head, this.tail};

	public Snake(EntityType<? extends Snake> type, Level level) {
		super(type, level);
	}

	@Override
	public EntityPart<?>[] getEntityParts() {
		return this.parts;
	}

	@Override
	public void aiStep() {
		super.aiStep();

		for (SnakePart part : this.parts) {
			part.rotate(0.0F, this.yBodyRot, true);
		}
	}
}
```

## Concepts

### Owners and parts

The owner implements `MultipartEntity` and returns its parts from `getEntityParts()`. Each part is an `Entity` that implements `EntityPart`, usually by extending `AbstractEntityPart`, and knows its owner through `getOwner()`.

Parts are never added to the level, saved or sent to clients on their own. The owner creates them, keeps them in fields, and moves them every tick. `aiStep` runs on the server and on clients, so moving parts there keeps both sides in step, as the snake does.

### What works with parts

While the owner is in a level, FQSL keeps track of its parts:

- `Level.getEntities` and `Level.hasEntities`, in all their forms, return parts whose box touches the searched area. Searching with the owner as the excluded entity skips its parts too.
- Projectiles, explosions and anything else that searches for entities find parts.
- Players can aim at parts and attack them, with fists, swords or spears. Weapons count the hit as a hit on the owner.
- `ServerLevel.getEntityOrPart(id)` finds a part by its id.
- The F3+B hitbox view draws the parts.
- The owner's culling box grows to cover its parts, so the owner keeps rendering while only a part is on screen.

### Damage

`AbstractEntityPart.hurtServer` passes the damage to the owner's `hurtServer`. Override it to change the damage, like the snake's head does, or to ignore some damage sources.

### Placing parts

`AbstractEntityPart` places parts relative to the owner:

| Method | What it does |
|---|---|
| `setRelativePosition(Vec3)` | Sets where the part sits relative to the owner's position, before any rotation. |
| `setPivot(Vec3)` | Sets the point, relative to the owner, that `rotate` turns the part around. The default is the owner's position. |
| `move()` | Puts the part at its relative position. |
| `move(Vec3)` | Puts the part at its relative position plus an offset. |
| `rotate(xRot, yRot, degrees)` | Puts the part at its relative position turned around the pivot. |
| `setDimensions(width, height)`, `scale(...)` | Change the part's size. |

Call `move` or `rotate` every tick. They also remember the previous position, so the hitbox view and culling interpolate smoothly.

### The ender dragon

The ender dragon is a `MultipartEntity` and its parts are `EntityPart`s, so code that handles multipart entities handles the dragon too:

```java
if (entity instanceof MultipartEntity multipart) {
	for (EntityPart<?> part : multipart.getEntityParts()) {
		// ...
	}
}
```

Vanilla still handles the dragon's parts itself; FQSL doesn't change how the dragon behaves.

## Gotchas

- `getEntityParts()` must return the same parts, in the same order, every time it's called. Clients and the server identify parts by their position in that array.
- Parts get the ids that follow their owner's id: the owner's id plus 1, plus 2, and so on. FQSL sets them when the owner is added to a level and keeps the server from giving those ids to other entities.
- Parts aren't rendered on their own. The owner's renderer draws the whole entity.
- Right clicking a part calls the part's `interact`, which does nothing by default. Override it and call the owner's `interact` if you want clicks to reach the owner.
- A part's `EntityType` is its owner's type, so checks like `entity.getType() == SNAKE` also match parts. Use `entity instanceof EntityPart` to tell them apart.

## Differences from QSL

- Package `com.digi.fqsl.multipart.api` instead of `org.quiltmc.qsl.entity.multipart.api`.
- `MultipartEntity.qsl$getEntityParts()` is now `getEntityParts()`.
- Part ids are set for you. With QSL, owners had to set them in `onSpawnPacket`.
- `EntityPart.getHitbox` is gone. The hitbox view draws every part's box.
- `AbstractEntityPart` uses Mojang names: `damage` is `hurtServer`, `Vec3d` is `Vec3`, and `getPos` is `position`.
- Typed searches, such as `getEntities(EntityTypeTest, ...)`, find parts by their own class and box, even when the owner doesn't match.
- The owner's culling box covers its parts.
- The ender dragon is a `MultipartEntity` at runtime only. Cast to `MultipartEntity` instead of calling `getEntityParts()` on `EnderDragon` directly.
