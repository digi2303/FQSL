# Item Extensions

`fqsl-item-extensions` fills in what vanilla leaves out for modded items:

- Change projectiles as bows, crossbows and tridents shoot them, from players and from mobs.
- Make modded bows, crossbows and tridents work like the vanilla ones. Vanilla checks for `Items.BOW`, `Items.CROSSBOW` and `Items.TRIDENT` in a lot of places, so skeletons won't shoot your bow, pillagers won't hold your crossbow, drowned won't throw your trident, and drawing your bow doesn't zoom in.
- Give a modded trident its own look when it's thrown and when it's held.
- Choose what an item leaves behind in each workstation, including the ones where vanilla items never leave anything.
- Attach your own values to items through `Item.Properties`.

```kotlin
dependencies {
	implementation("com.digi.fqsl:fqsl-item-extensions:1.1.0+26.4")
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

`ProjectileWeaponEvents.MODIFY_PROJECTILE` runs for every projectile a bow or crossbow makes, and for every thrown trident:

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
- Players and drowned throwing any `TridentItem`, including modded ones. `weapon` and `ammo` are both the thrown trident, and `projectile` is the `ThrownTrident`.

A weapon item that implements `ProjectileWeaponEvents.ModifyProjectile`, like the longbow above, hears about its own shots before any listener does.

### Modded bows and crossbows

Any item that extends `BowItem` counts as a bow, and any item that extends `CrossbowItem` counts as a crossbow, wherever vanilla checks for the vanilla items:

| Where | What changes |
|---|---|
| Skeletons, strays, bogged and illusioners | Shoot modded bows instead of fighting up close. |
| Pillagers and piglins | Hold and shoot modded crossbows. |
| Drowned | Throw modded tridents, and are drawn raising them to throw. |
| First person | Hands are posed for drawing a bow or holding a loaded crossbow. |
| Field of view | Drawing a bow zooms in. |
| Players and skeletons in third person | Arms are posed for the weapon. |

The same goes for tridents: any item that extends `TridentItem` counts as one for drowned.

The pull and charge animations of the item itself come from its item model, so give your bow a model with the same properties as the vanilla bow.

### Modded tridents

A storm trident whose throws glow, with its own model and texture. The item works like the vanilla trident:

```java
public class StormTrident extends TridentItem implements ProjectileWeaponEvents.ModifyProjectile {
	public StormTrident(Properties properties) {
		super(properties);
	}

	@Override
	public void modifyProjectile(ItemStack weapon, ItemStack ammo, LivingEntity shooter, Projectile projectile) {
		projectile.setGlowingTag(true);
	}
}

public static final Item STORM_TRIDENT = register("storm_trident", StormTrident::new, new Item.Properties()
		.durability(250)
		.attributes(TridentItem.createAttributes())
		.component(DataComponents.TOOL, TridentItem.createToolProperties())
		.enchantable(1));
```

Thrown, it's a regular `minecraft:trident` entity that carries your stack, so loyalty, riptide, channeling, impaling and pickup all work, and the player gets back the exact stack they threw. Clients that have FQSL get the stack too, so the thrown trident can look like your item.

On the client, register how it looks when thrown, while your mod initializes:

```java
public static final ModelLayerLocation STORM_TRIDENT_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath("example", "storm_trident"), "main");
public static final ThrownTridentAppearance STORM_TRIDENT_APPEARANCE = new ThrownTridentAppearance(STORM_TRIDENT_LAYER, Identifier.fromNamespaceAndPath("example", "textures/entity/storm_trident.png"));

@Override
public void onInitializeClient() {
	ModelLayerRegistry.registerModelLayer(STORM_TRIDENT_LAYER, TridentModel::createLayer);
	ThrownTridentAppearance.register(ExampleItems.STORM_TRIDENT, STORM_TRIDENT_APPEARANCE);
}
```

`TridentModel::createLayer` reuses the vanilla shape. Pass your own `LayerDefinition` for a different one, or use `ModelLayers.TRIDENT` to keep the vanilla model and only change the texture. Items without an appearance are drawn as the vanilla trident.

For the held item, the `fqsl:trident` special model draws the trident model with your texture. Use it in `assets/example/items/storm_trident.json` where the vanilla trident uses `minecraft:trident`:

```json
{
	"model": {
		"type": "minecraft:special",
		"base": "minecraft:item/trident_in_hand",
		"model": {
			"type": "fqsl:trident",
			"texture": "example:textures/entity/storm_trident.png",
			"model": "example:storm_trident"
		},
		"transformation": {
			"left_rotation": [0.0, 0.0, 0.0, 1.0],
			"right_rotation": [0.0, 0.0, 0.0, 1.0],
			"scale": [1.0, -1.0, -1.0],
			"translation": [0.0, 0.0, 0.0]
		}
	}
}
```

`texture` is the full texture path. `model` is optional: it names the model layer `<model>#main`, and leaves the vanilla model when it's missing. The `transformation` flips the model the same way the vanilla trident's does. Copy the vanilla `assets/minecraft/items/trident.json` for the full set of cases, with a flat icon in inventories and the throwing pose.

Two vanilla tags matter for tridents:

- `minecraft:enchantable/trident`: add your trident to get loyalty, riptide, channeling and impaling from enchanting tables and anvils.
- `minecraft:drowned_preferred_weapons`: add your trident so drowned pick it up over other weapons.

Modded tridents are based on [QSL pull request #159](https://github.com/QuiltMC/quilt-standard-libraries/pull/159) by OroArmor, which was never merged.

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
- Drowned still spawn with vanilla tridents. To give them yours, change their equipment when they're added to the world, for example in Fabric's `ServerEntityEvents.ENTITY_LOAD`.
- The event runs for player throws from inside `TridentItem.releaseUsing`. A trident item that overrides `releaseUsing` without calling `super` throws without it.
- Dispensers don't throw tridents, and the projectile event doesn't run for them. A trident item with `.dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE)` in its properties is dispensed like other projectiles, without the event.
- Clients without FQSL draw every thrown trident as the vanilla one. The server always has the real stack.
- Register thrown trident appearances while your mod initializes on the client. The trident renderer reads them once when it's built, and `register` throws after that, or when the item already has an appearance.

## Differences from QSL

- Package `com.digi.fqsl.item.api` instead of `org.quiltmc.qsl.item.extensions.api` and `org.quiltmc.qsl.item.setting.api`.
- The four bow and crossbow events are one event, `ProjectileWeaponEvents.MODIFY_PROJECTILE`, for every projectile weapon. It also runs for skeleton and illusioner arrows.
- `ProjectileModifyingBowItem` and `ProjectileModifyingCrossbowItem` are gone. Implement `ProjectileWeaponEvents.ModifyProjectile` on your weapon item.
- The replace events are gone. Override `createProjectile` in your weapon item.
- `BowExtensions.getCustomPullProgress` and `CrossbowExtensions.getProjectileSpeed` are gone. Override `releaseUsing` or `performShooting`.
- QSL made skeletons accept modded bows. FQSL also covers crossbow mobs and the client side.
- Trident support is new. It comes from an unmerged QSL pull request, so QSL never had it. `TridentExtensions` and `ProjectileModifyingTridentItem` from that pull request are `ThrownTridentAppearance` and `ProjectileWeaponEvents.ModifyProjectile`.
- `RecipeRemainderProvider` gets the location instead of the recipe, and one provider covers every location. `DEFAULT_LOCATIONS`, `ALL_LOCATIONS`, `recipeSelfRemainder` and `recipeDamageRemainder` are gone: check the location and return the remainder in the provider.
- `FURNACE_INGREDIENT` is now `FURNACE_INPUT`, `POTION_ADDITION` is now `BREWING_INGREDIENT`, and `SMITHING_INGREDIENT` is now `SMITHING_ADDITION`.
- `customDamage` and equipment slots are in Fabric API, on `Item.Properties`.
- `CustomItemSetting` is a class instead of an interface, with the same methods.
