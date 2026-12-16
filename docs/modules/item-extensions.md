# Item Extensions

`fqsl-item-extensions` fills in what vanilla leaves out for modded items:

- Change projectiles as bows and crossbows shoot them, from players and from mobs.
- Make modded bows and crossbows work like the vanilla ones. Vanilla checks for `Items.BOW` and `Items.CROSSBOW` in a lot of places, so skeletons won't shoot your bow, pillagers won't hold your crossbow, and drawing your bow doesn't zoom in.
- Choose what an item leaves behind in each workstation, including the ones where vanilla items never leave anything.
- Attach your own values to items through `Item.Properties`.

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl-item-extensions:1.0.0+26.4")
}
```

## Minimal example

A longbow whose arrows glow:

```java
public class Longbow extends BowItem implements ProjectileWeaponEvents.ModifyProjectile {
	public Longbow(Properties properties) {
		super(properties);
	}

	@Override
	public void modifyProjectile(ItemStack weapon, ItemStack ammo, LivingEntity shooter, Projectile projectile) {
		projectile.setGlowingTag(true);
	}
}
```

Register it like any other item. Players and skeletons that shoot it fire glowing arrows. Because it extends `BowItem`, a skeleton holding it shoots it, and players see it drawn and zoom in like the vanilla bow.

## Concepts

### Projectile events

`ProjectileWeaponEvents.MODIFY_PROJECTILE` runs for every projectile a bow or crossbow makes:

```java
ProjectileWeaponEvents.MODIFY_PROJECTILE.register((weapon, ammo, shooter, projectile) -> {
	if (shooter.isOnFire()) {
		projectile.igniteForSeconds(5);
	}
});
```

It runs on the server, after the projectile is made and before it's shot, so its speed and direction aren't set yet. It covers:

- Players and mobs shooting any `ProjectileWeaponItem`, including modded ones. A crossbow with Multishot runs it once per projectile.
- Firework rockets shot from crossbows. Check `projectile instanceof AbstractArrow` if you only want arrows.
- Arrows from skeletons and illusioners, which don't go through their bow. `weapon` is the bow they hold.

A weapon item that implements `ProjectileWeaponEvents.ModifyProjectile`, like the longbow above, hears about its own shots before any listener does.

### Modded bows and crossbows

Any item that extends `BowItem` counts as a bow, and any item that extends `CrossbowItem` counts as a crossbow, wherever vanilla checks for the vanilla items:

| Where | What changes |
|---|---|
| Skeletons, strays, bogged and illusioners | Shoot modded bows instead of fighting up close. |
| Pillagers and piglins | Hold and shoot modded crossbows. |
| First person | Hands are posed for drawing a bow or holding a loaded crossbow. |
| Field of view | Drawing a bow zooms in. |
| Players and skeletons in third person | Arms are posed for the weapon. |

The pull and charge animations of the item itself come from its item model, so give your bow a model with the same properties as the vanilla bow.

### Recipe remainders

An item's recipe remainder is what's left in the slot after the item is used up, like the bucket left by a milk bucket. Set one with `recipeRemainder` on the item's properties. The provider gets the stack that was used and the place it was used in:

```java
public static final Item REUSABLE_TEMPLATE = register("reusable_template", Item::new, new Item.Properties()
		.recipeRemainder((consumed, location) -> location == RecipeRemainderLocation.SMITHING_TEMPLATE ? ItemStackTemplate.fromNonEmptyStack(consumed, 1) : null));
```

This smithing template stays in the smithing table after each use. Return `null` to leave nothing behind.

| Location | Where |
|---|---|
| `CRAFTING` | Crafting tables, the inventory crafting grid and crafters. |
| `FURNACE_FUEL` | The fuel slot of furnaces, smokers and blast furnaces. |
| `FURNACE_INPUT` | The input slot of furnaces, smokers and blast furnaces. |
| `BREWING_INGREDIENT` | The ingredient slot of brewing stands. |
| `SMITHING_TEMPLATE`, `SMITHING_BASE`, `SMITHING_ADDITION` | The three input slots of smithing tables. |
| `STONECUTTER_INPUT` | The input slot of stonecutters. |
| `LOOM_DYE` | The dye slot of looms. |

The remainder goes back into the slot the item was taken from. If that slot still has items that don't stack with it, a player gets it in their inventory, and a furnace drops it.

For your own machines, make a location of your own, like `new RecipeRemainderLocation(Identifier.fromNamespaceAndPath("example", "juice_press"))`, and call `location.getRemainder(consumed)` when your machine uses an item up. `getRemainder` works for the built-in locations too.

### Custom item settings

A `CustomItemSetting` is a value every item has, with a default for items that don't set it:

```java
public static final CustomItemSetting<Integer> MAX_CHARGES = CustomItemSetting.create(0);

public static final Item WAND = register("wand", Item::new, new Item.Properties().customSetting(MAX_CHARGES, 3));
```

`MAX_CHARGES.get(WAND)` is 3, and `MAX_CHARGES.get(Items.STICK)` is 0.

Settings belong to the item, not the stack, and they're never saved. If the value is data that a stack could change, use a data component instead. Custom settings fit values that are code, like the providers this module stores in one.

## More examples

A dye in a bottle that gives the bottle back in crafting and in looms:

```java
public static final Item DYE_BOTTLE = register("dye_bottle", Item::new, new Item.Properties()
		.component(DataComponents.DYE, DyeColor.BLUE)
		.recipeRemainder((consumed, location) -> location == RecipeRemainderLocation.CRAFTING || location == RecipeRemainderLocation.LOOM_DYE ? new ItemStackTemplate(Items.GLASS_BOTTLE) : null));
```

Looms only take items in the `minecraft:loom_dyes` item tag, so the dye bottle is added to it in a data pack.

## Gotchas

- Fabric API asks items for their crafting, furnace fuel and brewing remainders through `FabricItem.getCraftingRemainder(ItemStack)`. If your item class overrides that method, it decides those three locations, and the provider is only asked about the others.
- Other mods that call `stack.getCraftingRemainder()` get the provider's answer for `CRAFTING`.
- Banner duplication, book cloning and brewing stand fuel use vanilla's plain `Item.getCraftingRemainder()`. Providers aren't asked there.
- The projectile event doesn't say how far a bow was drawn. Players who shoot a fully drawn bow fire critical arrows, so check `arrow.isCritArrow()`.
- To replace the projectile instead of changing it, override `createProjectile` in your weapon item. Skeleton and illusioner arrows don't go through it.
- The first person, field of view and arm pose changes only happen on clients that have FQSL. Mob behavior only needs it on the server.

## Differences from QSL

- Package `com.digi.fqsl.item.api` instead of `org.quiltmc.qsl.item.extensions.api` and `org.quiltmc.qsl.item.setting.api`.
- The four bow and crossbow events are one event, `ProjectileWeaponEvents.MODIFY_PROJECTILE`, for every projectile weapon. It also runs for skeleton and illusioner arrows.
- `ProjectileModifyingBowItem` and `ProjectileModifyingCrossbowItem` are gone. Implement `ProjectileWeaponEvents.ModifyProjectile` on your weapon item.
- The replace events are gone. Override `createProjectile` in your weapon item.
- `BowExtensions.getCustomPullProgress` and `CrossbowExtensions.getProjectileSpeed` are gone. Override `releaseUsing` or `performShooting`.
- QSL made skeletons accept modded bows. FQSL also covers crossbow mobs and the client side.
- `RecipeRemainderProvider` gets the location instead of the recipe, and one provider covers every location. `DEFAULT_LOCATIONS`, `ALL_LOCATIONS`, `recipeSelfRemainder` and `recipeDamageRemainder` are gone: check the location and return the remainder in the provider.
- `FURNACE_INGREDIENT` is now `FURNACE_INPUT`, `POTION_ADDITION` is now `BREWING_INGREDIENT`, and `SMITHING_INGREDIENT` is now `SMITHING_ADDITION`.
- `customDamage` and equipment slots are in Fabric API, on `Item.Properties`.
- `CustomItemSetting` is a class instead of an interface, with the same methods.
